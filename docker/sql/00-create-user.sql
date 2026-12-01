-- miniWAF 应用专用账号(最小权限,不用 root 远程连接)
CREATE USER IF NOT EXISTS 'miniwaf'@'%' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON miniwaf.* TO 'miniwaf'@'%';
FLUSH PRIVILEGES;
