window.TplRulesSitePath = 'templates/rules-site.html';

window.ViewRulesSite = {
  template: '#tpl-rules-site',

  data(){
    return {
      loading: false,
      items: [],
      total: 0,

      query: {
        page: 1,
        size: 10,
        siteId: undefined
      },

      dialogVisible: false,
      dialogTitle: '',
      form: {},

      // ✅ 动态攻击类型
      attackTypeOptions: []
    };
  },

  // ✅ 正确的 created
  async created(){
    // 1️⃣ 加载攻击类型
    await window.SYSTEM_UTILS.initAttackTypes();

    // 2️⃣ 绑定选项
    this.attackTypeOptions = window.SYSTEM_UTILS.getAttackTypeOptions();

    // 3️⃣ 加载规则列表
    this.load();
  },

  methods:{
    formatTs(ts){
      return window.formatTs ? window.formatTs(ts) : ts;
    },

    // ====== 常量系统 ======
    getAttackTypeText(type){
      return window.SYSTEM_UTILS.getAttackTypeText(type);
    },
    getDangerLevelText(level){
      return window.SYSTEM_UTILS.getDangerLevelText(level);
    },
    getDangerTagType(level){
      return window.SYSTEM_UTILS.getDangerTagType(level);
    },
    isSevere(level){
      return window.SYSTEM_UTILS.isSevere(level);
    },

    // ====== 列表 ======
    async load(){
      this.loading = true;
      try{
        let resp;
        const payload = {
          page: this.query.page,
          size: this.query.size,
          siteId: this.query.siteId
        };

        try{
          resp = await window.httpGetWithBody('/api/rule/site/lists', payload);
        }catch(e){
          resp = await axios.post('/api/rule/site/lists', payload);
        }

        const outer = resp && resp.data;
        const res = (outer && outer.data) || { records: [], data: [], total: 0 };

        this.items = res.records || res.data || [];
        this.total = res.total || this.items.length;
      } finally {
        this.loading = false;
      }
    },

    // ====== 新增 ======
    openCreate(){
      this.dialogTitle = '新增规则';
      this.form = {
        siteId: this.query.siteId,
        fieldType: 'uri',
        matchType: 'contains',
        pattern: '',
        action: 'block',
        enabled: true,
        dangerLevel: 1,
        // ✅ 不写死
        attackType: this.attackTypeOptions[0]?.value
      };
      this.dialogVisible = true;
    },

    // ====== 编辑 ======
    edit(row){
      this.dialogTitle = '编辑规则';
      this.form = Object.assign({}, row);
      this.dialogVisible = true;
    },

    // ====== 保存 ======
    async save(){
      if(this.form.ruleId){
        await axios.post('/api/rule/site/update', this.form);
      }else{
        await axios.post('/api/rule/site/add', this.form);
      }
      this.$message.success('已保存');
      this.dialogVisible = false;
      this.load();
    },

    // ====== 删除 ======
    async del(row){
      await this.$confirm('确定删除该规则？','提示');
      await axios.get('/api/rule/site/delete', {
        params:{ ruleId: row.ruleId }
      });
      this.load();
    }
  }
};
