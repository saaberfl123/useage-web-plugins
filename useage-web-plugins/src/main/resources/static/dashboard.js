/* ================================================================
   配置：接口路径（对齐后端）
   ================================================================ */
const API = {
  devices:  '/api/queryDeviceByToken',
  multiDay: '/api/queryMultiDaysOverview',
  top:      '/api/queryTopHostDays',
  hourly:   '/api/queryHourDetail',
  records:  '/api/queryRecordsByDate'
};

/* ================================================================
   状态
   ================================================================ */
let token = '';
let deviceId = '';
let currentTab = 'today';
let currentDate = fmtDate(new Date());
let devices = [];
const charts = {};
let renderVersion = 0;
let deviceVersion = 0;
const chartObserver = new ResizeObserver(entries => {
  entries.forEach(({ target, contentRect }) => {
    if (contentRect.width && contentRect.height) charts[target.id]?.resize();
  });
});

/* ================================================================
   工具
   ================================================================ */
function fmtDate(d) {
  const p = n => String(n).padStart(2, '0');
  return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate());
}
function addDays(dateStr, n) {
  const d = new Date(dateStr + 'T00:00:00');
  d.setDate(d.getDate() + n);
  return fmtDate(d);
}
function fmtDuration(sec) {
  if (!sec) return '0 分钟';
  const minutes = Math.round(sec / 60);
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  if (h > 0 && m > 0) return h + ' 小时 ' + m + ' 分';
  if (h > 0) return h + ' 小时';
  return m + ' 分钟';
}
/** 分钟 → 短格式：超过 60 分钟显示成 "3h59m" */
function fmtMin(min) {
  const m = Math.round(min);
  if (m < 60) return m + 'm';
  const h = Math.floor(m / 60), rest = m % 60;
  return rest ? h + 'h' + rest + 'm' : h + 'h';
}
function setStatus(text, isErr) {
  const el = document.getElementById('status');
  el.textContent = text || '';
  el.className = 'status' + (isErr ? ' err' : '');
}

/* ================================================================
   请求
   ================================================================ */
async function get(path, params) {
  const qs = new URLSearchParams();
  if (params) {
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') qs.set(k, v);
    });
  }
  const url = path + (qs.toString() ? '?' + qs.toString() : '');
  const resp = await fetch(url, { headers: { 'X-Token': token } });
  const body = await resp.json().catch(() => ({}));
  if (!resp.ok) throw new Error(body.message || ('HTTP ' + resp.status));
  return body.data;
}

/* ================================================================
   设备
   ================================================================ */
async function loadDevices() {
  const version = ++deviceVersion;
  const wrap = document.getElementById('deviceTabs');
  let list;
  let error;
  try {
    list = token ? await get(API.devices) : [];
  } catch (e) {
    error = '设备加载失败：' + e.message;
  }
  if (version !== deviceVersion) return;

  devices = list || [];
  if (!devices.some(d => String(d.deviceId) === deviceId)) deviceId = '';
  wrap.replaceChildren();
  for (const device of [{ deviceId: '', name: '全部设备' }, ...devices]) {
    const btn = document.createElement('button');
    btn.dataset.device = String(device.deviceId);
    btn.textContent = device.name || '设备 ' + device.deviceId;
    btn.onclick = () => {
      deviceId = btn.dataset.device;
      updateDeviceButtons();
      render();
    };
    wrap.append(btn);
  }
  updateDeviceButtons();
  await render(error);
}

function updateDeviceButtons() {
  document.querySelectorAll('#deviceTabs button').forEach(btn => {
    const selected = btn.dataset.device === deviceId;
    btn.classList.toggle('active', selected);
    btn.setAttribute('aria-pressed', selected);
  });
}

/* ================================================================
   图表
   ================================================================ */
function chartOf(id) {
  if (!charts[id]) {
    const element = document.getElementById(id);
    charts[id] = echarts.init(element, null, { renderer: 'canvas' });
    chartObserver.observe(element);
  }
  return charts[id];
}
function barOption(labels, values, unit) {
  return {
    grid: { left: 46, right: 16, top: 16, bottom: 28 },
    tooltip: { trigger: 'axis', valueFormatter: v => v + ' ' + unit },
    xAxis: {
      type: 'category', data: labels,
      axisLine: { lineStyle: { color: '#2c313b' } },
      axisLabel: { color: '#8a91a0', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#26292f' } },
      axisLabel: { color: '#8a91a0', fontSize: 11 }
    },
    series: [{
      type: 'bar', data: values, barMaxWidth: 18,
      itemStyle: { color: '#5b8dff', borderRadius: [3, 3, 0, 0] }
    }]
  };
}

/* ================================================================
   今天
   ================================================================ */
async function renderToday(version) {
  const today = fmtDate(new Date());
  const [days, top, hours] = await Promise.all([
    get(API.multiDay, { startDate: today, endDate: today, deviceId }),
    get(API.top, { startDate: today, endDate: today, deviceId }),
    get(API.hourly, { date: today, deviceId })
  ]);
  if (version !== renderVersion) return;

  const day = (days && days[0]) || { seconds: 0, siteCount: 0, date: today };
  document.getElementById('tTotal').textContent = fmtDuration(day.seconds);
  document.getElementById('tDate').textContent = '日期 ' + day.date;
  document.getElementById('tSites').textContent = day.siteCount || 0;

  const list = top || [];
  if (list.length) {
    document.getElementById('tTopHost').textContent = list[0].host;
    document.getElementById('tTopTime').textContent = fmtDuration(list[0].duringTime);
  } else {
    document.getElementById('tTopHost').textContent = '—';
    document.getElementById('tTopTime').textContent = '—';
  }

  renderRank('rankList', list, day.seconds);
  renderDonut('donutChart', list, day.seconds);
  renderHourBars('todayHourChart', hours || []);
}

function renderHourBars(chartId, hours) {
  const minutes = new Array(24).fill(0);
  hours.forEach(h => { minutes[h.hour] = Math.round(h.seconds / 60); });
  chartOf(chartId).setOption(
    barOption(Array.from({ length: 24 }, (_, i) => i + '时'), minutes, '分钟'), true);
}

/* ================================================================
   排行 + 环形
   ================================================================ */
const ICON_COLORS = ['#5b8dff', '#7c5bff', '#3fb6a8', '#e08a4c', '#d05b8d', '#5aa65a'];
function renderRank(containerId, list, totalSeconds) {
  const box = document.getElementById(containerId);
  const total = totalSeconds || list.reduce((s, x) => s + x.duringTime, 0) || 1;
  const max = list[0]?.duringTime || 1;

  if (!list.length) {
    box.innerHTML = '<div class="empty">这一天没有记录</div>';
    return;
  }

  box.innerHTML = list.slice(0, 20).map((item, idx) => {
    const host = String(item.host || '?').replace(/[&<>"']/g, char => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]);
    const percent = (item.duringTime / total * 100).toFixed(0);
    const width = Math.max(2, Math.round(item.duringTime / max * 100));
    const color = ICON_COLORS[idx % ICON_COLORS.length];
    return `<div class="rank-item">
      <div class="rank-ico" style="background:${color}22;color:${color}">${String(item.host || '?').replace(/^www\./, '').charAt(0).replace(/[&<>]/g, '?').toUpperCase()}</div>
      <div class="rank-main">
        <div class="rank-name" title="${host}">${host}</div>
        <div class="rank-percent">占比 ${percent}%</div>
        <div class="rank-bar"><i style="width:${width}%;background:${color}"></i></div>
      </div>
      <div class="rank-time">${fmtDuration(item.duringTime)}</div>
    </div>`;
  }).join('');
}

function renderDonut(chartId, list, totalSeconds) {
  const chart = chartOf(chartId);
  const top = list.slice(0, 5).map(x => ({ name: x.host, value: x.duringTime }));
  const othersSec = list.slice(5).reduce((s, x) => s + x.duringTime, 0);
  if (othersSec > 0) top.push({ name: '其他', value: othersSec });

  if (!top.length) {
    chart.setOption({
      title: { text: '暂无数据', left: 'center', top: 'center',
               textStyle: { color: '#8a91a0', fontSize: 13, fontWeight: 'normal' } },
      series: []
    }, true);
    return;
  }

  chart.setOption({
    tooltip: { trigger: 'item', renderMode: 'richText', valueFormatter: v => fmtDuration(v) },
    legend: {
      type: 'scroll', bottom: 0, left: 'center', width: '90%',
      formatter: name => name.length > 22 ? name.slice(0, 21) + '…' : name,
      textStyle: { color: '#8a91a0', fontSize: 11 }, itemWidth: 8, itemHeight: 8
    },
    series: [{
      type: 'pie', radius: ['52%', '74%'], center: ['50%', '44%'],
      avoidLabelOverlap: true,
      itemStyle: { borderColor: '#1e2228', borderWidth: 2 },
      label: { show: true, position: 'center',
               formatter: () => fmtDuration(totalSeconds),
               color: '#eef1f6', fontSize: 15, fontWeight: 600 },
      labelLine: { show: false },
      data: top,
      color: ['#5b8dff', '#7c5bff', '#3fb6a8', '#e08a4c', '#d05b8d', '#5aa65a']
    }]
  }, true);
}

/* ================================================================
   历史
   ================================================================ */
async function renderHistory(version) {
  const [days, top, hours] = await Promise.all([
    get(API.multiDay, { startDate: currentDate, endDate: currentDate, deviceId }),
    get(API.top, { startDate: currentDate, endDate: currentDate, deviceId }),
    get(API.hourly, { date: currentDate, deviceId })
  ]);
  if (version !== renderVersion) return;

  const day = (days && days[0]) || { seconds: 0, siteCount: 0, date: currentDate };
  document.getElementById('hActive').textContent = fmtDuration(day.seconds);
  renderHourBars('historyHourChart', hours || []);

  const filled = (hours || []).filter(h => h.seconds > 0);
  if (filled.length) {
    const first = Math.min(...filled.map(h => h.hour));
    const last = Math.max(...filled.map(h => h.hour));
    document.getElementById('hSpan').textContent =
      String(first).padStart(2, '0') + ':00 - ' + String(last + 1).padStart(2, '0') + ':00';
    const peak = filled.reduce((a, b) => (b.seconds > a.seconds ? b : a));
    document.getElementById('hPeak').textContent =
      String(peak.hour).padStart(2, '0') + ':00 · ' + Math.round(peak.seconds / 60) + ' 分';
  } else {
    document.getElementById('hSpan').textContent = '—';
    document.getElementById('hPeak').textContent = '—';
  }

  renderRank('historyRank', top || [], day.seconds);
}

/* ================================================================
   数据：折线 + 热力图
   ================================================================ */
async function renderData(version) {
  const days = Number(document.getElementById('trendDays').value);
  const today = fmtDate(new Date());
  const start = addDays(today, -(days - 1));
  const list = await get(API.multiDay, { startDate: start, endDate: today, deviceId }) || [];
  if (version !== renderVersion) return;
  const filled = fillDays(list, start, today);

  const totalSec = filled.reduce((s, x) => s + x.seconds, 0);
  document.getElementById('trendSummary').textContent =
    '总时长 ' + fmtDuration(totalSec) + ' · 日均 ' + fmtDuration(Math.round(totalSec / days));

  const chart = chartOf('lineChart');
  chart.setOption({
    grid: { left: 52, right: 20, top: 24, bottom: 30 },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'line' },
      formatter: params => {
        const p = params[0];
        return p.axisValue + '<br/>' + fmtDuration(p.value * 60);
      }
    },
    xAxis: {
      type: 'category', data: filled.map(x => x.date.slice(5)), boundaryGap: false,
      axisLine: { lineStyle: { color: '#2c313b' } },
      axisLabel: { color: '#8a91a0', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#26292f' } },
      axisLabel: { color: '#8a91a0', fontSize: 11, formatter: v => fmtMin(v) }
    },
    series: [{
      type: 'line', smooth: true, symbolSize: 6,
      data: filled.map(x => Math.round(x.seconds / 60)),
      lineStyle: { color: '#5b8dff', width: 2 },
      itemStyle: { color: '#5b8dff' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(91,141,255,.35)' },
        { offset: 1, color: 'rgba(91,141,255,.02)' }]) }
    }]
  }, true);

  await renderHeatmap(version);
}

function fillDays(list, startDate, endDate) {
  const map = {};
  list.forEach(x => { map[x.date] = x.seconds; });
  const out = [];
  let cur = startDate;
  while (cur <= endDate) {
    out.push({ date: cur, seconds: map[cur] || 0 });
    cur = addDays(cur, 1);
  }
  return out;
}

async function renderHeatmap(version) {
  const today = fmtDate(new Date());
  const start = addDays(today, -364);
  const list = await get(API.multiDay, { startDate: start, endDate: today, deviceId }) || [];
  if (version !== renderVersion) return;
  const filled = fillDays(list, start, today);

  const max = Math.max(1, ...filled.map(x => x.seconds));
  const level = sec => {
    if (!sec) return 0;
    const r = sec / max;
    if (r > 0.75) return 4;
    if (r > 0.5) return 3;
    if (r > 0.25) return 2;
    return 1;
  };
  const colors = ['#26292f', '#2c4a7a', '#3c6cb5', '#4c8dff', '#8ab6ff'];

  const cells = filled.map(x => {
    const d = new Date(x.date + 'T00:00:00');
    const weekday = (d.getDay() + 6) % 7;
    return { date: x.date, seconds: x.seconds, weekday, level: level(x.seconds) };
  });

  const weeks = [];
  let week = new Array(7).fill(null);
  cells.forEach((c, i) => {
    if (i > 0 && c.weekday === 0) { weeks.push(week); week = new Array(7).fill(null); }
    week[c.weekday] = c;
  });
  weeks.push(week);

  const html = weeks.map(w => {
    const col = w.map(c => {
      if (!c) return '<div class="heat-cell" style="opacity:0"></div>';
      return `<div class="heat-cell" data-date="${c.date}" data-sec="${c.seconds}"
                   style="background:${colors[c.level]}"></div>`;
    }).join('');
    return '<div class="heat-week">' + col + '</div>';
  }).join('');

  document.getElementById('heatmap').innerHTML = html;

  const tip = document.getElementById('tip');
  document.querySelectorAll('#heatmap .heat-cell[data-date]').forEach(el => {
    el.onmouseenter = () => {
      tip.textContent = el.dataset.date + ' · ' + fmtDuration(Number(el.dataset.sec));
      tip.style.display = 'block';
    };
    el.onmousemove = e => {
      tip.style.left = (e.clientX + 12) + 'px';
      tip.style.top = (e.clientY + 12) + 'px';
    };
    el.onmouseleave = () => { tip.style.display = 'none'; };
  });
}

/* ================================================================
   路由
   ================================================================ */
async function render(deviceError) {
  const version = ++renderVersion;
  document.getElementById('tip').style.display = 'none';
  document.querySelectorAll('.nav').forEach(btn => {
    const selected = btn.dataset.tab === currentTab;
    btn.classList.toggle('active', selected);
    btn.setAttribute('aria-pressed', selected);
  });
  document.getElementById('pageTitle').textContent =
    { today: '今天', history: '历史', data: '数据' }[currentTab];

  ['today', 'history', 'data'].forEach(t => {
    document.getElementById('view-' + t).classList.toggle('hidden', t !== currentTab);
  });
  document.getElementById('dateGroup').classList.toggle('hidden', currentTab !== 'history');

  setStatus('加载中…');
  try {
    if (!token) { setStatus('请在顶部填入 X-Token', true); return; }
    if (currentTab === 'today') await renderToday(version);
    else if (currentTab === 'history') await renderHistory(version);
    else await renderData(version);
    if (version === renderVersion) setStatus(deviceError, Boolean(deviceError));
  } catch (e) {
    if (version === renderVersion) setStatus('加载失败：' + e.message, true);
  }
}

/* ================================================================
   事件
   ================================================================ */
document.querySelectorAll('.nav').forEach(btn => {
  btn.onclick = () => {
    currentTab = btn.dataset.tab;
    render();
  };
});
document.getElementById('dateInput').onchange = e => {
  currentDate = e.target.value || currentDate; render();
};
document.getElementById('prevDay').onclick = () => {
  currentDate = addDays(currentDate, -1);
  document.getElementById('dateInput').value = currentDate; render();
};
document.getElementById('nextDay').onclick = () => {
  currentDate = addDays(currentDate, 1);
  document.getElementById('dateInput').value = currentDate; render();
};
document.getElementById('trendDays').onchange = () => render();
document.getElementById('saveToken').onclick = async () => {
  token = document.getElementById('tokenInput').value.trim();
  localStorage.setItem('st_token', token);
  ++renderVersion;
  await loadDevices();
};

/* ================================================================
   启动
   ================================================================ */
(async function boot() {
  token = localStorage.getItem('st_token') || '';
  document.getElementById('tokenInput').value = token;
  document.getElementById('dateInput').value = currentDate;
  await loadDevices();
})();
