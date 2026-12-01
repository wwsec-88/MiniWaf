// Load templates sequentially then mount app
(function() {
  const templates = [
    window.TplLoginPath,
    window.TplLayoutPath,
    window.TplDashboardPath,
    window.TplSitesPath,
    window.TplRulesGlobalPath,
    window.TplRulesSitePath,
    window.TplAclPath,
    window.TplCcPath,
    window.TplLogsPath,
    window.TplUsersPath,
    window.TplMonitorPath,
    window.TplRolesPath,
    window.TplMenusPath,
    window.TplMenusCatalogPath,
    window.TplMenusMenuPath,
    window.TplMenusApiPath,
    window.TplCertsPath,
    window.TplProfilePath,
    window.TplBigscreenPath,
    window.TplAttackTypesPath
  ];

  function load(path) {
    return fetch(path).then(r => r.text()).then(html => {
      const container = document.createElement('div');
      container.innerHTML = html;
      // move all children (including <script type="text/x-template">) into document
      while (container.firstChild) document.body.appendChild(container.firstChild);
    });
  }

  (async () => {
    for (const p of templates) { await load(p); }

    // 基础静态路由
    const routes = [
      { path:'/login', component: window.ViewLogin, meta:{ title:'登录' } },
      { path:'/', component: window.ViewLayout, children:[
          { path:'', redirect:'/dashboard' },
          // 默认仅保留仪表盘与个人中心，其他由后端下发动态追加
          { path:'dashboard', component: window.ViewDashboard, meta:{ title:'仪表盘' } },
          { path:'profile', component: window.ViewProfile, meta:{ title:'个人中心' } },
        ] }
    ];
    const router = new VueRouter({ mode:'hash', routes });
    window.__router = router;

    // 动态拉取路由
    let __dynLoaded = false;
    async function loadDynamicRoutes(){
      try{
        const resp = await axios.get('/api/rbac/routes');
        const list = (resp && resp.data && resp.data.data) || [];
        const root = router.options.routes.find(r => r.path === '/');
        function mapNode(n, parentPath){
          const rawPath = (n.path||'').replace(/^\//,'');
          // 子路由需要相对父路由的 path，避免 /rules/rules/global 之类重复
          let normalizedPath = rawPath;
          if (parentPath) {
            const p = String(parentPath).replace(/^\//,'');
            if (normalizedPath.indexOf(p + '/') === 0) {
              normalizedPath = normalizedPath.substring((p + '/').length);
            }
          }
          let comp = null;
          // 路径->组件 兜底映射（当服务端没给 component 时）
          const fullPath = (String(parentPath||'').replace(/^\//,'') ? (String(parentPath||'').replace(/^\//,'') + '/') : '') + normalizedPath;
          const PATH_TO_COMP = {
            'dashboard': window.ViewDashboard,
            'sites': window.ViewSites,
            'rules/global': window.ViewRulesGlobal,
            'rules/site': window.ViewRulesSite,
            'acl': window.ViewAcl,
            'cc': window.ViewCc,
            'logs': window.ViewLogs,
            'users': window.ViewUsers,
            'system/roles': window.ViewRoles,
            'system/menus': window.ViewMenus,
            'system/menus-catalog': window.ViewMenusCatalog,
            'system/menus-menu': window.ViewMenusMenu,
            'system/menus-api': window.ViewMenusApi,
            'system/certs': window.ViewCerts,
            'system/monitor': window.ViewMonitor,
            'profile': window.ViewProfile,
            'screen': window.ViewBigscreen,
            'attack-types': window.ViewAttackTypes

        };
          if (n && n.component && window[n.component]) {
            comp = window[n.component];
          } else if (n && n.children && n.children.length > 0) {
            // 目录型节点使用 RouterView 容器，否则子路由无法渲染
            comp = { render: h => h('router-view') };
          } else {
            // 无组件且非目录，回退一个可展示的页面，避免空白
            comp = PATH_TO_COMP[fullPath] || window.ViewDashboard;
          }
          return { path: normalizedPath, component: comp, meta: (n.meta||{}) };
        }
        function walk(nodes){
          const arr = [];
          (nodes||[]).forEach(n => {
            if (!n || n.menuId === undefined && !n.path) return;
            if (n.children && n.children.length > 0){
              const parent = mapNode(n, null);
              parent.children = walkWithParent(n.children, n.path||'');
              arr.push(parent);
            } else {
              arr.push(mapNode(n, null));
            }
          });
          return arr;
        }
        function walkWithParent(nodes, parentPath){
          const arr = [];
          (nodes||[]).forEach(n => {
            if (!n || n.menuId === undefined && !n.path) return;
            if (n.children && n.children.length > 0){
              const parent = mapNode(n, parentPath);
              parent.children = walkWithParent(n.children, n.path||'');
              arr.push(parent);
            } else {
              arr.push(mapNode(n, parentPath));
            }
          });
          return arr;
        }
        const dyn = walk(list);
        root.children = (root.children||[]).concat(dyn);
        router.matcher = new VueRouter({ mode:'hash', routes: router.options.routes }).matcher;
        __dynLoaded = true;
      }catch(e){ /* 忽略，使用默认静态路由 */ }
    }

    router.beforeEach(async (to, from, next) => {
      const token = AppStorage.getToken();
      if (to.path !== '/login' && !token) return next('/login');
      if (to.path === '/login' && token) return next({ path: '/dashboard', replace: true });

      // 首次登录后懒加载动态路由
      if (to.path !== '/login' && token && !__dynLoaded) {
        await loadDynamicRoutes();
        // 重新进入目标路由，避免404
        return next(Object.assign({}, to, { replace: true }));
      }

      // RBAC 已由后端控制，前端不再重复限制，以避免重复重定向
      // 兜底：未匹配到的路由(等价于无权限或不存在) -> 仪表盘并提示
      const notMatched = !to.matched || to.matched.length === 0;
      if (notMatched) {
        try { (window.ELEMENT && window.ELEMENT.Message) ? window.ELEMENT.Message.error('没有权限') : alert('没有权限'); } catch(e) {}
        return next({ path: '/dashboard', replace: true });
      }

      next();
    });

    new Vue({ el:'#app', router, render: h => h('router-view') });
  })();
})();


