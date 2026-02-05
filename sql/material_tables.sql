-- ----------------------------
-- 素材管理模块表结构设计
-- ----------------------------

-- ----------------------------
-- 1、素材池表
-- ----------------------------
drop table if exists material_pool;
create table material_pool (
  material_id       int not null auto_increment    comment '素材ID',
  title             varchar(50) collate utf8mb4_unicode_ci not null                   comment '素材标题',
  material_type     char(1) collate utf8mb4_unicode_ci not null                   comment '素材类型（0背景 1弹窗）',
  material_url      varchar(500) collate utf8mb4_unicode_ci not null                   comment '素材访问URL（OSS公开地址）',
  oss_bucket        varchar(100) collate utf8mb4_unicode_ci not null default ''       comment 'OSS桶名',
  oss_object        varchar(500) collate utf8mb4_unicode_ci not null default ''       comment 'OSS对象Key',
  file_size         int not null default 0                                            comment '文件大小(Byte)',
  valid             tinyint(1) default 1                                 comment '是否有效（1有效 null删除）',
  create_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '创建者',
  create_time       datetime default null                                   comment '创建时间',
  update_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '更新者',
  update_time       datetime default null                                   comment '更新时间',
  remark            varchar(500) collate utf8mb4_unicode_ci default null                comment '备注',
  primary key (material_id),
  key idx_material_type (material_type),
  key idx_title (title),
  key idx_valid (valid)
) engine=innodb auto_increment=1 default charset=utf8mb4 collate=utf8mb4_unicode_ci comment = '素材池表';

-- ----------------------------
-- 2、素材配置表
-- ----------------------------
drop table if exists material_config;
create table material_config (
  config_id         int not null auto_increment    comment '配置ID',
  package_type      char(1) collate utf8mb4_unicode_ci default '1'                  comment '包名类型（如：1:应用、9: 其他等）',
  package_name      varchar(100) collate utf8mb4_unicode_ci not null                   comment '所属包名',
  manufacturer      int default null                  comment '厂商：1：荣耀，2：VIVO，3：华为，4：OPPO，5：小米',
  channel           varchar(20) collate utf8mb4_unicode_ci default ''                  comment '渠道',
  status            char(1) collate utf8mb4_unicode_ci default '0'                 comment '状态（0正常 1停用）',
  valid             tinyint(1) default 1                                 comment '是否有效（1有效 null删除）',
  create_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '创建者',
  create_time       datetime default null                                   comment '创建时间',
  update_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '更新者',
  update_time       datetime default null                                   comment '更新时间',
  remark            varchar(500) collate utf8mb4_unicode_ci default null                comment '备注',
  primary key (config_id),
  key idx_package_name (package_name),
  key idx_manufacturer (manufacturer),
  key idx_valid (valid)
) engine=innodb auto_increment=1 default charset=utf8mb4 collate=utf8mb4_unicode_ci comment = '素材配置表';

-- ----------------------------
-- 3、素材配置关联表（多对多关系）
-- ----------------------------
drop table if exists material_config_relation;
create table material_config_relation (
  relation_id       int not null auto_increment    comment '关联ID',
  config_id         int not null                   comment '配置ID',
  material_id       int not null                   comment '素材ID',
  relation_type     char(1) collate utf8mb4_unicode_ci not null                   comment '关联类型（0背景图片 1弹窗图片）',
  sort_order        int default 0                   comment '排序顺序',
  create_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '创建者',
  create_time       datetime default null                                   comment '创建时间',
  primary key (relation_id),
  unique key uk_config_material_type (config_id, material_id, relation_type),
  key idx_config_id (config_id),
  key idx_material_id (material_id),
  key idx_relation_type (relation_type)
) engine=innodb auto_increment=1 default charset=utf8mb4 collate=utf8mb4_unicode_ci comment = '素材配置关联表';
