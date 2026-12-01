// storage & axios setup
window.AppStorage = {
  getToken: () => localStorage.getItem('miniWafToken') || '',
  setToken: t => {
    localStorage.setItem('miniWafToken', t || '');
    if (window.TokenRefresh && typeof window.TokenRefresh.schedule === 'function') {
      try { window.TokenRefresh.schedule(); } catch(e){}
    }
  },
  getUser: () => { try { return JSON.parse(localStorage.getItem('miniWafUser')||'{}') } catch(e){ return {} } },
  setUser: (u) => localStorage.setItem('miniWafUser', JSON.stringify(u||{})),
  clear: () => {
    localStorage.removeItem('miniWafToken');
    localStorage.removeItem('miniWafUser');
    if (window.TokenRefresh && typeof window.TokenRefresh.cancel === 'function') {
      try { window.TokenRefresh.cancel(); } catch(e){}
    }
  }
}

axios.defaults.baseURL = '';
axios.interceptors.request.use(cfg => {
  const token = AppStorage.getToken();
  if (token) cfg.headers['Authorization'] = 'Bearer ' + token;
  if (!cfg.headers['Content-Type'] && !(cfg.data instanceof FormData)) {
    cfg.headers['Content-Type'] = 'application/json;charset=UTF-8';
  }
  return cfg;
});

// router set later in app.js
axios.interceptors.response.use(resp => {
  const r = resp.data;
  if (typeof r === 'object' && r && r.code !== undefined && r.code !== 200) {
    const isLoginRequest = !!(resp && resp.config && typeof resp.config.url === 'string' && resp.config.url.indexOf('/api/auth/login') !== -1);
    // 业务未授权：登录接口失败时仅提示，不跳转
    if (r.code === 401) {
      if (isLoginRequest) {
        ELEMENT.Message.error(r.message || '用户名或密码错误');
        return Promise.reject(r);
      }
      AppStorage.clear();
      window.__router && window.__router.replace('/login');
      return Promise.reject(r);
    }
    ELEMENT.Message.error(r.message || '请求失败');
    return Promise.reject(r);
  }
  return resp;
}, err => {
  const status = err && err.response && err.response.status;
  const body = err && err.response && err.response.data;
  const code = body && typeof body === 'object' ? body.code : undefined;
  const isOnLoginPage = !!(window.__router && window.__router.currentRoute && window.__router.currentRoute.path === '/login');
  // 后端可能以 403 返回，但 body.code=401，此处统一处理
  if (status === 401 || code === 401) {
    if (isOnLoginPage) {
      ELEMENT.Message.error((body && body.message) || '用户名或密码错误');
      return Promise.reject(err);
    }
    AppStorage.clear();
    window.__router && window.__router.replace('/login');
    return Promise.reject(err);
  }
  ELEMENT.Message.error((body && body.message) || err.message || '网络错误');
  return Promise.reject(err);
});

window.formatTs = function(ts){ if(!ts) return '-'; try { return dayjs(ts).format('YYYY-MM-DD HH:mm:ss') } catch(e){ return ts } }

// Password strength validator: at least 8 chars, and at least 2 of [letters, digits, specials]
window.isStrongPassword = function(pwd){
  if (!pwd || String(pwd).length < 8) return false;
  var hasLetter = /[A-Za-z]/.test(pwd);
  var hasDigit = /\d/.test(pwd);
  var hasSpecial = /[^A-Za-z0-9]/.test(pwd);
  var kinds = (hasLetter?1:0) + (hasDigit?1:0) + (hasSpecial?1:0);
  return kinds >= 2;
}

// Workaround: GET with JSON body (for backends using @GetMapping + @RequestBody)
window.httpGetWithBody = function(url, data){
  return new Promise((resolve, reject) => {
    try {
      const xhr = new XMLHttpRequest();
      xhr.open('GET', url, true);
      xhr.setRequestHeader('Content-Type','application/json;charset=UTF-8');
      const token = AppStorage.getToken();
      if (token) xhr.setRequestHeader('Authorization', 'Bearer ' + token);
      xhr.onreadystatechange = function(){
        if (xhr.readyState === 4){
          if (xhr.status >= 200 && xhr.status < 300){
            try {
              const json = JSON.parse(xhr.responseText || '{}');
              if (json && typeof json === 'object' && json.code !== undefined && json.code !== 200) {
                ELEMENT.Message.error(json.message || '请求失败');
                reject(json);
              } else {
                resolve({ data: json });
              }
            } catch(e){ reject(e); }
          } else {
            reject(new Error('HTTP ' + xhr.status));
          }
        }
      };
      xhr.onerror = () => reject(new Error('Network error'));
      xhr.send(JSON.stringify(data || {}));
    } catch(e){ reject(e); }
  });
}


// Token auto-refresh module
;(function(){
  var refreshTimer = null;
  function b64urlDecode(str){
    try{
      var s = String(str||'').replace(/-/g,'+').replace(/_/g,'/');
      var pad = s.length % 4; if (pad) { s += '='.repeat(4 - pad); }
      return atob(s);
    }catch(e){ return ''; }
  }
  function parseJwt(token){
    try{ return JSON.parse(b64urlDecode((token||'').split('.')[1]||'')) || {}; }catch(e){ return {}; }
  }
  function msUntilRefresh(token){
    if (!token) return 0;
    var payload = parseJwt(token);
    var expSec = payload && payload.exp;
    if (!expSec) return 0;
    var expMs = expSec * 1000;
    var now = Date.now();
    var ttl = expMs - now;
    // 在过期前2分钟刷新，最短10秒，最长23小时
    var refreshBeforeMs = 2*60*1000;
    var delay = Math.max(10*1000, ttl - refreshBeforeMs);
    return isFinite(delay) ? delay : 0;
  }
  function schedule(){
    try{ if (refreshTimer) { clearTimeout(refreshTimer); refreshTimer = null; } }catch(e){}
    var token = AppStorage.getToken();
    if (!token) return;
    var delay = msUntilRefresh(token);
    if (delay <= 0) { doRefresh(); return; }
    refreshTimer = setTimeout(doRefresh, delay);
  }
  async function doRefresh(){
    try{
      const resp = await axios.post('/api/auth/refresh');
      var r = resp && resp.data;
      if (r && r.code === 200 && r.data && r.data.token){
        AppStorage.setToken(r.data.token);
      }
    }catch(e){
      // 刷新失败不弹错误，交给全局401处理
    } finally {
      schedule();
    }
  }
  function cancel(){ try{ if (refreshTimer) { clearTimeout(refreshTimer); refreshTimer = null; } }catch(e){}
  }
  window.TokenRefresh = { schedule: schedule, cancel: cancel };
  // 应用启动后尝试调度
  try{ schedule(); }catch(e){}
})();

// Ensure ECharts is available (handles cases where CDN is slow/offline in packaged deployments)
window.ensureEcharts = function(){
  if (window.echarts) return Promise.resolve(window.echarts);
  if (window.__echartsEnsuring) return window.__echartsEnsuring;
  window.__echartsEnsuring = new Promise((resolve) => {
    // Wait up to 5s for existing <script> to finish loading
    var elapsed = 0;
    var timer = setInterval(function(){
      if (window.echarts || elapsed >= 5000){
        clearInterval(timer);
        if (window.echarts) return resolve(window.echarts);
        // Fallback: dynamically inject CDN script once
        var s = document.createElement('script');
        s.src = 'https://cdn.jsdelivr.net/npm/echarts@5/dist/echarts.min.js';
        s.onload = function(){ resolve(window.echarts || null); };
        s.onerror = function(){ resolve(null); };
        (document.body || document.head).appendChild(s);
      }
      elapsed += 100;
    }, 100);
  });
  return window.__echartsEnsuring;
}


