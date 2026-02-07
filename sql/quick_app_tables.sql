-- ----------------------------
-- 快应用管理 - 应用列表表
-- ----------------------------

drop table if exists sys_quick_app;
create table sys_quick_app
(
  app_id             bigint(20)   not null auto_increment comment '应用id',
  app_name           varchar(30)  not null                comment '应用名称',
  app_bundle         varchar(50)  not null                comment '应用包名',
  app_bundle_short   varchar(15)  not null                comment '包名缩写',
  create_time_unix   int(11)      not null default 0      comment '创建时间(秒级时间戳)',
  update_time_unix   int(11)      not null default 0      comment '更新时间(秒级时间戳)',
  valid              tinyint(1)            default 1      comment '删除标志（1有效 null删除）',
  PRIMARY KEY (app_id),
  UNIQUE KEY uk_app_bundle_valid (app_bundle, valid),
  UNIQUE KEY uk_app_bundle_short_valid (app_bundle_short, valid)
) ENGINE=innodb AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT = '快应用列表表';

-- ----------------------------
-- 初始化数据（如无需要可删除）
-- ----------------------------
-- insert into sys_quick_app(app_name, app_bundle, app_bundle_short, create_time_unix, update_time_unix, valid)
-- values ('向阳天气', 'com.bzsc.boudle.back', 'bzscback', unix_timestamp(), unix_timestamp(), 1);

