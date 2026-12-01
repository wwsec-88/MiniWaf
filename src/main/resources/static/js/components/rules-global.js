window.TplRulesGlobalPath = 'templates/rules-global.html';

window.ViewRulesGlobal = {
  template: '#tpl-rules-global',

  data(){
    return {
      loading: false,
      items: [],
      total: 0,

      // 查询条件
      query: {
        page: 1,
        size: 10,
        enabled: undefined,
        dangerLevel: undefined,
        attackType: undefined,
        pattern: ''
      },

      dialogVisible: false,
      dialogTitle: '',
      form: {},

      // ✅ 动态攻击类型选项（核心）
      attackTypeOptions: []
    };
  },

  // ✅ 正确的 created（只保留一个）
  async created(){
    // 1️⃣ 加载攻击类型
    await window.SYSTEM_UTILS.initAttackTypes();

    // 2️⃣ 绑定到页面
    this.attackTypeOptions = window.SYSTEM_UTILS.getAttackTypeOptions();

    // 3️⃣ 再加载规则列表
    this.load();
  },

  methods:{
    formatTs(ts){
      return window.formatTs ? window.formatTs(ts) : ts;
    },

    // ====== 文本映射 ======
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

    // ====== 列表加载 ======
    async load(){
      this.loading = true;
      try{
        const payload = {
          page: this.query.page,
          size: this.query.size
        };

        if(this.query.enabled !== undefined)
          payload.enabled = this.query.enabled;

        if(this.query.dangerLevel !== undefined && this.query.dangerLevel !== '')
          payload.dangerLevel = this.query.dangerLevel;

        if(this.query.attackType !== undefined && this.query.attackType !== '')
          payload.attackType = this.query.attackType;

        if(this.query.pattern)
          payload.pattern = this.query.pattern;

        const { data } = await axios.post('/api/rule/global/lists', payload);
        const res = (data && data.data) || { records: [], total: 0 };

        this.items = res.records || [];
        this.total = res.total || this.items.length;
      } finally {
        this.loading = false;
      }
    },

    // ====== 重置 ======
    reset(){
      this.query = {
        page: 1,
        size: 10,
        enabled: undefined,
        dangerLevel: undefined,
        attackType: undefined,
        pattern: ''
      };
      this.load();
    },

    // ====== 新增 ======
    openCreate(){
      this.dialogTitle = '新增规则';
      this.form = {
        fieldType: 'uri',
        matchType: 'contains',
        pattern: '',
        action: 'block',
        enabled: true,
        dangerLevel: 1,
        // ✅ 默认取第一个攻击类型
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
        await axios.post('/api/rule/global/update', this.form);
      }else{
        await axios.post('/api/rule/global/add', this.form);
      }
      this.$message.success('已保存');
      this.dialogVisible = false;
      this.load();
    },

    // ====== 删除 ======
    async del(row){
      await this.$confirm('确定删除该规则？', '提示');
      await axios.get('/api/rule/global/delete', {
        params: { ruleId: row.ruleId }
      });
      this.$message.success('已删除');
      this.load();
    }
  }
};
