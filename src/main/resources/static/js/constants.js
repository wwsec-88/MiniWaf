// 系统常量配置
window.SYSTEM_CONSTANTS = {
  // 危险等级映射
  DANGER_LEVELS: {
    1: '低',
    2: '中', 
    3: '高',
    4: '严重'
  },

  // 危险等级标签类型
  DANGER_TAG_TYPES: {
    1: 'info',
    2: 'warning',
    3: 'warning',
    4: 'danger'
  },

  // 字段类型选项（与后端字段保持一致）
  FIELD_TYPES: [
    { label: 'uri', value: 'uri' },
    { label: 'uploaded_file_exts', value: 'uploaded_file_exts' },
    { label: 'content_type', value: 'content_type' },
    { label: 'http_method', value: 'http_method' },
    { label: 'user_agent', value: 'user_agent' },
    { label: 'request_filename', value: 'request_filename' },
    { label: 'request_cookies', value: 'request_cookies' },
    { label: 'request_headers', value: 'request_headers' },
    { label: 'request_body', value: 'request_body' },
    { label: 'args', value: 'args' },
    { label: 'args_get', value: 'args_get'},
    { label: 'args_post', value: 'args_post' }
  ],

  // 匹配方式选项
  MATCH_TYPES: [
    { label: 'contains', value: 'contains' },
    { label: 'regex', value: 'regex' },
    { label: 'equals', value: 'equals' }
  ],

  // 动作选项
  ACTIONS: [
    { label: 'block', value: 'block' },
    { label: 'log', value: 'log' },
    { label: 'pass', value: 'pass' }
  ],

  // 启用状态选项
  ENABLE_OPTIONS: [
    { label: '启用', value: true },
    { label: '停用', value: false }
  ]
};
window.ATTACK_TYPE_STORE = {
  loaded: false,
  loading: false,
  map: {},
  options: [],

  async ensureLoaded(force = false){
    if (this.loading) return;
    if (this.loaded && !force) return;

    this.loading = true;
    try{
      const { data } = await axios.get('/api/attacktype/lists');
      const list = (data && data.data) || [];

      const map = {};
      const opts = [];

      list.forEach(x => {
        const id = Number(x.attackTypesId);
        const name = x.attackDsp || String(id);
        map[id] = name;
        opts.push({ value: id, label: name });
      });

      this.map = map;
      this.options = opts;
      this.loaded = true;
    } finally {
      this.loading = false;
    }
  },

  // ⭐ 新增：显式刷新
  async refresh(){
    this.loaded = false;
    await this.ensureLoaded(true);
  },

  text(id){
    const key = Number(id);
    return this.map[key] || id;
  }
};

// 工具函数
window.SYSTEM_UTILS = {
  // 获取攻击类型文本
  async initAttackTypes(force){ await window.ATTACK_TYPE_STORE.ensureLoaded(force); },
  getAttackTypeText(type){
    return window.ATTACK_TYPE_STORE
        ? window.ATTACK_TYPE_STORE.text(type)
        : type;
  },
  getAttackTypeOptions(){ return window.ATTACK_TYPE_STORE.options || []; },


  // 获取危险等级文本
  getDangerLevelText(level) {
    return window.SYSTEM_CONSTANTS.DANGER_LEVELS[level] || level;
  },

  // 获取危险等级标签类型
  getDangerTagType(level) {
    return window.SYSTEM_CONSTANTS.DANGER_TAG_TYPES[level] || 'info';
  },

  // 判断是否严重等级
  isSevere(level) {
    return Number(level) === 4;
  }
};
