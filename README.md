# miniWAF

一个轻量级、可管理的 **Web 应用防火墙(WAF)** / 反向代理防护系统。基于 Spring Boot + Netty 构建,内置 Web 管理控制台(无需单独部署前端),开箱即用地提供 SQL 注入 / XSS / 命令注入 / 目录遍历等常见 Web 攻击的检测与拦截、IP 黑白名单、CC 攻击防护、攻击日志审计与可视化大屏。

## 界面预览

| | |
|---|---|
| ![安全大屏](docs/screenshots/bigscreen.png) **安全态势大屏(支持全屏)** | ![仪表盘](docs/screenshots/dashboard.png) **仪表盘** |
| ![站点管理](docs/screenshots/sites.png) **站点管理** | ![规则引擎](docs/screenshots/rules.png) **规则引擎(全局/站点规则)** |
| ![防护日志](docs/screenshots/logs.png) **防护日志(请求完整回放)** | ![登录](docs/screenshots/login.png) **登录** |

## 功能特性

- **反向代理接入**:为后端站点启动独立监听端口,流量经 WAF 检测后转发,对后端零侵入
- **规则引擎**:全局规则 + 站点级规则,支持 `contains / regex / equals` 三种匹配、多层解码检测(URL/双重 URL/Base64)、命中后 `block / log / pass`
- **防护等级**:站点支持 0(仅代理)/ 低 / 中 / 高 四档,按规则危险等级自动降级动作
- **IP 黑白名单**:支持单 IP、CIDR 网段、IP 区间;全局与站点两级
- **CC 攻击防护**:按站点配置频率阈值与时间窗口,超限自动封禁、到期自动解封,记录可入库追溯
- **攻击日志审计**:完整记录请求头/请求体/命中的规则/危险等级,支持多条件检索、单条详情回放
- **可视化大屏**:深色科技风、支持一键全屏;攻击趋势、类型/危险等级分布、Top IP / URI、攻击来源地理飞线图、实时攻击播报
- **RBAC 权限管理**:用户 / 角色 / 菜单(目录-菜单-接口)三级授权,接口级(F 类)权限精确到 API 前缀
- **AI 智能研判**(可选):对接硅基流动等 OpenAI 兼容接口,对攻击日志一键研判
- **HTTPS 支持**:WAF ↔ 浏览器侧支持 TLS 证书,WAF ↔ 后端支持 HTTPS 回源(可配置信任证书)

## 技术架构

```
                         ┌────────────────────────────────────────────┐
   浏览器/攻击者           │                miniWAF                     │
       │                 │                                            │
       │  HTTP(S)        │  Netty 反向代理 (ReverseProxyServer)        │
       ▼                 │   ├─ IP 黑白名单 (Redis)                    │
 ┌──────────┐            │   ├─ CC 防护 (Redis 原子计数)               │
 │ 目标站点  │◄───────────┤   ├─ 规则引擎 (WafChecker + 多层解码)       │
 │ (后端)   │            │   └─ 攻击日志 (异步入库 + 归属地)            │
 └──────────┘            │                                            │
       ▲                 │  Spring Boot 管理面 (:9191)                  │
       │                 │   ├─ REST API + JWT 认证 + RBAC             │
   管理员浏览器 ──────────┤   ├─ Vue2 + Element UI 管理控制台            │
                         │   └─ MySQL(配置/日志) + Redis(运行时状态)  │
                         └────────────────────────────────────────────┘
```

| 层 | 技术 |
|---|---|
| 管理后端 | Spring Boot 2.6、MyBatis、MySQL、Redis、JJWT |
| 流量代理 | Netty 4(HttpObjectAggregator 聚合检测后转发) |
| 检测引擎 | 自研规则引擎(WafChecker)+ 宽容多层解码(SmartDecoder) |
| 管理前端 | Vue 2 + Vue Router + Element UI + ECharts(本地静态资源,随 jar 托管) |

## 快速开始

### 环境要求

- JDK 8+(`mvn compile` 已在 JDK 23 下验证通过)
- Maven 3.6+
- MySQL 5.7+ / 8.x
- Redis 5+

### 1. 初始化数据库

```bash
mysql -u root -p -e "CREATE DATABASE miniwaf DEFAULT CHARACTER SET utf8mb4;"
mysql -u root -p miniwaf < src/miniwaf.sql
```

`src/miniwaf.sql` 含全部表结构与内置示例攻击规则(SQL 注入/XSS/命令注入/文件包含/路径遍历/扫描器 UA 等)。

### 2. 配置

开发模式默认读取 `src/main/resources/application-local.properties`(已被 `.gitignore` 忽略),可直接写入本地密码:

```properties
spring.datasource.password=你的MySQL密码
spring.redis.password=你的Redis密码
ai.sf.api-key=sk-xxxx        # 可选,AI 研判功能
```

生产部署建议全部使用环境变量:

| 环境变量 | 说明 | 默认 |
|---|---|---|
| `MINIWAF_DB_USERNAME` | MySQL 用户名 | `root` |
| `MINIWAF_DB_PASSWORD` | MySQL 密码 | 空 |
| `MINIWAF_REDIS_HOST` / `MINIWAF_REDIS_PORT` / `MINIWAF_REDIS_PASSWORD` | Redis 连接 | `127.0.0.1:6379` / 空 |
| `MINIWAF_JWT_SECRET` | JWT 签名密钥(≥32 字节随机,`openssl rand -base64 48`) | 空(启动时临时生成,重启失效) |
| `MINIWAF_ADMIN_PASSWORD` | 首次启动的 admin 初始密码(需 ≥8 位且含字母/数字/特殊字符中至少两类) | 随机生成 |
| `AI_SF_API_KEY` / `AI_SF_BASE_URL` | AI 研判凭据与地址 | 空 / 硅基流动 |

### 3. 生成 TLS 证书(仅 HTTPS 站点需要)

```bash
mkdir -p certs
openssl req -x509 -newkey rsa:2048 -nodes -days 365 \
  -keyout certs/backend.key -out certs/backend.crt \
  -subj "/CN=www.miniwaf.com"
```

> `certs/` 目录已被 `.gitignore` 排除,**私钥请勿提交进仓库**。

### 4. 启动

```bash
mvn spring-boot:run
# 或打包后运行
mvn clean package -DskipTests && java -jar target/miniWaf-0.0.1-SNAPSHOT.jar
```

- 管理控制台:`http://localhost:9191/`
- 首次启动自动创建 `admin` 账号,初始密码**仅打印在控制台**(不写入日志),请登录后立即修改;也可用 `MINIWAF_ADMIN_PASSWORD` 预设。

### Docker 一键部署(推荐体验方式)

仓库自带 `docker/` 编排(MySQL + Redis + miniWAF + 演示后端 nginx):

```bash
mvn clean package -DskipTests
cp target/miniWaf-0.0.1-SNAPSHOT.jar docker/
cd docker && docker compose up -d --build
```

- 管理控制台:`http://<主机>:9191`,初始密码见 compose 中 `MINIWAF_ADMIN_PASSWORD`
- 数据库/Redis 账号、JWT 密钥等均通过 compose 环境变量注入(应用专用账号 `miniwaf`,非 root)
- 站点监听端口段已映射 `7800-7820`,创建站点时 `localPort` 在此范围选择即可
- 演示后端为 compose 内的 `demo-site`(nginx),站点配置 `targetIp=demo-site, targetPort=80`

### 5. 添加受保护站点

登录后在「站点管理」中创建:填写后端 `targetIp:targetPort` 与本地监听 `localPort`,选择是否 HTTPS 回源、防护等级与 CC 参数,点击启动即可。此后访问 `http://WAF主机:localPort` 的流量都会经过 WAF 检测。

## 核心概念

### 防护等级(protectLevel)

| 等级 | 行为 |
|---|---|
| 0 | 仅代理,命中只记日志,不拦截 |
| 1(低) | 仅拦截危险等级 3~4(高危/严重) |
| 2(中) | 拦截危险等级 2~4 |
| 3(高) | 拦截全部命中规则(默认) |

### 规则字段说明

| 字段 | 说明 |
|---|---|
| `fieldType` | 检测对象:`args`(全部参数)、`args_get`、`args_post`、`request_body`、`uri`、`query`(完整 query 串)、`request_headers`(`header`)、`request_cookies`(`cookie`)、`user_agent`、`request_filename`、`http_method`、`content_type`、`uploaded_file_exts` |
| `matchType` | `contains` / `equals` / `regex`(统一忽略大小写;正则语法错误的规则会被跳过) |
| `pattern` | 匹配内容;`regex` 时为正则表达式(最长 2048 字符) |
| `action` | `block` 拦截 / `log` 仅记录 / `pass` 放行 |
| `dangerLevel` | 1 低危 ~ 4 严重(影响防护等级降级) |
| `attackType` | 攻击类型 1~12(见「数据字典」) |

参数**名**与参数值都参与检测;URL/双重 URL/Base64 编码载荷会被解码后再匹配。

### CC 防护语义

固定时间窗口(自窗口内首个请求起 `ccWindow` 秒)内,同一 IP 请求数超过 `ccThreshold` 即判定 CC 攻击,封禁 `ccWindow` 秒后自动解封;计数使用 Redis 原子递增,并发请求无法绕过阈值。

### 数据字典

攻击类型(可在「攻击类型管理」中自行增改,下表为 `src/miniwaf.sql` 内置):

| ID | 名称 | 说明 |
|---|---|---|
| 1 | SQL Injection | SQL 注入 |
| 2 | XSS | 跨站脚本攻击 |
| 3 | LFI | 本地文件包含 |
| 4 | RFI | 远程文件包含 |
| 5 | Command Injection | 命令注入 |
| 6 | Common Web Attack | 常见 Web 攻击 |
| 7 | Path Traversal | 路径遍历 |
| 8 | Other Attacks | 其他攻击 |
| 9 | Web Crawler | 网络爬虫 |
| 10 | User Login | 用户登录 |
| 11 | Upload File | 文件上传 |
| 12 | SSRF | SSRF |

危险等级:1 低危、2 中危、3 高危、4 严重。

## 权限模型

- `admin` 角色:全部管理接口。
- 其他角色:**默认拒绝**,仅可访问自助接口(`/api/user/me`、`/api/user/change-password`、`/api/auth/refresh` 等);其余 API 需通过 RBAC 的 **F 类菜单(接口权限)** 按路径前缀显式授权(如授予 `/api/log` 允许访问日志接口)。
- 用户管理(创建/删除/改角色/重置密码)仅限 admin,防止低权限账号自我提权。

## API 文档

完整 REST API 说明见 [API接口文档.md](API接口文档.md)(登录、站点管理、规则管理、IP ACL、CC 记录、日志查询等)。统一响应格式:

```json
{ "code": 200, "message": "success", "data": {} }
```

## 安全设计说明

- **认证**:JWT(HS512),默认 30 分钟过期;`/api/auth/refresh` 续期时实时查库,账号被禁用/降权后旧 token 立即失效;密码使用 BCrypt 存储,接口响应永不输出密码字段。
- **管理面鉴权**:路径经容器规范化后匹配(堵住 `/api;/xxx`、编码绕过),默认拒绝 + RBAC 授权;登录失败按「账号+IP」锁定(5 次 / 30 分钟),单 IP 失败 20 次临时锁定(防撞库)。
- **取真实 IP**:黑白名单与 CC 防护使用 TCP 对端地址,**不信任 X-Forwarded-For**(不可伪造)。因此部署在 CDN/上级反代之后时,所有请求会显示为上游 IP,请自行扩展真实 IP 透传逻辑。
- **日志隐私**:WAF 日志会保存完整请求头/请求体(含 Cookie、Authorization 等),属检测取证需要;日志接口已收敛到 RBAC 授权范围,请勿授予低权限角色。**开源部署前请修改初始密码并轮换所有凭据。**

## 开源部署前检查清单

- [ ] 轮换 MySQL / Redis 密码与 AI 平台 API Key(历史配置文件中出现过的凭据一律视为已泄露)
- [ ] 设置 `MINIWAF_JWT_SECRET` 随机密钥
- [ ] 重新生成 `certs/` 下的证书与私钥
- [ ] 确认 `.gitignore` 生效(`certs/`、`uploads/`、`application-local.properties` 不入库)

## 已知限制与路线图

- multipart 上传的**文件内容**暂不参与规则检测(仅文件名/扩展名),webshell 上传防护依赖扩展名规则;计划支持文件内容扫描
- 正则规则无匹配超时保护,复杂回溯正则可能拖慢检测线程;请只添加可信正则(已内置编译缓存)
- JSON 请求体仅解析顶层字段,深层嵌套/非常规编码(GBK 等)的参数可能漏检 `args` 类规则(仍受 `request_body` 全文规则覆盖)
- 管理端删除/启停类接口使用 GET 动词(历史遗留),建议后续改 POST/DELETE
- 日志详情中的敏感头(Authorization/Cookie)暂无脱敏,建议内网部署或后续加脱敏
- Spring Boot 2.6 / Netty 4.1.68 版本偏旧,计划升级到受支持的版本线

## License

[MIT](LICENSE)
