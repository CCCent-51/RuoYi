-- 新增：链接配置表与投放链接表
-- 用途：满足 doc/投放-回传/需求描述.md 中的页面功能要求
-- 创建时间：2026-01-17

drop table if exists link_config;
create table link_config (
  link_config_id      bigint(20)    not null auto_increment    comment '链接配置ID（自增主键）',
  title               varchar(200)  default ''                 comment '配置标题',
  ratio               int(11)       default 0                  comment '比例（整数）',
  package_filter      varchar(2000) default ''                 comment '屏蔽包名，逗号分隔',
  condition_content   varchar(1000) default ''                 comment '配置条件内容，保存为 JSON 字符串，长度不超过1000',
  remark              varchar(2000) default null               comment '备注',
  create_by           varchar(64)   default ''                 comment '创建者',
  create_time_unix    int(11)       default 0                  comment '创建时间（秒级时间戳）',
  update_by           varchar(64)   default ''                 comment '更新者',
  update_time_unix    int(11)       default 0                  comment '更新时间（秒级时间戳）',
  valid               tinyint(1)    default 1                   comment '是否有效（1有效 null删除）',
  primary key (link_config_id)
) engine=innodb comment = '链接配置表';


drop table if exists launch_link;
create table launch_link (
  id                  bigint(20)    not null auto_increment    comment '主键id',
  link_id             varchar(100)  not null                   comment '链接ID，人工输入，唯一',
  detection_url       varchar(4096) default ''                 comment '检测链接（检测用）',
  hap_url             varchar(4096) default ''                 comment 'hap链接（可选）',
  link_config_id      bigint(20)    default null               comment '关联的链接配置ID（引用 link_config.link_config_id）',
  remark              varchar(2000) default null               comment '备注',
  create_by           varchar(64)   default ''                 comment '创建者',
  create_time_unix    int(11)       default 0                  comment '创建时间（秒级时间戳）',
  update_by           varchar(64)   default ''                 comment '更新者',
  update_time_unix    int(11)       default 0                  comment '更新时间（秒级时间戳）',
  valid               tinyint(1)    default 1                   comment '是否有效（1有效 null删除）',
  primary key (id),
  unique key uk_launch_link_linkid (link_id, valid),
  key idx_launch_link_config (link_config_id)
) engine=innodb comment = '投放链接表';



