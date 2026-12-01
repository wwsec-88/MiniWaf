# -*- coding: utf-8 -*-
"""生成优化后的 WAF 内置规则集:
1) 重写 src/miniwaf.sql 规则块  2) 同步 docker/sql/miniwaf.sql  3) 生成线上更新脚本
"""
import io

TS = 1755420114000
BACKSLASH = chr(92)


def esc(pat):
    return pat.replace(BACKSLASH, BACKSLASH * 2).replace("'", "''")


# (id, field_type, pattern, action, danger, attack_type)
SQLI = (r"(?i)(union\s+(all\s+)?select|select\s+[\w\*\`,\s]{1,60}\sfrom\s+[\w\`\.\$]{1,60}\s+"
        r"(where|limit|offset|order\s+by|group\s+by|having|union)|insert\s+into|update\s+[\w\`\.\$]{1,40}\s+set|"
        r"delete\s+from|drop\s+(table|database)|or\s+['\d]+\s*=\s*['\d]+|sleep\s*\(\s*\d|benchmark\s*\(|"
        r"load_file\s*\(|into\s+(out|dump)file|information_schema|xp_cmdshell)")
XSS = (r"(?i)(<script[^>]*>|javascript\s*:|on(error|load|focus|click|mouseover|animationstart|toggle)\s*=|"
       r"<svg\b[^>]*\bon\w+\s*=|<img\b[^>]*\bon\w+\s*=|<iframe|<object|<embed|<svg\b|<math\b|data:text/html)")
CMDI = (r"(?i)((cmd|exec|system|eval|assert|passthru|shell_exec|popen|proc_open|pcntl_exec)\s*\(|"
        r"(\||;|&&|`)\s*(cat|ls|dir|whoami|id|ifconfig|ipconfig|netstat|uname|wget|curl|nc|bash|sh|cmd)\b|"
        r"/bin/(ba)?sh)")
TRAVERSAL = r"(?i)(\.\.[/\\]|/etc/(passwd|shadow|hosts)|/proc/self/|/windows/win\.ini|/web-inf/|\.git/|\.env\b|php://|data://)"
SSRF_PROTO = r"(?i)(file://|ftp://|dict://|gopher://|ldap://|ldaps://|tftp://)"

RULES = [
    (1001, 'args', SQLI, 'block', 4, 1),
    (1002, 'request_body', SQLI, 'block', 4, 1),
    (1003, 'args', XSS, 'block', 4, 2),
    (1004, 'request_body', XSS, 'block', 4, 2),
    (1005, 'args', CMDI, 'block', 4, 5),
    (1006, 'request_body', CMDI, 'block', 4, 5),
    (1007, 'uri', TRAVERSAL, 'block', 4, 7),
    (1008, 'args', TRAVERSAL, 'block', 4, 7),
    (1009, 'uploaded_file_exts',
     r"(?i)(^|,)(php\d*|phtml|phar|jsp|jspx|asp|aspx|ashx|asmx|cer|cdx|exe|dll|bat|cmd|com|sh|bash|pl|py|rb|jar|war|ear|pif|scr|hta|ps1|vbs)(,|$)",
     'block', 4, 11),
    (1012, 'request_body', r"(?i)(username|password)", 'log', 3, 10),
    (1017, 'user_agent',
     r"(?i)(sqlmap|nmap|nikto|masscan|zgrab|dirbuster|gobuster|feroxbuster|wfuzz|ffuf|hydra|medusa|metasploit|"
     r"xsser|arachni|acunetix|nessus|openvas|w3af|havij|nuclei|burpsuite|zaproxy|commix|whatweb|skipfish|webscarab|paros|joomscan)",
     'block', 3, 9),
    (1022, 'user_agent', r"(?i)(python-requests|libwww-perl|go-http-client|okhttp|scrapy|httrack|curl/|wget/|java/)",
     'log', 2, 9),
    (1020, 'args',
     r"(?i)(<iframe|<object|<embed|<form\b|<base\b|<meta\b[^>]*http-equiv|<link\b[^>]*\bimport\b|<svg\b[^>]*\bon\w+|<img\b[^>]*\bon\w+)",
     'log', 2, 2),
    (1021, 'uri',
     r"(?i)(\beval\s*\(|\bassert\s*\(|phpinfo(\.php|\()|file_get_contents\s*\(|shell_exec\s*\(|curl_exec\s*\(|passthru\s*\(|proc_open\s*\(|popen\s*\()",
     'block', 3, 5),
    (1024, 'args',
     r"(?i)(base64_decode\s*\(|base64_encode\s*\(|gzinflate\s*\(|str_rot13\s*\(|eval\s*\(|assert\s*\(|system\s*\(|"
     r"exec\s*\(|shell_exec\s*\(|passthru\s*\(|popen\s*\(|proc_open\s*\(|file_get_contents\s*\(|phpinfo\s*\(|\bwhoami\b|\bnet\s+user\b)",
     'block', 4, 5),
    (1025, 'uri',
     r"(?i)(/etc/(passwd|shadow|hosts|issue)|/proc/self/environ|/windows/win\.ini|/web-inf/|\.git/config|\.svn/entries|"
     r"\.env\b|\.htpasswd|\.DS_Store|backup.*\.(zip|tar|gz|sql)|\.(sql|bak|swp|sav)$)",
     'block', 4, 7),
    (1026, 'request_body', r"(?i)(drop\s+table|delete\s+from|insert\s+into|update\s+set)", 'block', 4, 1),
    (1030, 'args', SSRF_PROTO, 'block', 4, 12),
    (1031, 'request_body', SSRF_PROTO, 'block', 4, 12),
    (1032, 'request_body', '(?i)(<!DOCTYPE[^>]*\\[|<!ENTITY\\s+\\w+|SYSTEM\\s+"file:)', 'block', 3, 6),
    (1033, 'request_headers', r"(?i)(\$\{\s*(jndi|lower|upper|env|sys:|date:|ctx:|marker|main:))", 'block', 4, 5),
    (1034, 'args',
     r"(?i)(169\.254\.169\.254|metadata/latest|localhost:\d+|127\.0\.0\.1:\d+|10\.\d{1,3}\.\d{1,3}\.\d{1,3}|"
     r"192\.168\.\d{1,3}\.\d{1,3}|172\.(1[6-9]|2\d|3[01])\.\d{1,3}\.\d{1,3})",
     'log', 2, 12),
]


def insert_line(rid, field, pat, action, danger, atype):
    return ("INSERT IGNORE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) "
            f"VALUES ({rid}, 0, '{field}', 'regex', '{esc(pat)}', '{action}', 1, {danger}, {atype}, {TS}, {TS});\n")


def replace_line(rid, field, pat, action, danger, atype):
    return ("REPLACE INTO `waf_global_rules` (`rule_id`, `site_id`, `field_type`, `match_type`, `pattern`, `action`, `enabled`, `danger_level`, `attack_type`, `created_at`, `updated_at`) "
            f"VALUES ({rid}, 0, '{field}', 'regex', '{esc(pat)}', '{action}', 1, {danger}, {atype}, {TS}, {TS});\n")


if __name__ == '__main__':
    # 1) 重写 src/miniwaf.sql 规则块
    p = 'src/miniwaf.sql'
    s = io.open(p, encoding='utf-8').read()
    i1 = s.find('INSERT IGNORE INTO `waf_global_rules`')
    i2 = s.find('-- =========================', i1)
    assert i1 > 0 and i2 > i1, (i1, i2)
    block = '-- 内置规则集(2026-12 优化:降低误报、收紧正则、补充盲注/XXE/JNDI/SSRF 检测)\n'
    for r in RULES:
        block += insert_line(*r)
    block += '\n'
    s = s[:i1] + block + s[i2:]
    io.open(p, 'w', encoding='utf-8').write(s)
    print('src/miniwaf.sql rules rewritten:', len(RULES))

    # 2) 同步 docker/sql
    io.open('docker/sql/miniwaf.sql', 'w', encoding='utf-8').write(s)
    print('docker/sql/miniwaf.sql synced')

    # 3) 线上更新脚本
    upd = 'SET NAMES utf8mb4;\n'
    for r in RULES:
        upd += replace_line(*r)
    upd += 'DELETE FROM waf_global_rules WHERE rule_id = 1023;\n'
    io.open('docker/rules-update.sql', 'w', encoding='utf-8').write(upd)
    print('docker/rules-update.sql generated')
