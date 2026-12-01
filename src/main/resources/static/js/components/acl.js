window.TplAclPath = 'templates/acl.html';
window.ViewAcl = {
  template: '#tpl-acl',
  data(){ return { loading:false, items:[], total:0, query:{ page:1, size:20, siteId:undefined, listType:undefined, ipAddress:'' }, dialogVisible:false, dialogTitle:'', form:{} } },
  created(){ this.load(); },
  methods:{
    formatTs(ts){ return window.formatTs ? window.formatTs(ts) : ts },
    async load(){
      this.loading=true;
      try{
        const payload = { page:this.query.page, size:this.query.size };
        if(this.query.siteId) payload.siteId=this.query.siteId;
        if(this.query.listType) payload.listType=this.query.listType;
        if(this.query.ipAddress) payload.ipAddress=this.query.ipAddress;
        const { data } = await axios.post('/api/acl/lists', payload);
        const res = (data && data.data) || { records:[], total:0 };
        this.items = (res.records || res.data || []);
        this.total = (res.total || (Array.isArray(this.items) ? this.items.length : 0));
      } catch(e){
        // 如果500错误，尝试空参数请求
        try {
          const { data } = await axios.post('/api/acl/lists', { page:this.query.page, size:this.query.size });
          const res = (data && data.data) || { records:[], total:0 };
          this.items = (res.records || res.data || []);
          this.total = (res.total || (Array.isArray(this.items) ? this.items.length : 0));
        } catch(e2) {
          this.items = [];
          this.total = 0;
        }
      } finally { this.loading=false }
    },
    reset(){ this.query={ page:1, size:20, siteId:undefined, listType:undefined, ipAddress:'' }; this.load(); },
    openCreate(){ this.dialogTitle='新增ACL'; this.form={ siteId:this.query.siteId, ipAddress:'', listType:1, description:'', enabled:true, expiresAt:null, expiresAtView:null }; this.dialogVisible=true; },
    edit(row){
      this.dialogTitle='编辑ACL';
      const copy = Object.assign({}, row);
      copy.expiresAtView = (copy.expiresAt ? Number(copy.expiresAt) : null);
      this.form = copy;
      this.dialogVisible=true;
    },
    async save(){
      const payload = Object.assign({}, this.form);
      if (typeof payload.expiresAtView === 'number' && isFinite(payload.expiresAtView)){
        payload.expiresAt = payload.expiresAtView;
      } else if (payload.expiresAtView instanceof Date && !isNaN(payload.expiresAtView.getTime())){
        payload.expiresAt = payload.expiresAtView.getTime();
      } else {
        payload.expiresAt = null;
      }
      delete payload.expiresAtView;
      if(payload.id){ await axios.post('/api/acl/update', payload); } else { await axios.post('/api/acl/add', payload); }
      this.$message.success('已保存'); this.dialogVisible=false; this.load();
    },
    async del(row){ await this.$confirm('确定删除该ACL？','提示'); await axios.get('/api/acl/del', { params:{ aclId: row.id } }); this.$message.success('已删除'); this.load(); }
  }
} 
