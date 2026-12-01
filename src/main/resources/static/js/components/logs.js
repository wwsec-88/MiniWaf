window.TplLogsPath = 'templates/logs.html';
window.ViewLogs = {
  template: '#tpl-logs',
  data(){ return { loading:false, items:[], total:0, query:{ page:1, size:20, siteId:undefined, sourceIp:'', attackTypeOp:'eq', attackType:undefined, dangerLevel:undefined, range:[] }, attackTypeOptions:[], detailVisible:false, detail:{}, autoRefreshMs:0, __timer:null, aiVisible:false, aiLoading:false, aiResult:'' } },
  async created(){
    this.initFromRoute();
    await window.SYSTEM_UTILS.initAttackTypes();
    this.attackTypeOptions = window.SYSTEM_UTILS.getAttackTypeOptions();
    this.load();
    this.$watch('autoRefreshMs', this.applyAutoRefresh);
  },
  beforeDestroy(){ this.clearTimer(); },
  methods:{
    formatTs(ts){ return window.formatTs ? window.formatTs(ts) : ts },
    // 使用常量系统
    attackTypeText(n){ return window.SYSTEM_UTILS.getAttackTypeText(n); },
    dangerText(n){ return window.SYSTEM_UTILS.getDangerLevelText(n); },
    dangerTagType(n){ return window.SYSTEM_UTILS.getDangerTagType(n); },
    isSevere(n){ return window.SYSTEM_UTILS.isSevere(n); },
    initFromRoute(){
      try{
        const q = (this.$route && this.$route.query) || {};
        const endDefault = Date.now();
        const startDefault = endDefault - 24*60*60*1000;
        const start = q.startTime!=null ? Number(q.startTime) : startDefault;
        const end = q.endTime!=null ? Number(q.endTime) : endDefault;
        this.query.page = 1;
        this.query.size = 20;
        this.query.siteId = q.siteId!=null && String(q.siteId).trim()!=='' ? Number(q.siteId) : undefined;
        this.query.sourceIp = q.sourceIp!=null ? String(q.sourceIp) : '';
        this.query.attackTypeOp = q.attackTypeOp ? String(q.attackTypeOp) : 'eq';
        this.query.attackType = q.attackType!=null && String(q.attackType).trim()!=='' ? Number(q.attackType) : undefined;
        this.query.dangerLevel = q.dangerLevel!=null && String(q.dangerLevel).trim()!=='' ? Number(q.dangerLevel) : undefined;
        this.query.range = [ start, end ];
      }catch(e){
        const end = Date.now();
        const start = end - 24*60*60*1000;
        this.query.range = [start, end];
      }
    },
    buildRequestPacket(d){
      if(!d) return '';
      const method = d.requestMethod || 'GET';
      const host = d.host || '';
      const uri = d.uri || '/';
      const reqLine = `${method} ${uri} HTTP/1.1`;
      const headers = (d.requestHeaders || '').trim();
      const body = (d.requestBody || '').trim();
      return body ? `${reqLine}\n${headers}\n\n${body}` : `${reqLine}\n${headers}`;
    },
    buildResponsePacket(d){
      if(!d) return '';
      const status = (d.responseStatus===0 || d.responseStatus) ? d.responseStatus : 0;
      const statusLine = `HTTP/1.1 ${status}`;
      const headers = (d.responseHeader || '').trim();
      const body = (d.responseBody || '').trim();
      if(headers && body) return `${statusLine}\n${headers}\n\n${body}`;
      if(headers) return `${statusLine}\n${headers}`;
      if(body) return `${statusLine}\n\n${body}`;
      return `${statusLine}`;
    },
    async load(){
      this.loading=true;
      try{
        const payload={ page:this.query.page, size:this.query.size };
        if(this.query.siteId) payload.siteId=this.query.siteId;
        if(this.query.sourceIp) payload.sourceIp=this.query.sourceIp;
        if(this.query.attackType) {
          payload.attackType=this.query.attackType;
          if (this.query.attackTypeOp) payload.attackTypeOp = this.query.attackTypeOp;
        }
        if(this.query.dangerLevel) payload.dangerLevel=this.query.dangerLevel;
        if(this.query.range && this.query.range.length===2){
          // value-format=timestamp 已是毫秒
          payload.startTime = this.query.range[0];
          payload.endTime = this.query.range[1];
        }
        const { data } = await axios.post('/api/log/lists', payload);
        const res = (data && data.data) || { data:[], records:[], total:0 };
        this.items = (res.data || res.records || []);
        this.total = (res.total || (Array.isArray(this.items) ? this.items.length : 0));
      } finally { this.loading=false }
    },
    reset(){
      const end = Date.now();
      const start = end - 24*60*60*1000;
      this.query={ page:1, size:20, siteId:undefined, sourceIp:'', attackTypeOp:'eq', attackType:undefined, dangerLevel:undefined, range:[start,end] };
      this.load();
    },
    async show(row){ const { data } = await axios.get(`/api/log/log/${row.logId}`); this.detail = data.data || {}; this.detailVisible = true; },
    async exportCsv(){
      if(this.loading){ /* 避免与表格加载冲突，仅提示 */ }
      const maxExportRows = 5000;
      const pageSize = 1000;
      const collected = [];
      const basePayload = {};
      if(this.query.siteId) basePayload.siteId=this.query.siteId;
      if(this.query.sourceIp) basePayload.sourceIp=this.query.sourceIp;
      if(this.query.attackType) {
        basePayload.attackType=this.query.attackType;
        if (this.query.attackTypeOp) basePayload.attackTypeOp = this.query.attackTypeOp;
      }
      if(this.query.dangerLevel) basePayload.dangerLevel=this.query.dangerLevel;
      if(this.query.range && this.query.range.length===2){
        basePayload.startTime = this.query.range[0];
        basePayload.endTime = this.query.range[1];
      }
      try{
        this.loading = true;
        let currentPage = 1;
        while(collected.length < maxExportRows){
          const payload = Object.assign({ page: currentPage, size: pageSize }, basePayload);
          const { data } = await axios.post('/api/log/lists', payload);
          const res = (data && data.data) || { data:[], records:[] };
          const rows = (res.data || res.records || []);
          if(!rows || rows.length === 0) break;
          for(const r of rows){ collected.push(r); if(collected.length >= maxExportRows) break; }
          if(rows.length < pageSize) break; // 没有更多
          currentPage++;
        }
        const header = ['LogID','时间','站点ID','方法','源IP','城市','URI','类型','等级','动作'];
        const csvCell = (v)=>{
          const s = (v===0 || v) ? String(v) : '';
          const normalized = s.replace(/\r?\n/g,' ').replace(/\r/g,' ').trim();
          const escaped = normalized.replace(/"/g,'""');
          return '"'+escaped+'"';
        };
        const lines = [ header.map(csvCell).join(',') ];
        for(const it of collected){
          const line = [
            it.logId,
            this.formatTs(it.logTime),
            it.siteId,
            it.requestMethod,
            it.sourceIp,
            (it.sourceCity||''),
            it.uri,
            this.attackTypeText(it.attackType),
            this.dangerText(it.dangerLevel),
            it.action
          ].map(csvCell).join(',');
          lines.push(line);
        }
        const content = '\ufeff' + lines.join('\n');
        const blob = new Blob([content], { type:'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        const ts = (function(){ const d=new Date(); const pad=n=>String(n).padStart(2,'0'); return `${d.getFullYear()}${pad(d.getMonth()+1)}${pad(d.getDate())}-${pad(d.getHours())}${pad(d.getMinutes())}${pad(d.getSeconds())}`; })();
        a.href = url;
        a.download = `waf-logs-${ts}.csv`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
        if(window.ELEMENT && ELEMENT.Message){ ELEMENT.Message.success(`已导出 ${collected.length} 条`); }
      } catch(e){
        if(window.ELEMENT && ELEMENT.Message){ ELEMENT.Message.error('导出失败'); }
      } finally {
        this.loading = false;
      }
    },
    applyAutoRefresh(){
      this.clearTimer();
      const ms = Number(this.autoRefreshMs||0);
      if(ms>0){ this.__timer = setInterval(()=>{ try{ this.load(); }catch(e){} }, ms); }
    },
    clearTimer(){ if(this.__timer){ clearInterval(this.__timer); this.__timer = null; } }
    ,
    async aiJudge(row){
      try{
        const logId = (row && row.logId) || (this.detail && this.detail.logId);
        if(!logId){ return; }
        this.aiLoading = true;
        const { data } = await axios.post(`/api/ai/judge/${logId}`, {});
        const res = (data && data.data) || {};
        this.aiResult = res.result || '';
        this.aiVisible = true;
      } catch(e){
        this.aiResult = 'AI 调用失败';
        this.aiVisible = true;
      } finally {
        this.aiLoading = false;
      }
    }
  }
} 
