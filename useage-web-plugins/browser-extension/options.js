const byId = id => document.getElementById(id);
const originInput = byId('origin');
const tokenInput = byId('token');
const deviceSelect = byId('device');
const deviceForm = byId('device-form');
const feedback = byId('feedback');
const stopButton = byId('stop');
let activeConfig;
let verifiedConnection;
let reportStatus;

function showStatus() {
  stopButton.hidden = !activeConfig;
  byId('state').textContent = activeConfig
    ? `已启用 · ${activeConfig.origin} · 设备 ${activeConfig.deviceId}`
    : '尚未启用';
  const matches = activeConfig && reportStatus?.origin === activeConfig.origin
    && String(reportStatus.deviceId) === activeConfig.deviceId;
  byId('result').textContent = matches
    ? `${new Date(reportStatus.time).toLocaleString()} · ${reportStatus.message}`
    : '';
}

function clearDevices() {
  verifiedConnection = undefined;
  deviceSelect.replaceChildren();
  deviceForm.hidden = true;
}

function setBusy(busy) {
  for (const control of document.querySelectorAll('input, select, button')) {
    control.disabled = busy;
  }
}

function notify(message, error = false) {
  feedback.textContent = message;
  feedback.classList.toggle('error', error);
}

function readConnection() {
  let url;
  try {
    url = new URL(originInput.value.trim());
  } catch {
    throw new Error('请填写包含协议的服务地址。');
  }
  if (!['http:', 'https:'].includes(url.protocol) || url.username || url.password
      || url.pathname !== '/' || url.search || url.hash) {
    throw new Error('服务地址只能包含 HTTP 或 HTTPS 协议、主机名和可选端口。');
  }
  const token = tokenInput.value.trim();
  if (!token) throw new Error('请填写访问令牌。');
  return { origin: url.origin, token };
}

async function loadDevices(connection) {
  const url = new URL(connection.origin);
  const allowed = await chrome.permissions.request({
    origins: [url.protocol + '//' + url.hostname + '/*']
  });
  if (!allowed) throw new Error('请授予扩展访问所填服务的权限，再次连接。');

  const response = await fetch(connection.origin + '/api/queryDeviceByToken', {
    headers: { 'X-Token': connection.token },
    credentials: 'omit',
    redirect: 'error',
    cache: 'no-store',
    signal: AbortSignal.timeout(12000)
  });
  const body = await response.json().catch(() => null);
  if (!response.ok || body?.code !== 200 || !Array.isArray(body.data)) {
    throw new Error(body?.message || `服务返回异常（HTTP ${response.status}）。`);
  }
  return body.data;
}

byId('connect-form').addEventListener('submit', async event => {
  event.preventDefault();
  setBusy(true);
  clearDevices();
  notify('正在连接服务…');
  try {
    const connection = readConnection();
    const devices = await loadDevices(connection);
    if (!devices.length) throw new Error('此令牌下还没有设备，请先在服务端登记设备。');
    for (const device of devices) {
      if ((typeof device.deviceId === 'number' && !Number.isSafeInteger(device.deviceId))
          || !/^[1-9]\d*$/.test(String(device.deviceId))) {
        throw new Error('服务返回了无法识别的设备编号。');
      }
      const id = String(device.deviceId);
      const option = new Option(device.name ? `${device.name}（${id}）` : '设备 ' + id, id);
      deviceSelect.add(option);
    }
    if (connection.origin === activeConfig?.origin && connection.token === activeConfig.token
        && devices.some(device => String(device.deviceId) === activeConfig.deviceId)) {
      deviceSelect.value = activeConfig.deviceId;
    }
    verifiedConnection = connection;
    deviceForm.hidden = false;
    notify('已连接，请确认当前设备。');
  } catch (error) {
    clearDevices();
    notify(error.name === 'TimeoutError' ? '连接超时，请检查服务地址。' : error.message, true);
  } finally {
    setBusy(false);
  }
});

deviceForm.addEventListener('submit', async event => {
  event.preventDefault();
  if (!verifiedConnection || !deviceSelect.value) return;
  setBusy(true);
  try {
    const draft = readConnection();
    if (verifiedConnection.origin !== draft.origin || verifiedConnection.token !== draft.token) {
      clearDevices();
      throw new Error('连接信息已修改，请重新获取设备。');
    }
    await chrome.storage.local.set({ config: { ...draft, deviceId: deviceSelect.value } });
    notify('已保存，每 5 秒采样一次。');
  } catch (error) {
    notify(error.message, true);
  } finally {
    setBusy(false);
  }
});

stopButton.addEventListener('click', async () => {
  setBusy(true);
  try {
    await chrome.storage.local.remove(['config', 'reportStatus']);
    tokenInput.value = '';
    clearDevices();
    notify('已停止上报并清除配置。');
  } catch (error) {
    notify(error.message, true);
  } finally {
    setBusy(false);
  }
});

byId('connect-form').addEventListener('input', () => {
  clearDevices();
  notify('');
});

function applyConfig(config) {
  activeConfig = config;
  originInput.value = config?.origin || 'http://localhost:8888';
  tokenInput.value = config?.token || '';
  clearDevices();
}

chrome.storage.onChanged.addListener((changes, area) => {
  if (area !== 'local') return;
  if (changes.config) {
    applyConfig(changes.config.newValue);
    reportStatus = undefined;
  }
  if (changes.reportStatus) reportStatus = changes.reportStatus.newValue;
  showStatus();
});

async function init() {
  setBusy(true);
  try {
    const stored = await chrome.storage.local.get(['config', 'reportStatus']);
    applyConfig(stored.config);
    reportStatus = stored.reportStatus;
    showStatus();
  } catch (error) {
    notify('读取设置失败：' + error.message, true);
  } finally {
    setBusy(false);
  }
}

init();
