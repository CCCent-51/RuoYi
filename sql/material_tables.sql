-- ----------------------------
-- 素材管理模块表结构设计
-- ----------------------------

-- ----------------------------
-- 1、素材池表
-- ----------------------------
drop table if exists material_pool;
create table material_pool (
  material_id       int(11)      not null auto_increment    comment '素材ID',
  title             varchar(50)    not null                   comment '素材标题',
  material_type     char(1)         not null                   comment '素材类型（0背景 1弹窗）',
  material_url      varchar(500)    not null                   comment '素材地址（图片URL）',
  file_size         bigint(20)      default 0                   comment '文件大小（字节）',
  file_ext          varchar(10)     default ''                 comment '文件扩展名',
  status            char(1)         default '0'                 comment '状态（0正常 1停用）',
  del_flag          char(1)         default '0'                 comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                  comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                  comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null                comment '备注',
  primary key (material_id),
  index idx_material_type (material_type),
  index idx_title (title),
  index idx_del_flag (del_flag)
) engine=innodb auto_increment=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci comment = '素材池表';

-- ----------------------------
-- 2、素材配置表
-- ----------------------------
drop table if exists material_config;
create table material_config (
  config_id         int(11)      not null auto_increment    comment '配置ID',
  package_type      char(1)         default '1'                  comment '包名类型（如：1:应用、9: 其他等）',
  package_name      varchar(100)    not null                   comment '所属包名',
  manufacturer      varchar(50)    default ''                  comment '厂商：1：荣耀，2：VIVO，3：华为，4：OPPO，5：小米，json格式的数组',
  channel           varchar(20)    default ''                  comment '渠道',
  status            char(1)         default '0'                 comment '状态（0正常 1停用）',
  del_flag          char(1)         default '0'                 comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                  comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                  comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null                comment '备注',
  primary key (config_id),
  index idx_package_name (package_name),
  index idx_manufacturer (manufacturer),
  index idx_del_flag (del_flag)
) engine=innodb auto_increment=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci comment = '素材配置表';

-- ----------------------------
-- 3、素材配置关联表（多对多关系）
-- ----------------------------
drop table if exists material_config_relation;
create table material_config_relation (
  relation_id       int(11)      not null auto_increment    comment '关联ID',
  config_id         int(11)      not null                   comment '配置ID',
  material_id       int(11)      not null                   comment '素材ID',
  relation_type     char(1)         not null                   comment '关联类型（0背景图片 1弹窗图片）',
  sort_order        int(4)          default 0                   comment '排序顺序',
  create_by         varchar(64)     default ''                  comment '创建者',
  create_time       datetime                                   comment '创建时间',
  primary key (relation_id),
  unique key uk_config_material_type (config_id, material_id, relation_type),
  index idx_config_id (config_id),
  index idx_material_id (material_id),
  index idx_relation_type (relation_type)
) engine=innodb auto_increment=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci comment = '素材配置关联表';

-- ----------------------------
-- 初始化测试数据（可选）
-- ----------------------------
-- 素材池示例数据
-- insert into material_pool values(1, '荣耀-参考zy1020-1', '1', '/profile/upload/material/popup/2025/01/01/xxx.jpg', 102400, 'jpg', '0', '0', 'admin', sysdate(), '', null, '弹窗图片示例1');
-- insert into material_pool values(2, '荣耀-参考zy1020-2', '1', '/profile/upload/material/popup/2025/01/01/xxx.jpg', 102400, 'jpg', '0', '0', 'admin', sysdate(), '', null, '弹窗图片示例2');
-- insert into material_pool values(3, '快手-任务', '0', '/profile/upload/material/background/2025/01/01/xxx.jpg', 204800, 'jpg', '0', '0', 'admin', sysdate(), '', null, '背景图片示例1');
-- insert into material_pool values(4, '短剧列表1', '0', '/profile/upload/material/background/2025/01/01/xxx.jpg', 204800, 'jpg', '0', '0', 'admin', sysdate(), '', null, '背景图片示例2');
-- insert into material_pool values(5, '红果短剧-我的页面', '0', '/profile/upload/material/background/2025/01/01/xxx.jpg', 204800, 'jpg', '0', '0', 'admin', sysdate(), '', null, '背景图片示例3');
--
-- 素材配置示例数据
-- insert into material_config values(1, '应用', 'com.pwkj.mcbz', '荣耀', '渠道A', '0', '0', 'admin', sysdate(), '', null, '示例配置');
--
-- 关联关系示例数据
-- insert into material_config_relation values(1, 1, 3, '0', 1, 'admin', sysdate()); -- 背景图片1
-- insert into material_config_relation values(2, 1, 4, '0', 2, 'admin', sysdate()); -- 背景图片2
-- insert into material_config_relation values(3, 1, 5, '0', 3, 'admin', sysdate()); -- 背景图片3
-- insert into material_config_relation values(4, 1, 1, '1', 1, 'admin', sysdate()); -- 弹窗图片1
-- insert into material_config_relation values(5, 1, 2, '1', 2, 'admin', sysdate()); -- 弹窗图片2

