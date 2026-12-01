window.TplLoginPath = 'templates/login.html';
window.ViewLogin = {
  template: '#tpl-login',
  data(){ return { loading:false, form:{ username:'', password:'' },
    rules: {
      username: [ { required: true, message: '请输入用户名', trigger: 'blur' } ],
      password: [ { required: true, message: '请输入密码', trigger: 'blur' } ]
    }
  } },
  methods:{
    onSubmit(){
      if(!this.$refs.form){ this.login(); return; }
      this.$refs.form.validate(valid => { if(valid){ this.login(); } });
    },
    async login(){
      this.loading = true;
      try{
        const { data } = await axios.post('/api/auth/login', this.form);
        if(data.code === 200){
          const resp = data.data || {};
          AppStorage.setToken(resp.token);
          // 持久化用户基础信息用于前端权限判断
          AppStorage.setUser({
            userId: resp.userId,
            username: resp.username,
            role: resp.role,
            roles: resp.roles || (resp.role?[resp.role]:[]),
            email: resp.email
          });
          this.$message.success('登录成功');
          this.$router.push('/dashboard');
        }
      } catch(e){
        // 错误已由全局拦截器统一提示，这里不重复弹窗
      } finally {
        this.loading = false;
      }
    }
  }
} 
