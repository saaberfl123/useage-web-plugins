const SAMPLE_INTERVAL_MS = 5000;
const REPORT_TIMEOUT_MS = 4500;
// Reuse the original alarm so upgrades have only one recovery alarm.
const RECOVERY_ALARM = 'foreground-page-minute';
let sampleTimer;

async function syncSampling() {
  const { config } = await chrome.storage.local.get('config');
  if (!config) {
    clearInterval(sampleTimer);
    sampleTimer = undefined;
    await chrome.alarms.clear(RECOVERY_ALARM);
    return;
  }
  // Sampling calls extension APIs every tick, which resets the worker idle timer.
  // The alarm wakes the worker if the interval was lost during suspension.
  if (sampleTimer === undefined) {
    sampleTimer = setInterval(() => {
      reportSample().catch(error => console.error('记录上报状态失败', error));
    }, SAMPLE_INTERVAL_MS);
  }
  if (!await chrome.alarms.get(RECOVERY_ALARM)) {
    await chrome.alarms.create(RECOVERY_ALARM, { periodInMinutes: 1 });
  }
}

let samplingUpdate = Promise.resolve();
function scheduleSync() {
  samplingUpdate = samplingUpdate.then(syncSampling).catch(error => console.error('更新采样定时器失败', error));
}

async function sampleForeground() {
  if (await chrome.idle.queryState(60) === 'locked') return;
  const windows = await chrome.windows.getAll({ windowTypes: ['normal', 'popup'] });
  const focused = windows.find(win => win.focused && !win.incognito && win.state !== 'minimized');
  if (!focused) return;

  const [tab] = await chrome.tabs.query({ active: true, windowId: focused.id });
  if (!tab || tab.incognito || !tab.url) return;
  const page = new URL(tab.url);
  if (page.protocol !== 'http:' && page.protocol !== 'https:') return;

  // The server groups by hostname. Paths, query strings and fragments stay local.
  return { url: page.origin, timeStamp: Date.now() };
}

let configRevision = 0;
let currentRequest;

async function reportSample() {
  if (currentRequest) return;
  const revision = configRevision;
  const controller = new AbortController();
  currentRequest = controller;
  let config;
  let message;
  try {
    ({ config } = await chrome.storage.local.get('config'));
    if (!config || revision !== configRevision) return;
    const sample = await sampleForeground();
    if (!sample || revision !== configRevision) return;

    const permission = new URL(config.origin);
    const pattern = permission.protocol + '//' + permission.hostname + '/*';
    if (!await chrome.permissions.contains({ origins: [pattern] })) {
      throw new Error('服务地址权限已取消，请重新连接');
    }
    const timeout = setTimeout(() => controller.abort(), REPORT_TIMEOUT_MS);
    try {
      const response = await fetch(config.origin + '/api/addRecord', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'X-Token': config.token },
        body: JSON.stringify({ ...sample, deviceId: config.deviceId }),
        credentials: 'omit',
        redirect: 'error',
        signal: controller.signal
      });
      if (!response.ok) throw new Error('HTTP ' + response.status);
      const result = await response.json();
      if (result.code !== 200) throw new Error(result.message || '服务未确认写入');
      message = '上报成功';
    } finally {
      clearTimeout(timeout);
    }
  } catch (error) {
    message = '本次上报失败：' + (error.name === 'AbortError' ? '请求超时' : error.message);
  } finally {
    currentRequest = undefined;
  }
  if (config && revision === configRevision) {
    await chrome.storage.local.set({
      reportStatus: { origin: config.origin, deviceId: config.deviceId, message, time: Date.now() }
    });
  }
}

chrome.alarms.onAlarm.addListener(alarm => {
  if (alarm.name === RECOVERY_ALARM) scheduleSync();
});
chrome.storage.onChanged.addListener((changes, area) => {
  if (area !== 'local' || !changes.config) return;
  configRevision++;
  currentRequest?.abort();
  chrome.storage.local.remove('reportStatus');
  scheduleSync();
});
chrome.action.onClicked.addListener(() => chrome.runtime.openOptionsPage());
chrome.runtime.onStartup.addListener(scheduleSync);
chrome.runtime.onInstalled.addListener(scheduleSync);
scheduleSync();
