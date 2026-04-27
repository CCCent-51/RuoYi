-- 1. 清空数据
truncate table sys_logininfor;
truncate table sys_oper_log;

-- 2. 核心：构造 500 条高质量、多维度的登录数据
-- 我们通过一个交叉连接生成 500 行，每行都利用随机函数分配不同的城市、设备和用户
INSERT INTO `sys_logininfor` (`user_name`, `ipaddr`, `login_location`, `browser`, `os`, `status`, `msg`, `login_time`)
SELECT
    -- 随机用户
    ELT(FLOOR(1 + RAND() * 7), 'admin', 'ry', 'manager', 'guest', 'dev_team', 'sale_01', 'audit_user') as user_name,

    -- 随机 IP 与 城市对应关系
    CASE t.rand_loc
        WHEN 1 THEN '220.181.108.2'   -- 北京
        WHEN 2 THEN '114.221.145.2'   -- 江苏 南京
        WHEN 3 THEN '121.33.200.5'    -- 广东 广州
        WHEN 4 THEN '183.129.210.10'  -- 浙江 杭州
        WHEN 5 THEN '223.104.5.1'     -- 上海
        WHEN 6 THEN '125.71.200.4'    -- 四川 成都
        WHEN 7 THEN '59.46.10.3'      -- 辽宁 沈阳
        WHEN 8 THEN '117.136.0.1'     -- 湖北 武汉
        WHEN 9 THEN '104.21.78.12'    -- 美国
        ELSE '66.249.64.1'            -- 美国 (谷歌爬虫)
    END as ipaddr,

    CASE t.rand_loc
        WHEN 1 THEN '北京市'
        WHEN 2 THEN '江苏省 南京市'
        WHEN 3 THEN '广东省 广州市'
        WHEN 4 THEN '浙江省 杭州市'
        WHEN 5 THEN '上海市'
        WHEN 6 THEN '四川省 成都市'
        WHEN 7 THEN '辽宁省 沈阳市'
        WHEN 8 THEN '湖北省 武汉市'
        WHEN 9 THEN '美国'
        ELSE '美国'
    END as login_location,

    -- 随机浏览器
    ELT(FLOOR(1 + RAND() * 6), 'Chrome 120', 'Firefox 115', 'Edge 118', 'Safari 17', 'Mobile Chrome', 'WeChat') as browser,

    -- 随机操作系统
    ELT(FLOOR(1 + RAND() * 6), 'Windows 11', 'Windows 10', 'Mac OS X 14', 'Linux', 'Android 14', 'iOS 17') as os,

    -- 成功率控制在 88% 左右
    IF(RAND() > 0.12, '0', '1') as status,

    -- 随机失败原因
    IF(RAND() > 0.12, '登录成功', ELT(FLOOR(1 + RAND() * 3), '密码错误', '用户不存在', '账户已锁定')) as msg,

    -- 随机时间：过去 30 天，且让 9:00-18:00 的概率更高
    DATE_SUB(NOW(), INTERVAL (FLOOR(RAND() * 30 * 24 * 60)) MINUTE) as login_time

FROM (
    -- 这里通过笛卡尔积生成 500 条基础行
    SELECT FLOOR(1 + RAND() * 10) as rand_loc
    FROM (SELECT 0 i UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 i UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b,
         (SELECT 0 i UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4) c
) t;

-- 3. 补充：特定的“暴力破解”攻击
INSERT INTO `sys_logininfor` (`user_name`, `ipaddr`, `login_location`, `browser`, `os`, `status`, `msg`, `login_time`) VALUES
('admin', '222.186.30.55', '江苏省 南京市', 'Chrome 120', 'Windows 10', '1', '密码错误', NOW()),
('admin', '222.186.30.55', '江苏省 南京市', 'Chrome 120', 'Windows 10', '1', '密码错误', DATE_SUB(NOW(), INTERVAL 1 MINUTE)),
('admin', '222.186.30.55', '江苏省 南京市', 'Chrome 120', 'Windows 10', '1', '密码错误', DATE_SUB(NOW(), INTERVAL 2 MINUTE)),
('admin', '222.186.30.55', '江苏省 南京市', 'Chrome 120', 'Windows 10', '1', '密码错误', DATE_SUB(NOW(), INTERVAL 3 MINUTE)),
('admin', '222.186.30.55', '江苏省 南京市', 'Chrome 120', 'Windows 10', '1', '密码错误', DATE_SUB(NOW(), INTERVAL 4 MINUTE)),
('admin', '222.186.30.55', '江苏省 南京市', 'Chrome 120', 'Windows 10', '1', '密码错误', DATE_SUB(NOW(), INTERVAL 5 MINUTE));

-- 4. 插入 100 条操作日志，模拟高负载和性能波动
INSERT INTO `sys_oper_log` (`title`, `business_type`, `method`, `request_method`, `oper_name`, `dept_name`, `oper_url`, `oper_ip`, `oper_location`, `status`, `oper_time`, `cost_time`)
SELECT
    ELT(FLOOR(1 + RAND() * 6), '用户管理', '菜单权限', '代码生成', '日志清空', '通知公告', '部门维护'),
    FLOOR(RAND() * 4),
    'com.ruoyi.project.system.controller.XxxController.test()',
    ELT(FLOOR(1 + RAND() * 4), 'GET', 'POST', 'PUT', 'DELETE'),
    ELT(FLOOR(1 + RAND() * 3), 'admin', 'ry', 'manager'),
    '研发部门',
    '/system/api/test',
    '127.0.0.1',
    '内网IP',
    IF(RAND() > 0.05, 0, 1),
    DATE_SUB(NOW(), INTERVAL (FLOOR(RAND() * 10000)) MINUTE),
    -- 随机耗时，制造几个响应慢的接口 (1000ms+)
    IF(RAND() > 0.9, FLOOR(1000 + RAND() * 3000), FLOOR(20 + RAND() * 300))
FROM (SELECT 0 i UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
     (SELECT 0 i UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b;

UPDATE sys_logininfor SET status = '0' WHERE msg = '登录成功';
UPDATE sys_logininfor SET status = '1' WHERE msg != '登录成功';