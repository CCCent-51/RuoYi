package com.ruoyi.common.constant;

/** 系统配置键常量，代码需要的所有系统配置键都需要放到这里 */
public abstract class SystemConfigKeys {
    /** 快应用用户静态配置 */
    public static final String QUICK_APP_USER_STATIC_CONFIG = "quick_app_user_static_config";

    /** 快应用配置需要屏蔽的城市列表，格式：{"广东省":["佛山","深圳"],"浙江省":["杭州"]} */
    public static final String QUICK_APP_CITY_BLACK_LIST = "quick_app_city_black_list";

    /** 快应用配置需要屏蔽的包名列表，格式：["browser","com.cat.readall","null"] **/
    public static final String QUICK_APP_PACKAGE_BLACK_LIST = "quick_app_package_black_list";
}
