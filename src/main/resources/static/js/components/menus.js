window.TplMenusPath = 'templates/menus.html';
window.ViewMenus = {
  template: '#tpl-menus',
  data(){ return { loading:false, items:[], dialogVisible:false, form:{ menuId:null, menuName:'', parentId:0, path:'', component:'', perms:'', menuType:'C', visible:1, status:1, icon:'', orderNum:0 } } },
  created(){ this.load(); },
  methods:{
    async load(){ this.loading=true; try{ const { data } = await axios.get('/api/rbac/menus'); this.items = (data && data.data) || []; } finally{ this.loading=false } },
    openCreate(){ this.form={ menuId:null, menuName:'', parentId:0, path:'', component:'', perms:'', menuType:'C', visible:1, status:1, icon:'', orderNum:0 }; this.dialogVisible=true; },
    edit(row){ this.form=Object.assign({}, row||{}); this.dialogVisible=true; },
    async save(){ await axios.post('/api/rbac/menu/save', this.form); this.$message.success('已保存'); this.dialogVisible=false; this.load(); },
    async del(row){ await this.$confirm('确定删除该菜单？','提示'); await axios.get('/api/rbac/menu/delete', { params:{ menuId: row.menuId } }); this.$message.success('已删除'); this.load(); }
  }
}






