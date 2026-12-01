window.TplProfilePath = 'templates/profile.html';
window.ViewProfile = {
  template: '#tpl-profile',
  data(){ return { loading:false, user:{}, pwdVisible:false, pwdForm:{ oldPassword:'', newPassword:'', confirmPassword:'' } } },
  created(){ this.load(); },
  methods:{
    formatTs(ts){ return window.formatTs ? window.formatTs(ts) : ts },
    async load(){
      this.loading=true;
      try{
        const { data } = await axios.get('/api/user/me');
        this.user = (data && data.data) || {};
      } finally { this.loading=false }
    },
    openChangePwd(){ this.pwdVisible=true; this.pwdForm={ oldPassword:'', newPassword:'', confirmPassword:'' }; },
    async changePwd(){
      if(this.pwdForm.newPassword !== this.pwdForm.confirmPassword){
        this.$message.error('两次输入的新密码不一致');
        return;
      }
      if(!window.isStrongPassword(this.pwdForm.newPassword||'')){
        this.$message.error('新密码至少8位，且需包含字母/数字/特殊字符中至少两种');
        return;
      }
      try{
        await axios.post('/api/user/change-password', {
          oldPassword: this.pwdForm.oldPassword,
          newPassword: this.pwdForm.newPassword
        });
        this.$message.success('密码修改成功');
        this.pwdVisible = false;
      } catch(e){
        this.$message.error('密码修改失败: ' + (e.response?.data?.message || e.message));
      }
    }
  }
} 
