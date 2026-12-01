window.TplUsersPath = 'templates/users.html';

window.ViewUsers = {
    template: '#tpl-users',
    data() {
        return {
            loading: false,
            items: [],
            total: 0,
            query: { page: 1, size: 20 },

            dialogVisible: false,
            dialogTitle: '',
            form: {},

            pwdVisible: false,
            pwdForm: { userId: '', oldPassword: '', newPassword: '', confirmPassword: '' },

            // RBAC
            roleOpts: [],           // [{roleId, roleKey, roleName}]
            roleMap: {},            // userId -> [roleId,...]
            roleVisible: false,
            roleForm: { userId: '', roleIds: [] },

            // 编辑时是否同步“默认角色”到 RBAC（默认 false：避免覆盖你手动多角色）
            syncRoleOnEdit: false,
        };
    },

    created() {
        this.load();
    },

    computed: {
        pagedItems() {
            const start = (this.query.page - 1) * this.query.size;
            return (this.items || []).slice(start, start + this.query.size);
        },
        hasRbacRoles() {
            return Array.isArray(this.roleOpts) && this.roleOpts.length > 0;
        }
    },

    methods: {
        formatTs(ts) { return window.formatTs ? window.formatTs(ts) : ts; },

        // admin/user 字段兜底显示名
        roleKeyLabel(roleKey) {
            const m = { admin: '管理员', user: '普通用户' };
            return m[roleKey] || roleKey || '';
        },

        // RBAC优先显示，否则用 row.role 兜底
        getRoleNames(userId, rowRoleKey) {
            const ids = this.roleMap[userId] || [];
            if (ids.length) {
                const id2name = {};
                (this.roleOpts || []).forEach(r => { id2name[r.roleId] = r.roleName; });
                const names = ids.map(id => id2name[id] || id).filter(Boolean);
                if (names.length) return names.join(', ');
            }
            if (rowRoleKey) return this.roleKeyLabel(rowRoleKey);
            return '-';
        },

        // roleKey -> roleId（用于无RBAC兜底时尝试写入RBAC）
        resolveRoleIdByKey(roleKey) {
            const key = roleKey || 'user';
            const r = (this.roleOpts || []).find(x => x.roleKey === key);
            return r ? r.roleId : null;
        },

        async load() {
            this.loading = true;
            try {
                // 1) users
                const { data } = await axios.get('/api/user/lists');
                const list = (data && data.data) || [];
                this.items = Array.isArray(list) ? list : (list.records || list.data || []);
                this.total = (Array.isArray(this.items) ? this.items.length : 0);

                // 2) roles
                await this.loadRoleOptions();

                // 3) user-role map
                await this.loadUsersRoles();
            } finally {
                this.loading = false;
            }
        },

        async loadRoleOptions() {
            try {
                const { data } = await axios.get('/api/rbac/roles');
                this.roleOpts = (data && data.data) || [];
            } catch (e) {
                this.roleOpts = [];
            }
        },

        async loadUsersRoles() {
            const reqs = (this.items || []).map(u =>
                axios.get('/api/rbac/user/roles', { params: { userId: u.userId } })
                    .then(({ data }) => { this.roleMap[u.userId] = (data && data.data) || []; })
                    .catch(() => { this.roleMap[u.userId] = []; })
            );
            await Promise.all(reqs);
        },

        reset() {
            this.query = { page: 1, size: 20 };
            this.load();
        },

        // 新增：默认角色优先给 RBAC 第一项（如果存在）
        openCreate() {
            this.dialogTitle = '新增用户';
            const firstRoleId = this.hasRbacRoles ? (this.roleOpts[0] && this.roleOpts[0].roleId) : null;

            this.form = {
                username: '',
                password: '',
                email: '',
                status: 'active',

                // 有RBAC时用 roleId
                defaultRoleId: firstRoleId,

                // 无RBAC兜底时用 roleKey
                role: 'user',
            };

            this.dialogVisible = true;
        },

        // 编辑：保留字段，并尽量把 defaultRoleId 回填成“当前RBAC的第一个角色”
        edit(row) {
            this.dialogTitle = '编辑用户';
            const { password, ...rest } = row || {};

            const currentRoleIds = this.roleMap[row.userId] || [];
            const defaultRoleId = (currentRoleIds && currentRoleIds.length) ? currentRoleIds[0] : (this.hasRbacRoles ? this.roleOpts[0].roleId : null);

            this.form = Object.assign({}, rest, {
                defaultRoleId,
                role: rest.role || 'user',
            });

            this.dialogVisible = true;
        },

        // 保存：新增后写入 RBAC 默认角色；无RBAC才用 roleKey兜底
        async save() {
            // 新增用户校验密码强度
            if (!this.form.userId) {
                if (!window.isStrongPassword(this.form.password || '')) {
                    this.$message.error('密码至少8位，且需包含字母/数字/特殊字符中至少两种');
                    return;
                }
            } else {
                if (this.form.password !== undefined) delete this.form.password;
            }

            if (!this.form.username) { this.$message.error('请输入用户名'); return; }
            if (!this.form.email) { this.$message.error('请输入邮箱'); return; }

            let savedUserId = this.form.userId;

            if (this.form.userId) {
                await axios.post('/api/user/update', this.form);
            } else {
                const resp = await axios.post('/api/user/create', this.form);
                const d = resp && resp.data && resp.data.data;
                savedUserId = (d && (d.userId || d.id)) || null;
            }

            // 如果新增没拿到 userId，就 load 后按 username/email 找
            if (!this.form.userId && !savedUserId) {
                await this.load();
                const found = (this.items || []).find(x => x.username === this.form.username)
                    || (this.items || []).find(x => x.email === this.form.email);
                savedUserId = found && found.userId;
            }

            // ✅ 写 RBAC 默认角色
            if (savedUserId) {
                // 有RBAC：直接用 roleId
                if (this.hasRbacRoles && this.form.defaultRoleId) {
                    await this.ensureRbacRole(savedUserId, [this.form.defaultRoleId], { onlyWhenEmpty: true });
                } else {
                    // 无RBAC：用 roleKey 兜底，能映射到 roleId 就写，映射不到就不写
                    const rid = this.resolveRoleIdByKey(this.form.role || 'user');
                    if (rid) {
                        await this.ensureRbacRole(savedUserId, [rid], { onlyWhenEmpty: true });
                    }
                }

                // 编辑时是否同步（默认关，避免覆盖你手动多角色）
                if (this.form.userId && this.syncRoleOnEdit) {
                    if (this.hasRbacRoles && this.form.defaultRoleId) {
                        await this.ensureRbacRole(savedUserId, [this.form.defaultRoleId], { onlyWhenEmpty: false });
                    }
                }
            }

            this.$message.success('已保存');
            this.dialogVisible = false;
            await this.load();
        },

        // 写入 RBAC：onlyWhenEmpty=true 不覆盖已有角色
        async ensureRbacRole(userId, roleIds, opt) {
            const onlyWhenEmpty = (opt && opt.onlyWhenEmpty !== undefined) ? opt.onlyWhenEmpty : true;
            const current = this.roleMap[userId] || [];
            if (onlyWhenEmpty && current.length) return;

            await axios.post('/api/rbac/user/set-roles', { userId, roleIds });
            this.roleMap[userId] = roleIds.slice(0);
        },

        async del(row) {
            await this.$confirm('确定删除该用户？', '提示');
            await axios.post('/api/user/del', null, { params: { userId: row.userId } });
            this.$message.success('已删除');
            this.load();
        },

        openPwd(row) {
            this.pwdForm = { userId: String(row.userId || ''), oldPassword: '', newPassword: '', confirmPassword: '' };
            this.pwdVisible = true;
        },

        async changePwd() {
            if (this.pwdForm.newPassword !== this.pwdForm.confirmPassword) {
                this.$message.error('两次输入的新密码不一致');
                return;
            }
            if (!window.isStrongPassword(this.pwdForm.newPassword || '')) {
                this.$message.error('新密码至少8位，且需包含字母/数字/特殊字符中至少两种');
                return;
            }
            await axios.post('/api/user/admin-change-password', {
                userId: this.pwdForm.userId,
                oldPassword: this.pwdForm.oldPassword,
                newPassword: this.pwdForm.newPassword
            });
            this.$message.success('已修改');
            this.pwdVisible = false;
        },

        openRole(row) {
            this.roleForm = {
                userId: row.userId,
                roleIds: (this.roleMap[row.userId] || []).slice(0)
            };
            this.roleVisible = true;
        },

        async saveRoles() {
            if (!this.roleForm.roleIds || !this.roleForm.roleIds.length) {
                this.$message.error('至少选择一个角色');
                return;
            }
            await axios.post('/api/rbac/user/set-roles', {
                userId: this.roleForm.userId,
                roleIds: this.roleForm.roleIds
            });
            this.$message.success('已保存');
            this.roleVisible = false;
            this.roleMap[this.roleForm.userId] = this.roleForm.roleIds.slice(0);
        }
    }
};
