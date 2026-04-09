-- 设备表
CREATE TABLE `sys_device` (
  `device_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `device_code` varchar(64) DEFAULT '' COMMENT '设备编码',
  `device_name` varchar(50) DEFAULT '' COMMENT '设备名称',
  `device_type` varchar(50) DEFAULT '' COMMENT '设备类型',
  `device_model` varchar(50) DEFAULT '' COMMENT '设备型号',
  `device_location` varchar(100) DEFAULT '' COMMENT '设备位置',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `principal` varchar(50) DEFAULT '' COMMENT '负责人',
  `phone` varchar(11) DEFAULT '' COMMENT '联系电话',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`device_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- 新增设备管理菜单权限
INSERT INTO `sys_menu` VALUES (null, '设备管理', 'system', 'device', 1, 100, 'system/device/index', 1, 0, 'C', '0', '0', '', 'list', 'system:device:list', null, 'admin', sysdate(), '', null, '设备管理菜单');
INSERT INTO `sys_menu` VALUES (null, '设备查询', 'system', 'device', 2, 1, '#', 1, 0, 'F', '0', '0', '', 'search', 'system:device:query', null, 'admin', sysdate(), '', null, '');
INSERT INTO `sys_menu` VALUES (null, '设备新增', 'system', 'device', 3, 1, '#', 1, 0, 'F', '0', '0', '', 'add', 'system:device:add', null, 'admin', sysdate(), '', null, '');
INSERT INTO `sys_menu` VALUES (null, '设备修改', 'system', 'device', 4, 1, '#', 1, 0, 'F', '0', '0', '', 'edit', 'system:device:edit', null, 'admin', sysdate(), '', null, '');
INSERT INTO `sys_menu` VALUES (null, '设备删除', 'system', 'device', 5, 1, '#', 1, 0, 'F', '0', '0', '', 'remove', 'system:device:remove', null, 'admin', sysdate(), '', null, '');
INSERT INTO `sys_menu` VALUES (null, '设备导出', 'system', 'device', 6, 1, '#', 1, 0, 'F', '0', '0', '', 'import', 'system:device:export', null, 'admin', sysdate(), '', null, '');