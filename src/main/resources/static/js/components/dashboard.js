window.TplDashboardPath = 'templates/dashboard.html';
window.ViewDashboard = {
  template: '#tpl-dashboard',
  data(){ return { loading:false, latestLogs:[], stats:{ sites:0, blocked:0, rules:0, cc:0 }, topIps:[], total24h:0, 
    eTrend:null, ePie:null, trendData:[], pieData:[] } },
  created(){ this.load(); },
  methods:{
    formatTs(ts){ return window.formatTs ? window.formatTs(ts) : ts },
    navigateToLogs(filters){
      const q={};
      if(filters){
        if(filters.siteId) q.siteId = filters.siteId;
        if(filters.sourceIp) q.sourceIp = filters.sourceIp;
        if(filters.attackType!=null) q.attackType = filters.attackType;
        if(filters.dangerLevel!=null) q.dangerLevel = filters.dangerLevel;
        if(filters.range && filters.range.length===2){ q.startTime = filters.range[0]; q.endTime = filters.range[1]; }
      }
      this.$router.push({ path:'/logs', query:q });
    },
    handleIpRowClick(row){
      const end = Date.now();
      const start = end - 24*60*60*1000;
      this.navigateToLogs({ sourceIp: row && row.sourceIp, range:[start,end] });
    },
    async load(){
      this.loading=true;
      try{
        // 确保 echarts 可用
        await (window.ensureEcharts ? window.ensureEcharts() : Promise.resolve());
        // 站点数量
        try{
          const sites = await axios.get('/api/waf/lists');
          const list = (sites.data && sites.data.data) || [];
          this.stats.sites = Array.isArray(list) ? list.length : 0;
        } catch(e){ this.stats.sites = 0; }
        // 近24小时数据
        const end = Date.now();
        const start = end - 24*60*60*1000;
        let pie=[], top=[], trend=[];
        try{ const { data } = await axios.get('/api/dashboard/attack-type-pie'); pie = data.data || []; } catch(e){}
        try{ const { data } = await axios.get('/api/dashboard/top-ip', { params:{ size:5 } }); top = data.data || []; } catch(e){}
        try{ const { data } = await axios.get('/api/dashboard/trend-24h'); trend = data.data || []; } catch(e){}
        // 渲染图表
        this.trendData = trend || [];
        this.pieData = pie || [];
        this.renderTrend(this.trendData);
        this.renderPie(this.pieData);
        this.topIps = top;
        this.total24h = (trend||[]).reduce((s,i)=>s+(i.total||0),0) || 1;
        // 最近日志
        try{
          const { data } = await axios.post('/api/log/lists', { page:1, size:5, startTime:start, endTime:end });
          const res = (data && data.data) || { data:[], records:[] };
          this.latestLogs = (res.data || res.records || []).slice(0,5);
        } catch(e){ this.latestLogs = []; }
        // 今日拦截（取趋势最后一小时）
        const lastHour = (trend||[])[(trend||[]).length-1];
        this.stats.blocked = (lastHour && lastHour.total) || 0;
        // 规则总数（全局 + 站点）
        this.stats.rules = await this.calcRuleTotals();

        // 本周 CC 事件统计（周一00:00至现在）
        try{
          var now = new Date();
          var today0 = new Date(now.getFullYear(), now.getMonth(), now.getDate());
          var day = now.getDay(); // 0=周日,1=周一,...
          var delta = (day === 0 ? 6 : day - 1); // 距离周一的天数
          var weekStart = new Date(today0.getTime() - delta*24*60*60*1000).getTime();
          var payload = { startTime: weekStart, endTime: now.getTime() };
          const { data } = await axios.post('/api/cc/countsTime', payload);
          this.stats.cc = Number((data && data.data) || 0) || 0;
        } catch(e){ this.stats.cc = 0; }
      } finally { this.loading=false }
    },
    async calcRuleTotals(){
      try{
        const { data } = await axios.get('/api/rule/counts');
        const d = data && data.data;
        if(d && (typeof d.total === 'number' || typeof d.globalTotal === 'number')){
          const total = (d.total != null) ? d.total : (Number(d.globalTotal||0) + Number(d.siteTotal||0));
          return Number(total||0);
        }
      } catch(e){ return 0; }
      return 0;
    },
    renderTrend(trend){
      if(!window.echarts){ return; }
      if(!this.eTrend){ this.eTrend = echarts.init(document.getElementById('dash-trend')); window.addEventListener('resize', ()=> this.eTrend && this.eTrend.resize()); }
      const labels = (trend||[]).map(i=> (i.hourLabel && i.hourLabel.length===13 ? (i.hourLabel+':00') : i.hourLabel) );
      const values = (trend||[]).map(i=>i.total);
      this.eTrend.setOption({ grid:{ left:40, right:10, top:20, bottom:30 }, xAxis:{ type:'category', data: labels }, yAxis:{ type:'value' },
        series:[{ type:'line', data: values, smooth:true, areaStyle:{}, symbol:'circle', symbolSize:4 }] });
      if(this.eTrend && this.eTrend.off) this.eTrend.off('click');
      if(this.eTrend && this.eTrend.on){
        this.eTrend.on('click', (params)=>{
          try{
            const idx = params && params.dataIndex;
            const row = (this.trendData||[])[idx];
            if(!row) return;
            // hourLabel 形如 yyyy-MM-dd HH
            let start;
            if(row.hourLabel && /\d{4}-\d{2}-\d{2} \d{2}/.test(row.hourLabel)){
              const ts = new Date(row.hourLabel.replace(' ', 'T')+':00:00').getTime();
              start = isNaN(ts) ? undefined : ts;
            }
            if(!start && params.name){
              const name = String(params.name).slice(0,13); // yyyy-MM-dd HH
              const ts = new Date(name.replace(' ', 'T')+':00:00').getTime();
              start = isNaN(ts) ? undefined : ts;
            }
            const end = start!=null ? (start + 60*60*1000) : Date.now();
            const s = start!=null ? start : (end - 60*60*1000);
            this.navigateToLogs({ range:[s, end] });
          }catch(e){}
        });
      }
    },
    renderPie(pie){
      if(!window.echarts){ return; }
      if(!this.ePie){ this.ePie = echarts.init(document.getElementById('dash-pie')); window.addEventListener('resize', ()=> this.ePie && this.ePie.resize()); }
      const data = (pie||[]).map(i=>({ name: window.SYSTEM_UTILS.getAttackTypeText(i.attackType), value: i.total, attackType: i.attackType }));
      this.ePie.setOption({ tooltip:{ trigger:'item' }, series:[{ type:'pie', radius:['40%','70%'], avoidLabelOverlap:false, label:{ formatter:'{b}: {c}' }, data }] });
      if(this.ePie && this.ePie.off) this.ePie.off('click');
      if(this.ePie && this.ePie.on){
        this.ePie.on('click', (params)=>{
          const d = params && params.data;
          if(!d) return;
          const end = Date.now();
          const start = end - 24*60*60*1000;
          const at = (d.attackType!=null) ? d.attackType : (function(){
            const found = (this.pieData||[]).find(x=> window.SYSTEM_UTILS.getAttackTypeText(x.attackType)===d.name);
            return found ? found.attackType : undefined;
          }).call(this);
          this.navigateToLogs({ attackType: at, range:[start,end] });
        });
      }
    }
  }
} 
