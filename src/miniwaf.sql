-- 创建数据库
CREATE DATABASE IF NOT EXISTS miniwaf CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE miniwaf;
-- 强制连接字符集为 utf8mb4:防止 mysql 客户端默认 latin1 导入导致中文双重乱码
SET NAMES utf8mb4;

-- 攻击类型表
CREATE TABLE IF NOT EXISTS attack_types (
    attack_types_id INT AUTO_INCREMENT PRIMARY KEY,
    attack_name VARCHAR(50) NOT NULL,
    attack_dsp VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO attack_types (attack_types_id, attack_name, attack_dsp) VALUES
    (1, 'SQL Injection', 'SQL注入'),
    (2, 'XSS', '跨站脚本攻击'),
    (3, 'LFI', '本地文件包含'),
    (4, 'RFI', '远程文件包含'),
    (5, 'Command Injection', '命令注入'),
    (6, 'Common Web Attack', '常见web攻击'),
    (7, 'Path Traversal', '路径遍历'),
    (8, 'Other Attacks', '其他攻击'),
    (9, 'Web Crawler', '网络爬虫'),
    (10, 'User Login', '用户登录'),
    (11, 'Upload File', '文件上传'),
    (12, 'SSRF', 'SSRF');

-- 请求字段类型表
CREATE TABLE IF NOT EXISTS waf_field_types (
    field_type VARCHAR(50) PRIMARY KEY,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入请求字段类型（含别名，规则引擎会把别名映射到规范字段）
INSERT IGNORE INTO waf_field_types (field_type, description)
VALUES
    ('uri', '请求的 URI，通常用于路径遍历和敏感路径匹配'),
    ('query', '完整 URL query 串，参数名/整串载荷检测'),
    ('request_body', '请求的正文内容，通常用于 POST 请求的恶意数据检查'),
    ('uploaded_file_exts', '上传文件的扩展名，用于文件上传防护'),
    ('content_type', '请求中的 Content-Type 头部，检查请求的数据类型'),
    ('http_method', 'HTTP 请求的方法（GET, POST, PUT 等）'),
    ('user_agent', '请求中的 User-Agent 头部，通常用于检测爬虫和恶意工具'),
    ('request_filename', '请求中的文件名，通常用于文件上传防护'),
    ('request_cookies', '请求中的 Cookie 值，常用于检测反射型 XSS 和 CSRF'),
    ('request_headers', '请求的 HTTP 头部信息，通常用于 HTTP 头注入防护'),
    ('args_get', '所有 GET 请求参数，键值对形式'),
    ('args', '所有 GET 或 POST 请求参数，包含字段和文件字段'),
    ('args_post', '所有 POST 请求参数，键值对形式'),
    ('header', 'request_headers 的别名'),
    ('headers', 'request_headers 的别名'),
    ('cookie', 'request_cookies 的别名'),
    ('cookies', 'request_cookies 的别名'),
    ('request_useragent', 'user_agent 的别名'),
    ('useragent', 'user_agent 的别名'),
    ('url', 'uri 的别名'),
    ('filename', 'request_filename 的别名'),
    ('body', 'request_body 的别名'),
    ('method', 'http_method 的别名');


-- 全局规则表
CREATE TABLE IF NOT EXISTS waf_global_rules (
    rule_id INT AUTO_INCREMENT PRIMARY KEY,
    site_id INT NOT NULL DEFAULT 0,
    field_type VARCHAR(50) NOT NULL,
    match_type ENUM('contains', 'regex', 'equals') NOT NULL,
    pattern TEXT NOT NULL,
    action ENUM('block', 'log', 'pass') NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    danger_level INT NOT NULL CHECK (danger_level BETWEEN 1 AND 4),
    attack_type INT,
    created_at BIGINT DEFAULT 0 COMMENT '创建时间戳（毫秒）',
    updated_at BIGINT DEFAULT 0 COMMENT '更新时间戳（毫秒）',

    FOREIGN KEY (field_type) REFERENCES waf_field_types(field_type),
    FOREIGN KEY (attack_type) REFERENCES attack_types(attack_types_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 站点表
CREATE TABLE IF NOT EXISTS waf_sites (
    site_id INT AUTO_INCREMENT PRIMARY KEY,
    target_ip VARCHAR(50) NOT NULL,
    target_port INT NOT NULL CHECK (target_port BETWEEN 1 AND 65535),
    local_port INT NOT NULL CHECK (local_port BETWEEN 1 AND 65535),
    https BOOLEAN DEFAULT FALSE,
    backend_trust_cert_path VARCHAR(255),
    protect_level TINYINT DEFAULT 3,
    cc_protect_enable BOOLEAN DEFAULT TRUE,
    cc_threshold INT DEFAULT 100,
    cc_window INT DEFAULT 60,
    status BOOLEAN DEFAULT FALSE,
    created_at BIGINT DEFAULT 0 COMMENT '创建时间戳（毫秒）',
    updated_at BIGINT DEFAULT 0 COMMENT '更新时间戳（毫秒）',
    INDEX idx_local_port (local_port)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 站点规则表
CREATE TABLE IF NOT EXISTS waf_site_rules (
    rule_id INT AUTO_INCREMENT PRIMARY KEY,
    site_id INT NOT NULL,
    field_type VARCHAR(50) NOT NULL,
    match_type ENUM('contains', 'regex', 'equals') NOT NULL,
    pattern TEXT NOT NULL,
    action ENUM('block', 'log', 'pass') NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    danger_level INT NOT NULL CHECK (danger_level BETWEEN 1 AND 4),
    attack_type INT,
    created_at BIGINT DEFAULT 0 COMMENT '创建时间戳（毫秒）',
    updated_at BIGINT DEFAULT 0 COMMENT '更新时间戳（毫秒）',

    FOREIGN KEY (site_id) REFERENCES waf_sites(site_id),
    FOREIGN KEY (field_type) REFERENCES waf_field_types(field_type),
    FOREIGN KEY (attack_type) REFERENCES attack_types(attack_types_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户表
CREATE TABLE IF NOT EXISTS waf_users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role ENUM('admin', 'user') DEFAULT 'user',
    status ENUM('active', 'inactive') DEFAULT 'active',
    last_login BIGINT DEFAULT 0 COMMENT '最后登录时间戳（毫秒）',
    created_at BIGINT DEFAULT 0 COMMENT '创建时间戳（毫秒）',
    updated_at BIGINT DEFAULT 0 COMMENT '更新时间戳（毫秒）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 日志表
-- 注意：rule_id 可能指向全局规则或站点规则，且历史日志不应阻止规则/攻击类型的删除，
-- 因此 rule_id / attack_type 不建外键（仅建索引）
CREATE TABLE IF NOT EXISTS waf_logs (
    log_id CHAR(36) PRIMARY KEY,
    site_id INT NOT NULL,
    source_ip VARCHAR(45) NOT NULL COMMENT '客户端 IP（兼容 IPv6）',
    source_port VARCHAR(10),
    source_city VARCHAR(50) DEFAULT NULL,
    request_method VARCHAR(10) NOT NULL,
    host VARCHAR(255),
    request_uri TEXT NOT NULL,
    request_headers TEXT,
    request_body TEXT,
    response_headers TEXT COMMENT '响应头',
    response_body TEXT COMMENT '响应体',
    attack_type INT,
    danger_level INT,
    rule_id INT,
    action VARCHAR(20) NOT NULL,
    response_status INT DEFAULT 0,
    log_time BIGINT DEFAULT 0 COMMENT '时间戳（毫秒）',

    FOREIGN KEY (site_id) REFERENCES waf_sites(site_id),
    INDEX idx_site_timestamp (site_id, log_time),
    INDEX idx_client_ip (source_ip),
    INDEX idx_timestamp (log_time),
    INDEX idx_rule_id (rule_id),
    INDEX idx_attack_type (attack_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- IP黑白名单
CREATE TABLE IF NOT EXISTS waf_ip_list (
    id INT AUTO_INCREMENT PRIMARY KEY,
    site_id INT NOT NULL DEFAULT 0,
    ip_address VARCHAR(100) NOT NULL,
    list_type TINYINT NOT NULL,
    description VARCHAR(500),
    enabled BOOLEAN DEFAULT TRUE,
    expires_at BIGINT DEFAULT 4102415999000,
    created_at BIGINT DEFAULT 0,
    updated_at BIGINT DEFAULT 0,
    created_by VARCHAR(50),
    INDEX idx_site_type (site_id, list_type),
    INDEX idx_ip_address (ip_address),
    INDEX idx_enabled (enabled),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- CC攻击追踪器
CREATE TABLE IF NOT EXISTS waf_cc_tracker (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    site_id INT NOT NULL,
    ip VARCHAR(45) NOT NULL,
    request_count INT UNSIGNED NOT NULL DEFAULT 1,
    window_start BIGINT UNSIGNED NOT NULL,
    last_request BIGINT UNSIGNED NOT NULL,
    blocked_until BIGINT UNSIGNED DEFAULT NULL,
    UNIQUE KEY uniq_site_ip (site_id, ip, window_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 优化后的规则列表
-- 内置规则集(2026-12 优化:降低误报、收紧正则、补充盲注/XXE/JNDI/SSRF 检测)
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1001, 0, 'args', 'regex', '(?i)(union\\s+(all\\s+)?select|select\\s+[\\w\\*\\`,\\s]{1,60}\\sfrom\\s+[\\w\\`\\.\\$]{1,60}\\s+(where|limit|offset|order\\s+by|group\\s+by|having|union)|insert\\s+into|update\\s+[\\w\\`\\.\\$]{1,40}\\s+set|delete\\s+from|drop\\s+(table|database)|or\\s+[''\\d]+\\s*=\\s*[''\\d]+|sleep\\s*\\(\\s*\\d|benchmark\\s*\\(|load_file\\s*\\(|into\\s+(out|dump)file|information_schema|xp_cmdshell)', 'block', 1, 4, 1, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1002, 0, 'request_body', 'regex', '(?i)(union\\s+(all\\s+)?select|select\\s+[\\w\\*\\`,\\s]{1,60}\\sfrom\\s+[\\w\\`\\.\\$]{1,60}\\s+(where|limit|offset|order\\s+by|group\\s+by|having|union)|insert\\s+into|update\\s+[\\w\\`\\.\\$]{1,40}\\s+set|delete\\s+from|drop\\s+(table|database)|or\\s+[''\\d]+\\s*=\\s*[''\\d]+|sleep\\s*\\(\\s*\\d|benchmark\\s*\\(|load_file\\s*\\(|into\\s+(out|dump)file|information_schema|xp_cmdshell)', 'block', 1, 4, 1, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1003, 0, 'args', 'regex', '(?i)(<script[^>]*>|javascript\\s*:|on(error|load|focus|click|mouseover|animationstart|toggle)\\s*=|<svg\\b[^>]*\\bon\\w+\\s*=|<img\\b[^>]*\\bon\\w+\\s*=|<iframe|<object|<embed|<svg\\b|<math\\b|data:text/html)', 'block', 1, 4, 2, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1004, 0, 'request_body', 'regex', '(?i)(<script[^>]*>|javascript\\s*:|on(error|load|focus|click|mouseover|animationstart|toggle)\\s*=|<svg\\b[^>]*\\bon\\w+\\s*=|<img\\b[^>]*\\bon\\w+\\s*=|<iframe|<object|<embed|<svg\\b|<math\\b|data:text/html)', 'block', 1, 4, 2, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1005, 0, 'args', 'regex', '(?i)((cmd|exec|system|eval|assert|passthru|shell_exec|popen|proc_open|pcntl_exec)\\s*\\(|(\\||;|&&|`)\\s*(cat|ls|dir|whoami|id|ifconfig|ipconfig|netstat|uname|wget|curl|nc|bash|sh|cmd)\\b|/bin/(ba)?sh)', 'block', 1, 4, 5, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1006, 0, 'request_body', 'regex', '(?i)((cmd|exec|system|eval|assert|passthru|shell_exec|popen|proc_open|pcntl_exec)\\s*\\(|(\\||;|&&|`)\\s*(cat|ls|dir|whoami|id|ifconfig|ipconfig|netstat|uname|wget|curl|nc|bash|sh|cmd)\\b|/bin/(ba)?sh)', 'block', 1, 4, 5, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1007, 0, 'uri', 'regex', '(?i)(\\.\\.[/\\\\]|/etc/(passwd|shadow|hosts)|/proc/self/|/windows/win\\.ini|/web-inf/|\\.git/|\\.env\\b|php://|data://)', 'block', 1, 4, 7, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1008, 0, 'args', 'regex', '(?i)(\\.\\.[/\\\\]|/etc/(passwd|shadow|hosts)|/proc/self/|/windows/win\\.ini|/web-inf/|\\.git/|\\.env\\b|php://|data://)', 'block', 1, 4, 7, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1009, 0, 'uploaded_file_exts', 'regex', '(?i)(^|,)(php\\d*|phtml|phar|jsp|jspx|asp|aspx|ashx|asmx|cer|cdx|exe|dll|bat|cmd|com|sh|bash|pl|py|rb|jar|war|ear|pif|scr|hta|ps1|vbs)(,|$)', 'block', 1, 4, 11, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1012, 0, 'request_body', 'regex', '(?i)(username|password)', 'log', 1, 3, 10, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1017, 0, 'user_agent', 'regex', '(?i)(sqlmap|nmap|nikto|masscan|zgrab|dirbuster|gobuster|feroxbuster|wfuzz|ffuf|hydra|medusa|metasploit|xsser|arachni|acunetix|nessus|openvas|w3af|havij|nuclei|burpsuite|zaproxy|commix|whatweb|skipfish|webscarab|paros|joomscan)', 'block', 1, 3, 9, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1022, 0, 'user_agent', 'regex', '(?i)(python-requests|libwww-perl|go-http-client|okhttp|scrapy|httrack|curl/|wget/|java/)', 'log', 1, 2, 9, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1020, 0, 'args', 'regex', '(?i)(<iframe|<object|<embed|<form\\b|<base\\b|<meta\\b[^>]*http-equiv|<link\\b[^>]*\\bimport\\b|<svg\\b[^>]*\\bon\\w+|<img\\b[^>]*\\bon\\w+)', 'log', 1, 2, 2, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1021, 0, 'uri', 'regex', '(?i)(\\beval\\s*\\(|\\bassert\\s*\\(|phpinfo(\\.php|\\()|file_get_contents\\s*\\(|shell_exec\\s*\\(|curl_exec\\s*\\(|passthru\\s*\\(|proc_open\\s*\\(|popen\\s*\\()', 'block', 1, 3, 5, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1024, 0, 'args', 'regex', '(?i)(base64_decode\\s*\\(|base64_encode\\s*\\(|gzinflate\\s*\\(|str_rot13\\s*\\(|eval\\s*\\(|assert\\s*\\(|system\\s*\\(|exec\\s*\\(|shell_exec\\s*\\(|passthru\\s*\\(|popen\\s*\\(|proc_open\\s*\\(|file_get_contents\\s*\\(|phpinfo\\s*\\(|\\bwhoami\\b|\\bnet\\s+user\\b)', 'block', 1, 4, 5, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1025, 0, 'uri', 'regex', '(?i)(/etc/(passwd|shadow|hosts|issue)|/proc/self/environ|/windows/win\\.ini|/web-inf/|\\.git/config|\\.svn/entries|\\.env\\b|\\.htpasswd|\\.DS_Store|backup.*\\.(zip|tar|gz|sql)|\\.(sql|bak|swp|sav)$)', 'block', 1, 4, 7, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1026, 0, 'request_body', 'regex', '(?i)(drop\\s+table|delete\\s+from|insert\\s+into|update\\s+set)', 'block', 1, 4, 1, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1030, 0, 'args', 'regex', '(?i)(file://|ftp://|dict://|gopher://|ldap://|ldaps://|tftp://)', 'block', 1, 4, 12, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1031, 0, 'request_body', 'regex', '(?i)(file://|ftp://|dict://|gopher://|ldap://|ldaps://|tftp://)', 'block', 1, 4, 12, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1032, 0, 'request_body', 'regex', '(?i)(<!DOCTYPE[^>]*\\[|<!ENTITY\\s+\\w+|SYSTEM\\s+"file:)', 'block', 1, 3, 6, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1033, 0, 'request_headers', 'regex', '(?i)(\\$\\{\\s*(jndi|lower|upper|env|sys:|date:|ctx:|marker|main:))', 'block', 1, 4, 5, 1755420114000, 1755420114000);
INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) VALUES (1034, 0, 'args', 'regex', '(?i)(169\\.254\\.169\\.254|metadata/latest|localhost:\\d+|127\\.0\\.0\\.1:\\d+|10\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}|192\\.168\\.\\d{1,3}\\.\\d{1,3}|172\\.(1[6-9]|2\\d|3[01])\\.\\d{1,3}\\.\\d{1,3})', 'log', 1, 2, 12, 1755420114000, 1755420114000);

-- =========================
-- RBAC 权限模型（类似若依）
-- =========================

-- 角色表
CREATE TABLE IF NOT EXISTS sys_roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL,
    role_key VARCHAR(50) NOT NULL UNIQUE,
    status TINYINT DEFAULT 1 COMMENT '1=启用,0=停用',
    remark VARCHAR(255) DEFAULT NULL,
    sort INT DEFAULT 0,
    created_at BIGINT DEFAULT 0,
    updated_at BIGINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 菜单/路由/权限表（M:目录, C:菜单页面, F:接口按钮/后端权限）
CREATE TABLE IF NOT EXISTS sys_menus (
    menu_id INT AUTO_INCREMENT PRIMARY KEY,
    menu_name VARCHAR(100) NOT NULL,
    parent_id INT DEFAULT 0,
    path VARCHAR(200) DEFAULT NULL COMMENT '前端路由或后端API前缀',
    component VARCHAR(100) DEFAULT NULL COMMENT '前端组件名(如 ViewDashboard)',
    perms VARCHAR(100) DEFAULT NULL COMMENT '权限标识(如 waf:user:list)',
    menu_type ENUM('M','C','F') NOT NULL DEFAULT 'C',
    visible TINYINT DEFAULT 1,
    status TINYINT DEFAULT 1,
    icon VARCHAR(50) DEFAULT NULL,
    order_num INT DEFAULT 0,
    created_at BIGINT DEFAULT 0,
    updated_at BIGINT DEFAULT 0,
    INDEX idx_parent (parent_id),
    INDEX idx_type (menu_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户-角色 关联
CREATE TABLE IF NOT EXISTS sys_user_roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    created_at BIGINT DEFAULT 0,
    UNIQUE KEY uniq_user_role (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES waf_users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_roles(role_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色-菜单 关联
CREATE TABLE IF NOT EXISTS sys_role_menus (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role_id INT NOT NULL,
    menu_id INT NOT NULL,
    created_at BIGINT DEFAULT 0,
    UNIQUE KEY uniq_role_menu (role_id, menu_id),
    CONSTRAINT fk_role_menu_role FOREIGN KEY (role_id) REFERENCES sys_roles(role_id) ON DELETE CASCADE,
    CONSTRAINT fk_role_menu_menu FOREIGN KEY (menu_id) REFERENCES sys_menus(menu_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始数据：角色
INSERT IGNORE INTO sys_roles (role_id, role_name, role_key, status, remark, sort, created_at, updated_at) VALUES
    (1, '系统管理员', 'admin', 1, '拥有全部权限', 1, 0, 0),
    (2, '大屏查看员', 'bigscreen', 1, '仅可访问安全大屏及其所需接口', 2, 0, 0)
ON DUPLICATE KEY UPDATE role_name=VALUES(role_name);

-- 初始数据：菜单与接口权限（尽量覆盖现有前端导航与后端API）
-- 顶层目录
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (100, '仪表盘', 0, '/dashboard', 'ViewDashboard', NULL, 'C', 1, 1, 'el-icon-data-analysis', 1, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (110, '站点管理', 0, '/sites', 'ViewSites', NULL, 'C', 1, 1, 'el-icon-s-operation', 2, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (120, '规则管理', 0, '/rules', NULL, NULL, 'M', 1, 1, 'el-icon-s-check', 3, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (121, '全局规则', 120, '/rules/global', 'ViewRulesGlobal', NULL, 'C', 1, 1, NULL, 1, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (122, '站点规则', 120, '/rules/site', 'ViewRulesSite', NULL, 'C', 1, 1, NULL, 2, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (130, 'IP 访问控制', 0, '/acl', 'ViewAcl', NULL, 'C', 1, 1, 'el-icon-menu', 4, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (140, 'CC 防护', 0, '/cc', 'ViewCc', NULL, 'C', 1, 1, 'el-icon-s-flag', 5, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (150, '防护日志', 0, '/logs', 'ViewLogs', NULL, 'C', 1, 1, 'el-icon-document', 6, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (160, '用户管理', 0, '/users', 'ViewUsers', NULL, 'C', 1, 1, 'el-icon-user', 7, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (170, '个人中心', 0, '/personal', 'ViewProfile', NULL, 'C', 1, 1, NULL, 22, 0, 1757057514852);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (180, '安全大屏', 0, '/screen', 'ViewBigscreen', NULL, 'C', 1, 1, 'el-icon-monitor', 1, 0, 1757063527236);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (200, '权限管理', 0, '/rbac', NULL, NULL, 'M', 1, 1, 'el-icon-setting', 20, 0, 1757057427270);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (201, '角色管理', 200, '/system/roles', 'ViewRoles', NULL, 'C', 1, 1, NULL, 1, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (202, '菜单管理(综合)', 200, '/system/menus', 'ViewMenus', NULL, 'C', 1, 0, NULL, 2, 0, 1757057020934);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (203, '目录管理', 200, '/system/menus-catalog', 'ViewMenusCatalog', NULL, 'C', 1, 1, NULL, 3, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (204, '菜单管理', 200, '/system/menus-menu', 'ViewMenusMenu', NULL, 'C', 1, 1, NULL, 4, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (205, '接口管理', 200, '/system/menus-api', 'ViewMenusApi', NULL, 'C', 1, 1, NULL, 5, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (206, '证书管理', 0, '/certs', 'ViewCerts', NULL, 'C', 1, 1, 'el-icon-tickets', 6, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (210, '服务器监控', 0, '/monitor', 'ViewMonitor', NULL, 'C', 1, 1, 'el-icon-cpu', 21, 0, 1757057498114);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (1000, '用户接口', 0, '/api/user', NULL, 'waf:user:*', 'F', 0, 1, NULL, 0, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (1001, '规则接口', 0, '/api/rule', NULL, 'waf:rule:*', 'F', 0, 1, NULL, 0, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (1002, 'IP ACL接口', 0, '/api/acl', NULL, 'waf:acl:*', 'F', 0, 1, NULL, 0, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (1003, '站点接口', 0, '/api/waf', NULL, 'waf:site:*', 'F', 0, 1, NULL, 0, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (1004, '日志接口', 0, '/api/log', NULL, 'waf:log:*', 'F', 0, 1, NULL, 0, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (1005, 'RBAC接口', 0, '/api/rbac', NULL, 'waf:rbac:*', 'F', 0, 1, NULL, 0, 0, 0);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `menu_type`, `visible`, `status`, `icon`, `order_num`, `created_at`, `updated_at`) VALUES (1006, '监控接口', 0, '/api/monitor', NULL, 'waf:monitor:*', 'F', 0, 1, NULL, 0, 0, 0);
-- 其余接口权限（配合默认拒绝的鉴权策略，非 admin 需显式授予才能调用）
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `perms`, `menu_type`, `visible`, `status`) VALUES (1007, 'CC防护接口', 0, '/api/cc', 'waf:cc:*', 'F', 0, 1);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `perms`, `menu_type`, `visible`, `status`) VALUES (1008, '证书接口', 0, '/api/cert', 'waf:cert:*', 'F', 0, 1);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `perms`, `menu_type`, `visible`, `status`) VALUES (1009, '仪表盘接口', 0, '/api/dashboard', 'waf:dashboard:*', 'F', 0, 1);
INSERT IGNORE INTO `sys_menus` (`menu_id`, `menu_name`, `parent_id`, `path`, `perms`, `menu_type`, `visible`, `status`) VALUES (1011, 'AI研判接口', 0, '/api/ai', 'waf:ai:*', 'F', 0, 1);
-- 攻击类型管理页面
INSERT IGNORE INTO sys_menus (menu_id, menu_name, parent_id, path, component, perms, menu_type, visible, status, icon, order_num) VALUES(123, '攻击类型管理', 120, '/rules/attack-types', 'ViewAttackTypes', NULL, 'C', 1, 1, NULL, 3);
-- 攻击类型接口权限
INSERT IGNORE INTO sys_menus (menu_id, menu_name, parent_id, path, perms, menu_type, visible, status) VALUES(1010, '攻击类型接口', 0, '/api/attacktype', 'waf:attacktype:*', 'F', 0, 1);



-- 证书表
CREATE TABLE IF NOT EXISTS cert_info (
    cert_id INT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    file_size BIGINT DEFAULT 0,
    created_at BIGINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 管理员绑定全部菜单权限
INSERT INTO sys_role_menus (role_id, menu_id, created_at)
SELECT 1 AS role_id, m.menu_id, 0 FROM sys_menus m
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- 大屏查看员：仅安全大屏页面(180) + 大屏所需接口(1009 dashboard, 1010 攻击类型字典)
INSERT IGNORE INTO sys_role_menus (role_id, menu_id, created_at) VALUES (2, 180, 0);
INSERT IGNORE INTO sys_role_menus (role_id, menu_id, created_at) VALUES (2, 1009, 0);
INSERT IGNORE INTO sys_role_menus (role_id, menu_id, created_at) VALUES (2, 1010, 0);

-- 将用户 admin 绑定管理员角色（若存在）
INSERT INTO sys_user_roles (user_id, role_id, created_at)
SELECT u.user_id, 1, 0 FROM waf_users u WHERE u.username='admin'
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);
