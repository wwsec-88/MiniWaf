window.TplBigscreenPath = 'templates/bigscreen.html';
window.ViewBigscreen = {
  template: '#tpl-bigscreen',
  data(){
    return {
      stats:{ attacks24h:0, blocked24h:0, severe24h:0, uniqueIp24h:0 },
      latest:[],
      now:'',
      isFs:false,
      fallbackFs:false,
      chartsInited:false,
      mapReady:false,
      // 地图数据
      geoCoordMap:{ '中国':[104.1954,35.8617] },
      ipCoordCache:{},
      currentMapName:'china',
      nameToAdcode:{},
      nameToCoord:{},
      cityCountMap:{},
      lastCityTop:[],
      currentGeoCenter:null,
      CITY_COORDS:{
        '北京市':[116.4074,39.9042], '上海市':[121.4737,31.2304], '天津市':[117.2000,39.1333], '重庆市':[106.5500,29.5630],
        '广州市':[113.2644,23.1291], '深圳市':[114.0579,22.5431], '杭州市':[120.1551,30.2741], '成都市':[104.0665,30.5723],
        '武汉市':[114.3055,30.5928], '西安市':[108.9398,34.3416], '南京市':[118.7969,32.0603], '苏州市':[120.5853,31.2989],
        '郑州市':[113.6254,34.7466], '合肥市':[117.2272,31.8206], '青岛市':[120.3826,36.0671], '厦门市':[118.0894,24.4798],
        '福州市':[119.2965,26.0745], '济南市':[117.1201,36.6512], '长沙市':[112.9389,28.2282], '南昌市':[115.8582,28.6829],
        '南宁市':[108.3669,22.8167], '昆明市':[102.8329,24.8801], '贵阳市':[106.6302,26.6470], '兰州市':[103.8343,36.0612],
        '海口市':[110.3312,20.0319], '乌鲁木齐市':[87.6168,43.8256], '呼和浩特市':[111.7488,40.8426], '银川市':[106.2309,38.4872],
        '拉萨市':[91.1409,29.6456], '石家庄市':[114.5149,38.0428], '太原市':[112.5489,37.8706], '哈尔滨市':[126.6424,45.7560]
      }
    }
  },
  computed:{
    blockRate(){
      const a = Number(this.stats.attacks24h||0), b = Number(this.stats.blocked24h||0);
      return a > 0 ? (b*100/a).toFixed(1) : '0.0';
    }
  },
  created(){ this.tickClock(); this.load(); this.startAutoRefresh(); },
  mounted(){
    this.onFsChange = ()=>{ this.isFs = !!(document.fullscreenElement || document.webkitFullscreenElement); this.resizeAll(); };
    document.addEventListener('fullscreenchange', this.onFsChange);
    document.addEventListener('webkitfullscreenchange', this.onFsChange);
    this.onWinResize = ()=> this.resizeAll();
    window.addEventListener('resize', this.onWinResize);
  },
  beforeDestroy(){
    clearInterval(this.clockTimer);
    clearInterval(this.refreshTimer);
    document.removeEventListener('fullscreenchange', this.onFsChange);
    document.removeEventListener('webkitfullscreenchange', this.onFsChange);
    window.removeEventListener('resize', this.onWinResize);
    ['eTrend','eTypePie','eDangerPie','eIpTop','eUriTop','map'].forEach(k=>{ try{ this[k] && this[k].dispose(); }catch(e){} });
  },
  methods:{
    formatTs(ts){ return window.formatTs ? window.formatTs(ts) : ts },
    dangerText(l){ return ({1:'低危',2:'中危',3:'高危',4:'严重'})[l] || ('等级' + (l||'')) },
    attackTypeText(t){ return window.SYSTEM_UTILS.getAttackTypeText(t); },
    tickClock(){
      const fmt = ()=>{
        const d = new Date(), p = n => String(n).padStart(2,'0');
        this.now = d.getFullYear() + '-' + p(d.getMonth()+1) + '-' + p(d.getDate()) + '  ' +
                   p(d.getHours()) + ':' + p(d.getMinutes()) + ':' + p(d.getSeconds());
      };
      fmt();
      this.clockTimer = setInterval(fmt, 1000);
    },
    startAutoRefresh(){ this.refreshTimer = setInterval(()=> this.load(), 10000); },
    // ---------- 全屏 ----------
    toggleFullscreen(){
      const el = this.$refs.bsRoot;
      const fsEl = document.fullscreenElement || document.webkitFullscreenElement;
      if(!fsEl){
        const req = el.requestFullscreen || el.webkitRequestFullscreen;
        if(req){
          Promise.resolve(req.call(el)).catch(()=>{ this.fallbackFs = true; this.isFs = true; this.resizeAll(); });
        }else{
          this.fallbackFs = true; this.isFs = true; this.resizeAll();
        }
      }else{
        const exit = document.exitFullscreen || document.webkitExitFullscreen;
        if(exit){ Promise.resolve(exit.call(document)).catch(()=>{ this.fallbackFs = false; this.isFs = false; this.resizeAll(); }); }
        else{ this.fallbackFs = false; this.isFs = false; this.resizeAll(); }
      }
      // 全屏切换后布局变化，延迟重绘
      setTimeout(()=> this.resizeAll(), 350);
    },
    resizeAll(){
      ['eTrend','eTypePie','eDangerPie','eIpTop','eUriTop','map'].forEach(k=>{ try{ this[k] && this[k].resize(); }catch(e){} });
    },
    // ---------- 数据 ----------
    async load(){
      try{
        // 先确保攻击类型字典加载完成,否则图表标签会显示类型 ID
        try{ await window.ATTACK_TYPE_STORE.ensureLoaded(); }catch(e){}
        const [s, l, pie, dpie, topIp, topUri, trend, cityTop] = await Promise.all([
          axios.get('/api/dashboard/stats'),
          axios.get('/api/dashboard/latest', { params:{ size: 12 } }),
          axios.get('/api/dashboard/attack-type-pie'),
          axios.get('/api/dashboard/danger-pie'),
          axios.get('/api/dashboard/top-ip', { params:{ size: 8 } }),
          axios.get('/api/dashboard/top-uri', { params:{ size: 8 } }),
          axios.get('/api/dashboard/trend-24h'),
          axios.get('/api/dashboard/top-city', { params:{ size: 10 } })
        ]);
        this.stats = (s.data && s.data.data) || this.stats;
        this.latest = (l.data && l.data.data) || [];
        const cityList = (cityTop.data && cityTop.data.data) || [];
        this.cityCountMap = {};
        try{ cityList.forEach(i=>{ if(i && i.city){ this.cityCountMap[i.city] = Number(i.total||0); } }); }catch(e){}
        this.lastCityTop = cityList;
        this.renderCharts(
          (pie.data && pie.data.data) || [],
          (dpie.data && dpie.data.data) || [],
          (topIp.data && topIp.data.data) || [],
          (topUri.data && topUri.data.data) || [],
          (trend.data && trend.data.data) || []
        );
        await this.ensureChinaMap();
        this.ensureMapBaseOption();
        this.updateMapData(cityList);
      }catch(e){ /* 静默：大屏自动重试 */ }
    },
    // ---------- 图表 ----------
    renderCharts(typeData, dangerData, ipData, uriData, trendData){
      const darkText = '#8fb6d9', gridLine = 'rgba(42,74,122,.45)';
      const tooltip = { backgroundColor:'rgba(14,32,56,.92)', borderColor:'#1b3a5c', textStyle:{ color:'#cfe8ff' } };
      if(!this.chartsInited){
        this.chartsInited = true;
        this.eTrend = echarts.init(document.getElementById('bs-trend'));
        this.eTypePie = echarts.init(document.getElementById('bs-type-pie'));
        this.eDangerPie = echarts.init(document.getElementById('bs-danger-pie'));
        this.eIpTop = echarts.init(document.getElementById('bs-ip-top'));
        this.eUriTop = echarts.init(document.getElementById('bs-uri-top'));
        const goLogs = (query)=>{ try{ this.$router.push({ path:'/logs', query }); }catch(e){} };
        this.eTypePie.on('click', p=>{ if(p) goLogs({ attackType: p.data && p.data.attackType }); });
        this.eIpTop.on('click', p=>{ if(p) goLogs({ sourceIp: p.name }); });
        this.eUriTop.on('click', p=>{ if(p) goLogs({ keyword: p.name }); });
      }

      // 攻击趋势
      const labels = (trendData||[]).map(i=> (i.hourLabel && i.hourLabel.length===13 ? (i.hourLabel+':00') : i.hourLabel));
      const values = (trendData||[]).map(i=>i.total);
      this.eTrend.setOption({
        tooltip: Object.assign({ trigger:'axis' }, tooltip),
        grid:{ left:44, right:16, top:24, bottom:26 },
        xAxis:{ type:'category', data:labels, axisLabel:{ color:darkText, fontSize:10 }, axisLine:{ lineStyle:{ color:gridLine } } },
        yAxis:{ type:'value', splitLine:{ lineStyle:{ color:gridLine } }, axisLabel:{ color:darkText, fontSize:10 } },
        series:[{
          type:'line', smooth:true, symbol:'circle', symbolSize:5, data:values,
          lineStyle:{ color:'#00e5ff', width:2 },
          itemStyle:{ color:'#00e5ff' },
          areaStyle:{ color:new echarts.graphic.LinearGradient(0,0,0,1,[
            { offset:0, color:'rgba(0,229,255,.38)' }, { offset:1, color:'rgba(0,229,255,0)' }]) }
        }]
      }, true);

      // 攻击类型环图
      const typePie = (typeData||[]).map(i=>({ name:this.attackTypeText(i.attackType), value:i.total, attackType:i.attackType }));
      this.eTypePie.setOption({
        title:{ text:'攻击类型分布', left:'center', top:4, textStyle:{ color:'#9fe8ff', fontSize:13, fontWeight:400 } },
        tooltip: Object.assign({ trigger:'item' }, tooltip),
        color:['#00e5ff','#4d9fff','#2ee66b','#ffb454','#ff6b6b','#b06bff','#17c3b2','#ff9f68'],
        series:[{ type:'pie', radius:['34%','58%'], center:['50%','50%'],
          label:{ color:darkText, fontSize:9, formatter:'{b} {c}' },
          labelLine:{ lineStyle:{ color:gridLine } },
          itemStyle:{ borderColor:'#0e2038', borderWidth:2 },
          data:typePie.length ? typePie : [{ name:'暂无数据', value:0 }] }]
      }, true);

      // 危险等级环图
      const dangerColors = { 1:'#2ee66b', 2:'#ffb454', 3:'#ff6b6b', 4:'#ff3d57' };
      const dangerPie = (dangerData||[]).map(i=>({ name:this.dangerText(i.dangerLevel), value:i.total, itemStyle:{ color:dangerColors[i.dangerLevel]||'#4d9fff' } }));
      this.eDangerPie.setOption({
        title:{ text:'危险等级分布', left:'center', top:4, textStyle:{ color:'#9fe8ff', fontSize:13, fontWeight:400 } },
        tooltip: Object.assign({ trigger:'item' }, tooltip),
        series:[{ type:'pie', radius:['34%','58%'], center:['50%','50%'],
          label:{ color:darkText, fontSize:9, formatter:'{b} {c}' },
          labelLine:{ lineStyle:{ color:gridLine } },
          itemStyle:{ borderColor:'#0e2038', borderWidth:2 },
          data:dangerPie.length ? dangerPie : [{ name:'暂无数据', value:0 }] }]
      }, true);

      // IP Top 横条
      const barOpt = (names, values)=>({
        tooltip: Object.assign({ trigger:'axis', axisPointer:{ type:'shadow' } }, tooltip),
        grid:{ left:8, right:30, top:8, bottom:4, containLabel:true },
        xAxis:{ type:'value', splitLine:{ show:false }, axisLabel:{ show:false } },
        yAxis:{ type:'category', data:names.slice().reverse(), axisLabel:{ color:darkText, fontSize:10 },
                axisLine:{ lineStyle:{ color:gridLine } } },
        series:[{ type:'bar', data:values.slice().reverse(), barWidth:10,
          label:{ show:true, position:'right', color:'#9fe8ff', fontSize:10 },
          itemStyle:{ borderRadius:[0,5,5,0], color:new echarts.graphic.LinearGradient(0,0,1,0,[
            { offset:0, color:'rgba(0,229,255,.25)' }, { offset:1, color:'#00e5ff' }]) } }]
      });
      this.eIpTop.setOption(barOpt((ipData||[]).map(i=>i.sourceIp), (ipData||[]).map(i=>i.total)), true);
      this.eUriTop.setOption(barOpt((uriData||[]).map(i=>String(i.uri||'').slice(0,26)), (uriData||[]).map(i=>i.total)), true);
      setTimeout(()=> this.resizeAll(), 60);
    },
    // ---------- 地图 ----------
    ensureMapBaseOption(){
      if(this.mapReady) return;
      const el = document.getElementById('bs-map');
      if(!el) return;
      this.map = this.map || echarts.init(el);
      const self = this;
      this.map.setOption({
        backgroundColor:'transparent',
        geo:{
          map:this.currentMapName, roam:true, zoom:1, layoutCenter:['50%','52%'], layoutSize:'92%',
          label:{ show:false },
          itemStyle:{ areaColor:new echarts.graphic.LinearGradient(0,0,0,1,[
              { offset:0, color:'#12294a' }, { offset:1, color:'#0b1c36' }]),
            borderColor:'#2a5a8c', borderWidth:1 },
          emphasis:{ label:{ show:true, color:'#9fe8ff', fontSize:10 }, itemStyle:{ areaColor:'#1b4a7a' } }
        },
        visualMap:{ show:false, min:1, max:10, seriesIndex:0, inRange:{ color:['#1b6fa8','#00b4ff','#00e5ff'] } },
        tooltip:{ trigger:'item', backgroundColor:'rgba(14,32,56,.92)', borderColor:'#1b3a5c', textStyle:{ color:'#cfe8ff' },
          formatter:function(p){
            try{
              if(p.componentType==='geo'){ const n=p.name||''; const c=(self.cityCountMap&&self.cityCountMap[n])||0; return n + (c?('：'+c+' 次'):''); }
              if(p.seriesId==='points'){ const n=p.name||''; const c=(p.data&&p.data.count)||((self.cityCountMap&&self.cityCountMap[n])||0); return n + (c?('：'+c+' 次'):''); }
              if(p.seriesId==='flylines'){ return (p.data && (p.data.name || p.data.city)) || ''; }
            }catch(e){}
            return p.name;
          } },
        series:[
          { id:'points', name:'攻击源', type:'effectScatter', coordinateSystem:'geo', data:[],
            symbolSize:function(val){ const v=(val&&val[2])?Number(val[2]):1; return 6 + Math.min(12, Math.sqrt(v)*3); },
            showEffectOn:'render', rippleEffect:{ brushType:'stroke', scale:3 },
            itemStyle:{ color:'#ff6b6b', shadowBlur:14, shadowColor:'rgba(255,107,107,.5)' },
            label:{ show:true, formatter:'{b}', position:'right', color:'#9fe8ff', fontSize:10 }, zlevel:3 },
          { id:'flylines', name:'攻击轨迹', type:'lines', coordinateSystem:'geo', data:[], zlevel:2, blendMode:'lighter',
            effect:{ show:true, period:4, trailLength:0.7, symbol:'arrow', symbolSize:8, color:'#00e5ff' },
            lineStyle:{ color:'#00e5ff', width:2, opacity:.9, curveness:.28 } }
        ]
      }, false, true);
      this.mapReady = true;
      try{ this.map.off('click'); }catch(e){}
      this.map.on('click', ev=>{
        try{
          if(ev && ev.componentType === 'geo' && ev.name){
            const code = this.nameToAdcode[ev.name];
            if(code){ this.loadRegion(code); return; }
          }
          if(ev && ev.seriesId === 'points' && ev.data && ev.data.city){
            this.$router.push({ path:'/logs', query:{ sourceCity: ev.data.city } });
          }
        }catch(e){}
      });
      try{ this.map.getZr().off('dblclick'); }catch(e){}
      this.map.getZr().on('dblclick', ()=>{ this.loadChina(); });
    },
    updateMapData(cityTop){
      const pts=[], realPts=[];
      (cityTop||[]).slice(0,10).forEach(it=>{
        const city=(it&&it.city)||'';
        if(!city) return;
        let coord=this.coordForCity(city);
        if(!coord) return;
        if(city==='未知'){
          const base=this.currentGeoCenter||this.geoCoordMap['中国'];
          coord=[Number(base[0])-25, Number(base[1])+15];
        }
        const cnt=Number(it.total||0);
        const p={ name:city, value:[coord[0],coord[1],6], city:city, count:cnt };
        pts.push(p); realPts.push(p);
      });
      const gz=this.coordForCity('广州市')||this.geoCoordMap['中国'];
      const lines=realPts.map(p=>({ name:String(p.city||''), coords:[[p.value[0],p.value[1]],[gz[0],gz[1]]] }));
      pts.push({ name:'防护中心', value:[gz[0],gz[1],8], city:'广州市' });
      this.map.setOption({ series:[{ id:'points', data:pts }, { id:'flylines', data:lines }] }, false, true);
    },
    coordForCity(city){
      if(this.ipCoordCache[city]) return this.ipCoordCache[city];
      const key = String(city||'').replace(/\s+/g,'');
      let c = this.CITY_COORDS[key] || this.nameToCoord[key];
      if(!c){
        const simple = key.replace(/(市|区|县|自治州|地区|盟)$/,'');
        c = this.CITY_COORDS[simple+'市'] || this.CITY_COORDS[simple] || this.nameToCoord[simple+'市'] || this.nameToCoord[simple];
      }
      if(!c){
        const base = this.geoCoordMap['中国'];
        const h = this.hashCode(city||'');
        c = [ base[0] + ((Math.abs(h)%1000)/1000 - 0.5)*2.0, base[1] + ((Math.abs(h*7)%1000)/1000 - 0.5)*1.5 ];
      }
      this.ipCoordCache[city] = c;
      return c;
    },
    hashCode(str){
      let h = 5381;
      for(let i=0;i<str.length;i++){ h = ((h<<5) + h) + str.charCodeAt(i); h|=0; }
      return h;
    },
    async ensureChinaMap(){
      if(this._chinaReady) return true;
      try{
        const res = await fetch('/map/中华人民共和国.json', { cache:'force-cache' });
        if(res.ok){
          const geo = await res.json();
          echarts.registerMap('china', geo);
          this.nameToAdcode = {}; this.nameToCoord = {};
          try{
            ((geo && geo.features) || []).forEach(f=>{
              if(f && f.properties && f.properties.name){
                const nm=f.properties.name;
                if(f.properties.adcode) this.nameToAdcode[nm]=String(f.properties.adcode);
                const cp=f.properties.centroid||f.properties.center;
                if(Array.isArray(cp) && cp.length>=2) this.nameToCoord[nm]=[Number(cp[0]),Number(cp[1])];
              }
            });
          }catch(e){}
          this._chinaReady = true;
          return true;
        }
      }catch(e){}
      return false;
    },
    loadChina(){
      this.currentMapName='china';
      this.currentGeoCenter=null;
      if(this.map){ this.map.setOption({ geo:{ map:'china', center:null, zoom:1 } }, false, true); }
      try{ this.updateMapData(this.lastCityTop||[]); }catch(e){}
    },
    loadRegion(code){
      try{
        const normalized = String(code).replace(/_full$/,'');
        const center = this.nameToCoord[normalized] || this.nameToCoord[code] || null;
        const geoOpt = {};
        if(Array.isArray(center) && center.length>=2){
          geoOpt.center=[Number(center[0]),Number(center[1])];
          geoOpt.zoom=1.2;
          this.currentGeoCenter=geoOpt.center;
        }
        this.map.setOption({ geo:geoOpt }, false, true);
        this.updateMapData(this.lastCityTop||[]);
      }catch(e){}
    }
  }
}
