-- ----------------------------
-- 广告位管理模块表结构设计
-- ----------------------------

-- ----------------------------
-- 广告位表
-- ----------------------------
drop table if exists ad_slot;
create table ad_slot (
  id                bigint(20) not null auto_increment    comment '主键ID（自增）',
  slot_id           bigint(20) not null                   comment '广告位ID（唯一键，业务标识）',
  slot_name         varchar(100) collate utf8mb4_unicode_ci not null                   comment '广告位名称',
  ad_type           char(1) collate utf8mb4_unicode_ci not null                   comment '广告类型（B:Banner，N:信息流广告，S:开屏广告，R:激励视频广告，I:插屏广告，M:互推盒子广告）',
  price_mode        char(1) collate utf8mb4_unicode_ci default 'B'                 comment '价格模式（M=托管(底价), B=bidding）',
  floor_price       decimal(10,2) default 0.00                                 comment '广告位底价（元，保留2位小数）',
  status            char(1) collate utf8mb4_unicode_ci default '0'                 comment '状态（0启用 1未启用）',
  del_flag          char(1) collate utf8mb4_unicode_ci default '0'                 comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '创建者',
  create_time       datetime default null                                   comment '创建时间',
  update_by         varchar(64) collate utf8mb4_unicode_ci default ''                  comment '更新者',
  update_time       datetime default null                                   comment '更新时间',
  remark            varchar(500) collate utf8mb4_unicode_ci default null                comment '备注',
  primary key (id),
  unique key uk_slot_id (slot_id),
  key idx_slot_name (slot_name),
  key idx_ad_type (ad_type),
  key idx_price_mode (price_mode),
  key idx_status (status),
  key idx_del_flag (del_flag)
) engine=innodb auto_increment=1 default charset=utf8mb4 collate=utf8mb4_unicode_ci comment = '广告位表';

-- ----------------------------
-- 初始化测试数据（可选）
-- ----------------------------
-- insert into ad_slot values(1987172081063428096, '谷晶测试', 'N', '0', '0', 'admin', sysdate(), '', null, '测试广告位');
-- insert into ad_slot values(1986443086173175808, '测试广告位', 'N', '0', '0', 'admin', sysdate(), '', null, '测试广告位');
-- insert into ad_slot values(1985590162040684544, '测试', 'N', '0', '0', 'admin', sysdate(), '', null, '测试广告位');
