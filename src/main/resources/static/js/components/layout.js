window.TplLayoutPath = 'templates/layout.html';
window.ViewLayout = {
  template: '#tpl-layout',
  data(){ return { collapsed:false, user:{} } },
  created(){ this.loadUser(); },
  methods:{
    toggle(){ this.collapsed = !this.collapsed; },
    loadUser(){
      // 优先从本地存储读取登录时保存的用户信息
      const u = (window.AppStorage && AppStorage.getUser && AppStorage.getUser()) || {};
      if (u && u.username){
        this.user = { username: u.username, role: u.role || 'user' };
        return;
      }
      // 兼容仅有token时的回退解析
      try{
        const token = window.AppStorage && AppStorage.getToken && AppStorage.getToken();
        if(token){
          const payload = JSON.parse(atob(token.split('.')[1] || '')) || {};
          this.user = { username: payload.username || 'user', role: payload.role || 'user' };
          return;
        }
      }catch(e){}
      this.user = { username: '未登录', role: 'user' };
    },
    logout(){
      if (window.AppStorage && AppStorage.clear) { AppStorage.clear(); }
      this.$router.push('/login');
    }
  }
} 
