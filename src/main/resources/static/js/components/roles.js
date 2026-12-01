window.TplRolesPath = 'templates/roles.html';
window.ViewRoles = {
  template: '#tpl-roles',
  data(){ return { loading:false, items:[], dialogVisible:false, form:{ roleId:null, roleName:'', roleKey:'', status:1, remark:'', sort:0 }, menuTree:[], checkedMenuIds:[], menuDialog:false, currentRoleId:null } },
  created(){ this.load(); },
  methods:{
    async load(){ this.loading=true; try{ const { data } = await axios.get('/api/rbac/roles'); this.items = (data && data.data) || []; } finally{ this.loading=false } },
    openCreate(){ this.form={ roleId:null, roleName:'', roleKey:'', status:1, remark:'', sort:0 }; this.dialogVisible=true; },
    edit(row){ this.form=Object.assign({}, row||{}); this.dialogVisible=true; },
    async save(){ await axios.post('/api/rbac/role/save', this.form); this.$message.success('已保存'); this.dialogVisible=false; this.load(); },
    async del(row){ await this.$confirm('删除将清空该角色的权限绑定，确定？','提示'); await axios.get('/api/rbac/role/delete', { params:{ roleId: row.roleId } }); this.$message.success('已删除'); this.load(); },
    async openBindMenu(row){ this.currentRoleId = row.roleId; const [menusRes, checkedRes] = await Promise.all([ axios.get('/api/rbac/menus'), axios.get('/api/rbac/role/menus', { params:{ roleId: row.roleId } }) ]); this.menuTree = (menusRes && menusRes.data && menusRes.data.data) || []; this.checkedMenuIds = (checkedRes && checkedRes.data && checkedRes.data.data) || []; this.menuDialog=true; },
    async saveRoleMenus(){ await axios.post('/api/rbac/role/set-menus', { roleId: this.currentRoleId, menuIds: this.checkedMenuIds }); this.$message.success('已保存'); this.menuDialog=false; }
  }
}






