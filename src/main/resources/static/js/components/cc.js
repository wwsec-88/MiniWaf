window.TplCcPath = 'templates/cc.html';
window.ViewCc = {
  template: '#tpl-cc',
  data(){ return { loading:false, items:[], total:0, query:{ page:1, size:20, siteId:undefined, ip:'', sortField:'lastRequest', sortOrder:'DESC', range:[] }, dialogVisible:false, dialogTitle:'', form:{} } },
  created(){
    const end = Date.now();
    const start = end - 24*60*60*1000;
    this.query.range = [start, end];
    this.load();
  },
  methods:{
    formatTs(ts){ return window.formatTs ? window.formatTs(ts) : ts },
    async load(){
      this.loading=true;
      try{
        const payload = { page:this.query.page, size:this.query.size };
        if(this.query.siteId) payload.siteId=this.query.siteId;
        if(this.query.ip) payload.ip=this.query.ip;
        if(this.query.sortField) payload.sortField=this.query.sortField;
        if(this.query.sortOrder) payload.sortOrder=this.query.sortOrder;
        if(this.query.range && this.query.range.length===2){
          payload.startTime = this.query.range[0];
          payload.endTime = this.query.range[1];
        }
        const { data } = await axios.post('/api/cc/lists', payload);
        const res = (data && data.data) || { records:[], total:0 };
        this.items = (res.records || res.data || []);
        this.total = (res.total || (Array.isArray(this.items) ? this.items.length : 0));
      } finally { this.loading=false }
    },
    reset(){
      const end = Date.now();
      const start = end - 24*60*60*1000;
      this.query={ page:1, size:20, siteId:undefined, ip:'', sortField:'lastRequest', sortOrder:'DESC', range:[start,end] };
      this.load();
    },
    openCreate(){ this.dialogTitle='新增CC规则'; this.form={ siteId:this.query.siteId, threshold:100, timeWindow:60, action:'block', enabled:true }; this.dialogVisible=true; },
    edit(row){ this.dialogTitle='编辑CC规则'; this.form=Object.assign({}, row); this.dialogVisible=true; },
    async save(){ if(this.form.id){ await axios.post('/api/cc/update', this.form); } else { await axios.post('/api/cc/add', this.form); } this.$message.success('已保存'); this.dialogVisible=false; this.load(); },
    async del(row){ await this.$confirm('确定删除该CC规则？','提示'); await axios.get('/api/cc/del', { params:{ ccId: row.id } }); this.$message.success('已删除'); this.load(); }
  }
} 
