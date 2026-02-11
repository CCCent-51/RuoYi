-- ----------------------------
-- 广告位匹配策略表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `ad_strategy_config` (
  `strategy_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '策略ID',
  `app_id` bigint(20) NOT NULL COMMENT '快应用ID',
  `config_id` bigint(20) NOT NULL COMMENT '广告顺序配置id',
  `match_condition` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '匹配条件列表(Json格式)',
  `sequence` int(11) NOT NULL COMMENT '序号,表示顺序',
  `valid` tinyint(1) DEFAULT '1' COMMENT '逻辑删除标识(1有效, null删除)',
  `create_time_unix` int(11) DEFAULT '0' COMMENT '创建时间(秒级Unix时间戳)',
  `update_time_unix` int(11) DEFAULT '0' COMMENT '更新时间(秒级Unix时间戳)',
  `create_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `update_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  PRIMARY KEY (`strategy_id`),
  UNIQUE KEY `uk_app_seq_valid` (`app_id`, `sequence`, `valid`),
  KEY `idx_config_id` (`config_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='广告位匹配策略表';
