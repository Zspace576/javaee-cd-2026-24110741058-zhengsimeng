-- ============================================================
-- 旧库密码哈希迁移：无盐 MD5 -> PBKDF2-SHA256 加盐哈希
-- 适用演示账号（密码均为 123456）：
--   admin / 13800138000 / 13900139000 / 18198795699
-- 其他账号不需要手工处理：登录时服务端识别 32 位 MD5，验证通过后自动升级
--
-- 执行前务必备份：
--   mysqldump -uroot -p milktea > milktea_backup.sql
-- 执行：
--   mysql -uroot -p < sql/migrate_password_pbkdf2.sql
-- ============================================================
USE milktea;

-- 列长度从 32 扩到 255，容纳新格式
ALTER TABLE t_member
    MODIFY password VARCHAR(255) NOT NULL COMMENT '密码（PBKDF2-SHA256 加盐哈希）';

-- 仅当密码仍是 123456 的 MD5 时才更新，可重复执行且不会覆盖已改过的密码
UPDATE t_member
   SET password = 'pbkdf2_sha256$120000$NIwQzJ3ZlXWnYZgVP38PUQ==$RSh7q/OJjHUpDLyHFwZ6XHpt1PrP7FqVFWXq28ji480='
 WHERE phone = 'admin' AND password = MD5('123456');

UPDATE t_member
   SET password = 'pbkdf2_sha256$120000$eH4hj07LWxThpCY0Lgjq6A==$x2zePHCxIx/R37MirzpAOTzgPguGxCKZFj5cQnehlaM='
 WHERE phone = '13800138000' AND password = MD5('123456');

UPDATE t_member
   SET password = 'pbkdf2_sha256$120000$zUcTfjnRj428VGbnKYErdg==$OpaFdO0bKgr7ZCjIawc8pD3e4S328bfua6H0yPEt0LA='
 WHERE phone = '13900139000' AND password = MD5('123456');

UPDATE t_member
   SET password = 'pbkdf2_sha256$120000$wW3Cq8sbT2kyxOTIw/U6eA==$PfsiIYgcq9fvgSvc13F2cnbjw49N0Lb07QlOys7R35k='
 WHERE phone = '18198795699' AND password = MD5('123456');

-- 核对结果：密码列应以 pbkdf2_sha256$ 开头
SELECT id, phone, LEFT(password, 14) AS hash_prefix, role, status FROM t_member ORDER BY id;
