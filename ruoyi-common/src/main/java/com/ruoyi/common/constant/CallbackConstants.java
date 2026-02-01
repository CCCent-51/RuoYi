package com.ruoyi.common.constant;

/**
 * 用户回传相关常量
 *
 * @author ruoyi
 * @date 2025-01-23
 */
public class CallbackConstants {

    /** 用户回传定时任务相关常量 */

    /** 线程池A核心线程数 */
    public static final int THREAD_POOL_A_CORE_SIZE = 5;

    /** 线程池A最大线程数 */
    public static final int THREAD_POOL_A_MAX_SIZE = 10;

    /** 线程池A队列大小 */
    public static final int THREAD_POOL_A_QUEUE_SIZE = 50;

    /** 线程池B核心线程数 */
    public static final int THREAD_POOL_B_CORE_SIZE = 20;

    /** 线程池B最大线程数 */
    public static final int THREAD_POOL_B_MAX_SIZE = 40;

    /** 线程池B队列大小 */
    public static final int THREAD_POOL_B_QUEUE_SIZE = 200;

    /** 线程池保持存活时间（秒） */
    public static final int THREAD_POOL_KEEP_ALIVE_TIME = 60;

    /** 回传分页大小 */
    public static final int CALLBACK_PAGE_SIZE = 50;

    /** 高价值用户查询分页大小 */
    public static final int USER_PAGE_SIZE = 200;

    /** 时间扩展间隔（秒）- 15分钟 */
    public static final int TIME_EXTENSION_INTERVAL = 15 * 60;

    /** 初始时间范围（秒）- 2分钟 */
    public static final int INITIAL_TIME_RANGE = 2 * 60;

    /** 最大用户分层 */
    public static final int MAX_USER_LEVEL = 5;

    /** 回传接口地址 */
    public static final String CALLBACK_URL = "https://ads-drcn.platform.hihonorcloud.com/api/ad-tracking/v1/conversion";

    /** 快应用自定义事件ID */
    public static final int QUICK_APP_EVENT_ID = 900401;

    /** 连接超时时间（毫秒） */
    public static final int CONNECT_TIMEOUT = 5000;

    /** 读取超时时间（毫秒） */
    public static final int READ_TIMEOUT = 10000;

    /** 毫秒转换因子（秒转毫秒） */
    public static final int MILLISECONDS_PER_SECOND = 1000;

    /** 向上取整的毫秒偏移量（999毫秒） */
    public static final int MILLISECOND_OFFSET = 999;

    /** 回传接口地址环境变量 */
    public static final String CALLBACK_URL_ENV_VAR = "CALLBACK_URL";

    /** 手动回传线程池：核心线程数 */
    public static final int MANUAL_CALLBACK_POOL_CORE_SIZE = 5;

    /** 手动回传线程池：队列大小 */
    public static final int MANUAL_CALLBACK_POOL_QUEUE_SIZE = 15;
}
