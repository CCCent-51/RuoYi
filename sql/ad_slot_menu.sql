-- ----------------------------
-- 广告位管理模块菜单配置
-- ----------------------------

-- ----------------------------
-- 广告位列表菜单
-- ----------------------------
-- 子菜单：广告位列表（父菜单ID为2000（素材管理），order_num为3，放在素材列表和素材配置之后）
INSERT INTO sys_menu (
    menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
    is_frame, is_cache, menu_type, visible, status, perms, icon,
    create_by, create_time, update_by, update_time, remark
) VALUES (
    2003, '广告位列表', 2000, 3, 'slot', 'material/slot/index', '', '',
    1, 0, 'C', '0', '0', '', 'appstore',
    'admin', sysdate(), '', NULL, '广告位列表菜单'
);

