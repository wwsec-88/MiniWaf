window.TplCertsPath = 'templates/certs.html';
window.ViewCerts = {
  template: '#tpl-certs',
  data(){ return { loading:false, items:[], dialogVisible:false } },
  created(){ this.load(); },
  methods:{
    async load(){ this.loading=true; try{ const { data } = await axios.get('/api/cert/list'); this.items=(data&&data.data)||[]; } finally{ this.loading=false; } },
    beforeUpload(file){ const ok=/\.crt$/i.test(file.name); if(!ok){ this.$message.error('仅支持 .crt'); return false; } return true; },
    async onSuccess(resp){ if(resp&&resp.code===200){ this.$message.success('上传成功'); this.load(); } else { this.$message.error((resp&&resp.message)||'上传失败'); } },
    onError(){ this.$message.error('上传失败'); },
    async remove(row){ await this.$confirm('确定删除证书？','提示'); await axios.get('/api/cert/delete',{ params:{ certId: row.certId } }); this.$message.success('已删除'); this.load(); }
  },
  computed:{ uploadHeaders(){ const t=AppStorage.getToken&&AppStorage.getToken(); return t?{ Authorization:'Bearer '+t }:{}; } }
}


