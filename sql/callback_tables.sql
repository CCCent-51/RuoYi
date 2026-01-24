-- 投放-回传相关表结构
-- 创建时间: 2025-01-18
-- 遵循开发要求：时间戳使用int(11)，软删除使用valid字段，字符串默认null
-- 数据库字段使用下划线命名格式，业务代码使用驼峰命名

-- 埋点表
DROP TABLE IF EXISTS `event_tracking`;
CREATE TABLE `event_tracking` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `app_id` int(11) DEFAULT NULL COMMENT '快应用ID：后台的快应用ID，数字类型',
  `app_bundle` varchar(255) DEFAULT NULL COMMENT '快应用包名：快应用的包名，字符串类型，只允许出现字母、数字、点。如：com.tm.account',
  `app_version` varchar(50) DEFAULT NULL COMMENT '快应用包的版本：快应用的版本号，字符串类型，如：1.0.0',
  `qa_platform_version` int(11) DEFAULT NULL COMMENT '快应用联盟平台版本号：快应用联盟平台版本号，数字类型，如：1123',
  `engine_version` varchar(100) DEFAULT NULL COMMENT '厂商引擎版本号：厂商引擎版本号，字符串，格式：上架厂商_厂商引擎版本号，如：honor_6102',
  `engine_sub_version` varchar(100) DEFAULT NULL COMMENT '对应厂商快应用引擎版本号：对应厂商快应用引擎版本号，字符串，格式：上架厂商_对应厂商快应用引擎版本号',
  `device_id` varchar(255) DEFAULT NULL COMMENT '设备ID：设备ID，用来标识唯一用户，字符串类型，取值逻辑：优先用oaid，没有则使用uuid',
  `oaid` varchar(255) DEFAULT NULL COMMENT 'oaid：oaid，字符串类型',
  `uuid` varchar(255) DEFAULT NULL COMMENT 'uuid：uuid，字符串类型',
  `device_brand` varchar(100) DEFAULT NULL COMMENT '设备品牌：设备品牌，字符串类型，如：honor',
  `device_model` varchar(100) DEFAULT NULL COMMENT '设备型号：设备型号，字符串类型，如：ALI-AN00',
  `os_type` varchar(20) DEFAULT NULL COMMENT '操作系统：操作系统，字符串类型，枚举：Android, iOS, Harmony, unknown',
  `os_version` varchar(50) DEFAULT NULL COMMENT '系统版本：系统版本，字符串类型，当前快应用只涉及安卓端，因此直接记录安卓系统版本，如安卓10则直接记录10',
  `network` int(11) DEFAULT NULL COMMENT '网络状态：网络状态，数字类型，0-未知，1-wifi，2-2G，3-3G，4-4G，5-5G',
  `user_ip` varchar(50) DEFAULT NULL COMMENT '用户原始IP：即IP地址，字符串类型，ipv4格式：114.114.114.114，ipv6格式：2001:da8:202:10::36',
  `city_id` int(11) DEFAULT NULL COMMENT '城市ID：通过userIp解析出来的城市ID，数字类型，只解析一级城市',
  `country_id` int(11) DEFAULT NULL COMMENT '国家：根据userIp解析出来的国家，数字类型',
  `user_type` int(11) DEFAULT NULL COMMENT '是否满足推广人群：是否推广用户，数字类型，1：推广，0：非推广',
  `request_id` varchar(255) DEFAULT NULL COMMENT '请求ID：请求ID，字符串类型，注意"启动快应用"、"进入变现页"等应用层行为埋点的请求ID与"广告请求"、"广告填充"等广告行为埋点分别生成各自的请求ID，应用层行为埋点的请求ID应该贯穿用户本次使用周期，即用户没有杀死进程的话，所有应用层行为埋点的请求ID应保持一致',
  `event_type` int(11) DEFAULT NULL COMMENT '事件类型：事件类型，数字类型：1000-开始启动，1010-启动成功，1020-广告请求，1030-广告填充成功，1040-广告展示，1050-广告点击，1060-广告填充失败，1070-变现页弹窗页面曝光，1080-变现页弹窗页面点击',
  `event_time` bigint(20) DEFAULT NULL COMMENT '事件时间戳：事件对应的时间戳，数字类型，毫秒为单位的时间戳',
  `ad_config_id` int(11) DEFAULT NULL COMMENT '广告位顺序配置ID：快应用请求的后台的广告位顺序配置ID，数字类型',
  `ad_type` varchar(10) DEFAULT NULL COMMENT '广告类型：快应用请求的广告类型，字符串类型，一个字母表示：B-Banner, N-信息流广告, S-开屏广告, R-激励视频广告, I-插屏广告, M-互推盒子广告',
  `adn_id` varchar(255) DEFAULT NULL COMMENT '联盟ID：聚合SDK返回的广告所属的联盟ID，字符串类型',
  `adn_app_id` varchar(255) DEFAULT NULL COMMENT '联盟应用ID：聚合SDK返回的广告所属的联盟应用ID，字符串类型',
  `adn_ad_slot_id` varchar(255) DEFAULT NULL COMMENT '联盟广告位ID：聚合SDK返回的广告所属的联盟代码位ID，字符串类型',
  `error_code` varchar(255) DEFAULT NULL COMMENT '错误码：聚合SDK返回的流量填充失败的错误码，注意是聚合层级返回的错误码，不是每一层瀑布流的错误码，字符串类型',
  `msg` varchar(1000) DEFAULT NULL COMMENT '详细信息：聚合SDK返回的流量填充失败的错误码对应的详细信息，字符串类型',
  `ecpm_fen` int(11) DEFAULT NULL COMMENT '以"分"为单位的ecpm，整数类型，bidding：取广告联盟返回的广告的mediaBid字段值，公式=mediaBid；非bidding：取云控下发的广告位ID的底价；以上单位均为 分/cpm',
  `convert_type` int(11) DEFAULT NULL COMMENT '广告转化类型：广告的转化类型，数字类型，枚举值自己定义，即：1-下载类，2-打开类，3-快应用类，9-其他',
  `ad_button` int(11) DEFAULT NULL COMMENT '是否通过按钮点击：聚合SDK回调的用户发生的点击事件是否发生在下载按钮上，数字类型：0-点击发生在非下载按钮区域，1-点击发生在下载按钮区域',
  `ad_brand` varchar(255) DEFAULT NULL COMMENT '广告主名称：荣耀联盟直接使用联盟返回的 brand 值，字符串类型，如抖音',
  `ua_track_id` varchar(4096) DEFAULT NULL COMMENT '投放侧traceId：三方监测接口里的__TRACK_ID__值，字符串类型，最大长度4096字节',
  `ua_advertiser_id` varchar(255) DEFAULT NULL COMMENT '广告主id：三方监测接口里的__ADVERTISER_ID__值，字符串类型，最大长度255个字符',
  `source_bundle` varchar(255) DEFAULT NULL COMMENT '来源宿主包名：打开当前快应用的来源宿主App包名，如用户通过元道相机上的广告跳转打开了当前快应用，则来源宿主包名为元道相机的包名。字符串类型。如：com.ydtx.camera',
  `ua_channel_id` varchar(255) DEFAULT NULL COMMENT '推广渠道ID：打开当前快应用的用户是通过哪个推广渠道ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `ua_link_id` varchar(255) DEFAULT NULL COMMENT '推广链接ID：打开当前快应用的用户是通过哪个推广链接ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `ua_landing_id` varchar(255) DEFAULT NULL COMMENT '推广落地页ID：打开当前快应用的用户是通过哪个推广落地页ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `ua_site_id` varchar(255) DEFAULT NULL COMMENT '推广媒体位ID：打开当前快应用的用户是通过哪个推广媒体位ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `ua_account_id` varchar(255) DEFAULT NULL COMMENT '推广账号ID：打开当前快应用的用户是通过哪个推广账号ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `ua_plan_id` varchar(255) DEFAULT NULL COMMENT '推广计划ID：打开当前快应用的用户是通过哪个推广计划ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `ua_group_id` varchar(255) DEFAULT NULL COMMENT '推广广告组ID：打开当前快应用的用户是通过哪个推广广告组ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `ua_creative_id` varchar(255) DEFAULT NULL COMMENT '推广创意ID：打开当前快应用的用户是通过哪个推广创意ID买来的，相关参数由服务端生成的相关投放链接和监测链接直接带给App。字符串类型',
  `create_time_milli_unix` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间戳，毫秒级Unix时间戳，由接口传入',
  `db_create_time_milli_unix` bigint(20) NOT NULL DEFAULT '0' COMMENT '写入DB的时间戳，毫秒级Unix时间戳，由服务写入',
  PRIMARY KEY (`id`),
  KEY `idx_device_ua_link` (`device_id`, `ua_link_id`, `create_time_milli_unix`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='埋点表：记录用户行为埋点数据';

-- 快应用用户表
DROP TABLE IF EXISTS `quick_app_user`;
CREATE TABLE `quick_app_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `device_id` varchar(255) DEFAULT NULL COMMENT '设备id：对应埋点表的deviceID',
  `source_bundle` varchar(255) DEFAULT NULL COMMENT '来源宿主包名：对应埋点表的sourceBundle，该字段作用是如果配置链接配置中配置了过滤包，则这种用户不回传，但计算预估收益不考虑过滤',
  `ua_channel_id` varchar(255) DEFAULT NULL COMMENT '推广渠道ID：对应埋点表的UAchannelID',
  `ua_account_id` varchar(255) DEFAULT NULL COMMENT '推广账号ID：对应埋点表的UAaccountID',
  `ua_plan_id` varchar(255) DEFAULT NULL COMMENT '推广计划ID：对应埋点表的UAplanID',
  `ua_group_id` varchar(255) DEFAULT NULL COMMENT '推广广告组ID：对应埋点表的UAgroupID',
  `ua_creative_id` varchar(255) DEFAULT NULL COMMENT '推广创意ID：对应埋点表的UAcreativeID',
  `ua_track_id` varchar(4096) DEFAULT NULL COMMENT '投放侧traceId：三方监测接口里的__TRACK_ID__值，字符串类型，最大长度4096字节',
  `ua_advertiser_id` varchar(255) DEFAULT NULL COMMENT '广告主id：三方监测接口里的__ADVERTISER_ID__值，字符串类型，最大长度255个字符',
  `ua_link_id` varchar(255) DEFAULT NULL COMMENT '推广链接ID：对应埋点表的UAlinkID',
  `ua_site_id` varchar(255) DEFAULT NULL COMMENT '推广媒体位ID：对应埋点表的UAsiteID',
  `ua_landing_id` varchar(255) DEFAULT NULL COMMENT '推广落地页ID：对应埋点表的UAlandingID',
  `launch_success_time` int(11) DEFAULT NULL COMMENT '启动成功时间：秒级时间戳，整数类型，本记录是在埋点事件为启动成功时初始化，因此该字段的值是对应启动成功事件的创建时间',
  `exposure_count` int(11) DEFAULT '0' COMMENT '曝光量：count（埋点表的曝光事件/广告展示事件），整数类型',
  `click_count` int(11) DEFAULT '0' COMMENT '点击量：count（埋点表的点击事件），整数类型',
  `max_ecpm_fen` int(11) DEFAULT NULL COMMENT '以"分"为单位的最高ecpm，即单位：分/cpm，值为埋点表点击事件的max（ecpmFen），整数类型',
  `avg_ecpm_fen` int(11) DEFAULT NULL COMMENT '以"分"为单位的平均ecpm，值为埋点表曝光事件的sum（ecpmFen）/count，整数类型',
  `arpu_fen` int(11) DEFAULT NULL COMMENT '以"分"为单位的arpu值，值为埋点表曝光事件(即广告展示事件)的sum（ecpmFen）/1000 （备注：除以1000转化为单个请求），整数类型',
  `calc_completed` char(1) DEFAULT 'N' COMMENT '指标是否计算完成：N表示未计算完成，Y表示计算完成，默认值为N，字符串类型',
  `callbacked` char(1) DEFAULT 'N' COMMENT '是否已回传：N表示未回传，Y表示已回传，默认值为N，字符串类型',
  `callback_time` int(11) DEFAULT NULL COMMENT '回传时间：秒级时间戳，默认值为null',
  `user_key` varchar(500) DEFAULT NULL COMMENT '用户表索引字段：由ua_link_id、ua_group_id、calc_completed、callbacked 4个字段的值中间下划线组成的字符串，字段为null则用-1代替',
  `user_level` int(11) DEFAULT '-1' COMMENT '用户分层字段：数字类型，默认值是-1，有值的话一般会在1~5之间，最大不超过10',
  `calc_finish_time` int(11) DEFAULT NULL COMMENT '指标计算完成的时间：秒级时间戳，默认值为null',
  `create_time_unix` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间戳，秒级Unix时间戳',
  PRIMARY KEY (`id`),
  KEY `idx_calc_completed_launch_time` (`calc_completed`, `launch_success_time`),
  KEY `idx_user_key_level_launch_time` (`user_key`, `user_level`, `launch_success_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='快应用用户表：记录用户推广信息和统计数据';

-- 回传统计表
DROP TABLE IF EXISTS `callback_statistics`;
CREATE TABLE `callback_statistics` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `ua_link_id` varchar(255) DEFAULT NULL COMMENT '推广链接ID：对应埋点表的UAlinkID',
  `ua_group_id` varchar(255) DEFAULT NULL COMMENT '推广广告组ID：对应埋点表的UAgroupID',
  `ua_creative_id` varchar(255) DEFAULT NULL COMMENT '推广创意ID：对应埋点表的UAcreativeID',
  `dimension_key` varchar(500) DEFAULT NULL COMMENT '维度key：标识当前记录是什么维度，暂时是ua_link_id和ua_group_id字段用下划线拼接起来的字符串，未来可能扩展',
  `callback_date` int(11) NOT NULL COMMENT '回传日期：yyyyMMdd格式的固定8位的日期数字，比如：20250105',
  `total_ecpm_fen` int(11) DEFAULT '0' COMMENT '当前预估ecpm总和：单位为"分"，整数类型，默认为0，逻辑为相同维度下埋点表的曝光事件的ecpmFen总和',
  `callback_coefficient` int(11) DEFAULT '0' COMMENT '回传系数：回传系数值，格式为整数，默认为0',
  `need_callback_total` int(11) DEFAULT '0' COMMENT '需回传总数：需要回传的人数总和，整数类型，默认为0。公式为：当前预估ecpm总和/（回传系数*1000），向上取整',
  `callbacked_count` int(11) DEFAULT '0' COMMENT '已回传数：记录当前已回传个数。整数，默认为0',
  `create_time_unix` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间戳，秒级Unix时间戳',
  `update_time_unix` int(11) NOT NULL DEFAULT '0' COMMENT '更新时间戳，秒级Unix时间戳',
  `valid` tinyint(1) DEFAULT '1' COMMENT '是否有效：1-有效，null-删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dimension_key_date_valid` (`dimension_key`, `callback_date`, `valid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回传统计表：记录回传数据的统计信息';
