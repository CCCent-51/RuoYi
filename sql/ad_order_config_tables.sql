-- ----------------------------
-- 广告顺序配置模块表结构设计
-- ----------------------------

-- ----------------------------
-- 广告顺序配置表
-- ----------------------------
drop table if exists ad_order_config;
create table ad_order_config (
  id                bigint(20) not null auto_increment    comment '主键ID（自增）',
  app_id            bigint(20) not null                   comment '所属快应用id（sys_quick_app.app_id）',
  config_name       varchar(100) collate utf8mb4_unicode_ci not null                   comment '配置名称',
  valid             tinyint(1) default 1                                 comment '是否有效（1有效 null删除）',
  create_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '创建者',
  create_time       datetime default null                                   comment '创建时间',
  update_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '更新者',
  update_time       datetime default null                                   comment '更新时间',
  remark            varchar(500) collate utf8mb4_unicode_ci default null                comment '备注',
  primary key (id),

  unique key uk_app_config_name_valid (app_id, config_name, valid)
) engine=innodb auto_increment=1 default charset=utf8mb4 collate=utf8mb4_unicode_ci comment = '广告顺序配置表';

-- ----------------------------
-- 广告层级表
-- ----------------------------
drop table if exists ad_level;
create table ad_level (
  id                bigint(20) not null auto_increment    comment '主键ID（自增）',
  app_id            bigint(20) not null                   comment '所属快应用id（冗余字段，便于查询与校验）',
  config_id         bigint(20) not null                   comment '配置ID（关联ad_order_config.id）',
  manufacturer      char(1) collate utf8mb4_unicode_ci not null                   comment '厂商（1:荣耀，2:VIVO，3:华为，4:OPPO，5:小米）',
  slot_type         char(1) collate utf8mb4_unicode_ci not null                   comment '代码位类型（N:原生，后续可扩展）',
  slot_price        decimal(10,2) default 0.00            comment '代码位价格（保留两位小数）',
  level_order       int(4) not null                        comment '代码位层级（同一配置下不能重复）',
  ad_slot_ids       varchar(500) collate utf8mb4_unicode_ci not null                   comment '广告位ID列表（英文逗号分隔，绑定ad_slot表的ad_slot_id）',
  valid             tinyint(1) default 1                                 comment '是否有效（1有效 null删除）',
  create_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '创建者',
  create_time       datetime default null                                   comment '创建时间',
  update_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '更新者',
  update_time       datetime default null                                   comment '更新时间',
  primary key (id),
  key idx_app_id (app_id),
  key idx_config_id (config_id),
  key idx_level_order (level_order),
  key idx_valid (valid),
  unique key uk_config_level (config_id, level_order, valid)
) engine=innodb auto_increment=1 default charset=utf8mb4 collate=utf8mb4_unicode_ci comment = '广告层级表';

-- ----------------------------
-- 初始化测试数据（可选）
-- ----------------------------
-- insert into ad_order_config values(1, '测试配置', '0', 'admin', sysdate(), '', null, '测试配置备注');
-- insert into ad_level values(1, 1, '1', 'N', 30.00, 1, '1001,1002,1003', '0', 'admin', sysdate(), '', null);

