window.TplAttackTypesPath = 'templates/attack-types.html';

window.ViewAttackTypes = {
    template: '#tpl-attack-types',

    data() {
        return {
            loading: false,
            items: [],
            dialogVisible: false,
            dialogTitle: '',
            form: {}
        };
    },

    created() {
        this.load();
    },

    methods: {
        async load() {
            const { data } = await axios.get('/api/attacktype/lists');
            this.items = data.data || [];
        },

        openCreate() {
            this.dialogTitle = '新增攻击类型';
            this.form = {};
            this.dialogVisible = true;
        },

        edit(row) {
            this.dialogTitle = '编辑攻击类型';
            this.form = Object.assign({}, row);
            this.dialogVisible = true;
        },

        async save() {
            if (this.form.attackTypesId) {
                await axios.post('/api/attacktype/update', this.form);
            } else {
                await axios.post('/api/attacktype/add', this.form);
            }

            this.$message.success('已保存');
            this.dialogVisible = false;

            await this.load();

            // 刷新全局攻击类型缓存（旧写法 SYSTEM_UTILS.attackTypes 不存在，缓存从未真正刷新）
            await window.ATTACK_TYPE_STORE.refresh();
        },

        async del(row) {
            await this.$confirm('确认删除该攻击类型？', '提示');
            await axios.get('/api/attacktype/delete', {
                params: { id: row.attackTypesId }
            });

            this.$message.success('已删除');
            await this.load();

            await window.ATTACK_TYPE_STORE.refresh();
        }
    }
};
