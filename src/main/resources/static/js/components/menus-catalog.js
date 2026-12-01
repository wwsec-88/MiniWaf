window.TplMenusCatalogPath = 'templates/menus-catalog.html';
window.ViewMenusCatalog = {
  template: '#tpl-menus-catalog',
  data(){ return { loading:false, items:[], dialogVisible:false, dialogTitle:'', parentOptions:[], form:{ parentId:0, menuName:'', path:'', component:'', status:1, visible:1, orderNum:0, icon:'' } } },
  created(){ this.load(); this.loadParents(); },
  methods:{
    async load(){
      this.loading = true;
      try{
        const { data } = await axios.get('/api/rbac/menus', { params:{ type:'M' } });
        const all = (data && data.data) || [];
        this.items = all.filter(m => String(m.menuType||'').toUpperCase()==='M');
      } finally { this.loading = false; }
    },
    async loadParents(){
      try{
        const { data } = await axios.get('/api/rbac/parents', { params:{ type:'M' } });
        this.parentOptions = (data && data.data) || [];
      } catch(e){ this.parentOptions = []; }
    },
    openCreate(){ this.dialogTitle='新增目录'; this.form={ parentId:0, menuName:'', path:'', component:'', status:1, visible:1, orderNum:0, icon:'' }; this.dialogVisible=true; },
    edit(row){ this.dialogTitle='编辑目录'; const { ...rest } = row || {}; this.form = Object.assign({ parentId:0 }, rest); this.dialogVisible=true; },
    async save(){ const payload = Object.assign({}, this.form, { menuType:'M' }); await axios.post('/api/rbac/menu/save', payload); this.$message.success('已保存'); this.dialogVisible=false; this.load(); },
    async del(row){ await this.$confirm('确定删除该目录？','提示'); await axios.get('/api/rbac/menu/delete', { params:{ menuId: row.menuId } }); this.$message.success('已删除'); this.load(); }
  }
}


