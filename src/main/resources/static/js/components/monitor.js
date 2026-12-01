window.TplMonitorPath = 'templates/monitor.html';
window.ViewMonitor = {
  template: '#tpl-monitor',
  data(){ return { host:{ cpu:{}, memory:{}, jvm:{}, disks:[], system:{} }, chartsInited:false, history:{ t:[], cpu:[], mem:[] } } },
  created(){ this.load(); this.tick(); },
  beforeDestroy(){ clearInterval(this.__timer); },
  methods:{
    async load(){
      const h = await axios.get('/api/monitor/host');
      this.host = (h.data && h.data.data) || {};
      this.updateHistory();
      this.renderCharts();
    },
    tick(){ this.__timer = setInterval(()=>{ try{ this.load(); }catch(e){} }, 5000); },
    percent(x){ try{ x=Number(x||0); return (x>1?x:(x*100)).toFixed(1)+'%'; }catch(e){ return '0%'; } },
    bytes(n){ n=Number(n||0); if(n<1024) return n+'B'; const u=['KB','MB','GB','TB']; let i=-1; do{ n/=1024; i++; }while(n>=1024 && i<u.length-1); return n.toFixed(1)+u[i]; },
    human(ms){ ms=Number(ms||0); const s=Math.floor(ms/1000); const d=Math.floor(s/86400); const h=Math.floor((s%86400)/3600); const m=Math.floor((s%3600)/60); const ss=s%60; return (d?d+'天':'')+ (h?(' '+h+'小时'):'')+ (m?(' '+m+'分'):'')+ (ss?(' '+ss+'秒'):''); },
    updateHistory(){
      try{
        const t = dayjs().format('HH:mm:ss');
        const cpu = Number(this.host && this.host.cpu && this.host.cpu.systemCpuLoad) || 0; // 0-100
        const mem = (()=>{ const m=this.host&&this.host.memory||{}; const used=Number(m.used||0), tot=Number(m.total||0); return tot>0?(used/tot*100):0; })();
        const lim = 30;
        this.history.t.push(t); this.history.cpu.push(cpu); this.history.mem.push(mem);
        if(this.history.t.length>lim){ this.history.t.shift(); this.history.cpu.shift(); this.history.mem.shift(); }
      }catch(e){}
    },
    renderCharts(){
      try{
        // CPU Gauge
        if(!this.chCpu){ this.chCpu = echarts.init(document.getElementById('mon-cpu')); }
        const cpuLoad = Number(this.host && this.host.cpu && this.host.cpu.systemCpuLoad) || 0;
        this.chCpu.setOption({
          series:[{
            type:'gauge',
            startAngle: 200,
            endAngle: -20,
            radius: '90%',
            pointer: { width:6 },
            progress:{ show:true, width:10 },
            axisLine:{ lineStyle:{ width:10, color:[[0.3,'#67C23A'],[0.7,'#E6A23C'],[1,'#F56C6C']] } },
            detail:{ formatter:'{value}%', fontSize:18 },
            data:[{value:cpuLoad}]
          }]
        });

        // Mem bar
        if(!this.chMem){ this.chMem = echarts.init(document.getElementById('mon-mem')); }
        const m=this.host&&this.host.memory||{}; const memUsed=Number(m.used||0); const memTotal=Number(m.total||0);
        this.chMem.setOption({
          tooltip:{ trigger:'axis', axisPointer:{ type:'shadow' } },
          grid:{ left:40, right:20, bottom:20, top:30 },
          xAxis:{ type:'category', data:['已用','可用'], axisTick:{show:false} },
          yAxis:{ type:'value', axisLabel:{ formatter: v=>this.bytes(v) } },
          series:[{ type:'bar', data:[memUsed, Math.max(0, memTotal-memUsed)],
            itemStyle:{ color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'#409EFF'},{offset:1,color:'#67C23A'}]) } }]
        });

        // Disk pie
        if(!this.chDisk){ this.chDisk = echarts.init(document.getElementById('mon-disk')); }
        const disks=(this.host&&this.host.disks)||[]; const diskData=disks.map(d=>({ name:d.path, value: Math.max(0, Number(d.used||0)) }));
        this.chDisk.setOption({
          tooltip:{ trigger:'item', formatter: p=>`${p.name}: ${this.bytes(p.value)} (${p.percent}%)` },
          legend:{ bottom:0 },
          series:[{ type:'pie', radius:['45%','70%'], label:{ formatter:'{b}' }, data: diskData }]
        });

        // CPU history line
        if(!this.chCpuLine){ this.chCpuLine = echarts.init(document.getElementById('mon-cpu-line')); }
        this.chCpuLine.setOption({
          grid:{ left:40, right:20, bottom:20, top:30 },
          xAxis:{ type:'category', data:this.history.t },
          yAxis:{ type:'value', max:100, axisLabel:{ formatter: v=>v+'%' } },
          series:[{ type:'line', smooth:true, data:this.history.cpu, areaStyle:{ color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(64,158,255,0.5)'},{offset:1,color:'rgba(64,158,255,0.05)'}]) }, lineStyle:{ color:'#409EFF' } }]
        });

        // Mem history line
        if(!this.chMemLine){ this.chMemLine = echarts.init(document.getElementById('mon-mem-line')); }
        this.chMemLine.setOption({
          grid:{ left:40, right:20, bottom:20, top:30 },
          xAxis:{ type:'category', data:this.history.t },
          yAxis:{ type:'value', max:100, axisLabel:{ formatter: v=>v+'%' } },
          series:[{ type:'line', smooth:true, data:this.history.mem, areaStyle:{ color:new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(103,194,58,0.5)'},{offset:1,color:'rgba(103,194,58,0.05)'}]) }, lineStyle:{ color:'#67C23A' } }]
        });
      }catch(e){}
    }
  }
}


