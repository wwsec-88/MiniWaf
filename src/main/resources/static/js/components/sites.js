window.TplSitesPath = 'templates/sites.html';
window.ViewSites = {
  template: '#tpl-sites',
  data(){ return { loading:false, items:[], total:0, query:{ page:1, size:20 }, dialogVisible:false, dialogTitle:'', form:{}, levelDialogVisible:false, current:null, currentLevel:0 } },
  created(){ this.load(); },
  methods:{
    formatTs(ts){ return window.formatTs ? window.formatTs(ts) : ts },
    async load(){
      this.loading=true;
      try{
        // 站点列表接口：GET /api/waf/lists，返回数组
        const { data } = await axios.get('/api/waf/lists');
        const list = (data && data.data) || [];
        this.items = Array.isArray(list) ? list : (list.records || list.data || []);
        this.total = Array.isArray(this.items) ? this.items.length : 0;
      } finally { this.loading=false }
    },
    reset(){ this.query={ page:1, size:20 }; this.load(); },
    openCreate(){
      this.dialogTitle='新建站点';
      this.form={ targetIp:'', targetPort:8080, localPort:8888, https:false, backendTrustCertPath:'', protectLevel:3, ccProtectEnable:true, ccThreshold:100, ccWindow:60 };
      this.dialogVisible=true;
      this.loadCerts();
    },
    edit(row){ this.dialogTitle='编辑站点'; this.form=Object.assign({}, row); this.dialogVisible=true; this.loadCerts(); },
    async loadCerts(){ try{ const { data } = await axios.get('/api/cert/list'); const list=(data&&data.data)||[]; this.$set(this.form,'__certs',list); }catch(e){} },
    async save(){
      // 仅提交所需字段
      const payload = {
        targetIp: this.form.targetIp,
        targetPort: this.form.targetPort,
        localPort: this.form.localPort,
        https: !!this.form.https,
        backendTrustCertPath: this.form.https ? (this.form.backendTrustCertPath || '') : '',
        protectLevel: this.form.protectLevel,
        ccProtectEnable: !!this.form.ccProtectEnable,
        ccThreshold: this.form.ccThreshold,
        ccWindow: this.form.ccWindow,
      };
      if(this.form.siteId){ payload.siteId = this.form.siteId; }
      if(this.form.siteId){
        await axios.post('/api/waf/update/site', payload);
        this.$message.success('已保存');
      } else {
        const { data } = await axios.post('/api/waf/create', payload);
        if(data && data.code === 200) this.$message.success('创建成功');
      }
      this.dialogVisible=false; this.load();
    },
    updateLevel(row){ this.current=row; this.currentLevel=row.protectLevel; this.levelDialogVisible=true; },
    async confirmUpdateLevel(){ await axios.get('/api/waf/update/level', { params:{ siteId:this.current.siteId, level:this.currentLevel } }); this.$message.success('更新成功'); this.levelDialogVisible=false; this.load(); },
    async start(row){ await axios.get('/api/waf/start', { params:{ siteId: row.siteId } }); this.$message.success('已启动'); this.load(); },
    async stop(row){ await axios.get('/api/waf/stop', { params:{ siteId: row.siteId } }); this.$message.success('已停止'); this.load(); },
    beforeCrtUpload(file){
      const isCrt = file && /\.crt$/i.test(file.name);
      if(!isCrt){ this.$message.error('仅支持 .crt 文件'); return false; }
      return true;
    },
    onCrtSuccess(){}, onCrtError(){},
  },
  computed:{
    pagedItems(){ const start = (this.query.page - 1) * this.query.size; return (this.items || []).slice(start, start + this.query.size); },
    uploadHeaders(){ const t = AppStorage.getToken && AppStorage.getToken(); return t ? { 'Authorization': 'Bearer ' + t } : {}; }
  }
} 
