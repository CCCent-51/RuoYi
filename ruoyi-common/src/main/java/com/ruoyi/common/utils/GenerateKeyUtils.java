package com.ruoyi.common.utils;

/**
 * 键值生成工具类
 *
 * @author ruoyi
 */
public class GenerateKeyUtils {

    /**
     * 生成用户key
     * 用户表索引字段：由ua_link_id、ua_group_id、calc_completed、callbacked 4个字段的值中间下划线组成的字符串，字段为null则用-1代替
     *
     * @param uaLinkId 推广链接ID
     * @param uaGroupId 推广广告组ID
     * @param calcCompleted 计算完成状态
     * @param callbacked 回传状态
     * @return 用户key字符串
     */
    public static String generateUserKey(String uaLinkId, String uaGroupId, String calcCompleted, String callbacked) {
        // 如果字段为null，用-1代替，然后用下划线连接
        String linkId = uaLinkId != null ? uaLinkId : "-1";
        String groupId = uaGroupId != null ? uaGroupId : "-1";
        String calc = calcCompleted != null ? calcCompleted : "-1";
        String callback = callbacked != null ? callbacked : "-1";

        return linkId + "_" + groupId + "_" + calc + "_" + callback;
    }


    /**
     * 检查维度key是否合法
     * @param uaLinkId
     * @param uaGroupId
     * @return true: 合法, false: 不合法
     */
    public static Boolean checkDimensionKey(String uaLinkId, String uaGroupId) {
        return StringUtils.isNotEmpty(uaLinkId) && StringUtils.isNotEmpty(uaGroupId);
    }

    /**
     * 生成维度key
     * 回传统计表维度key：暂时是ua_link_id和ua_group_id字段用下划线拼接起来的字符串，字段为null则用空字符串代替
     *
     * @param uaLinkId 推广链接ID
     * @param uaGroupId 推广广告组ID
     * @return 维度key字符串
     */
    public static String generateDimensionKey(String uaLinkId, String uaGroupId) {
        // 如果字段为null，用-1代替，然后用下划线连接
        String linkId = uaLinkId != null ? uaLinkId : "-1";
        String groupId = uaGroupId != null ? uaGroupId : "-1";

        return linkId + "_" + groupId;
    }

    /**
     * 生成用户回传key
     * 用于查询已计算完成但未回传的用户，格式为：dimension_key_Y_N
     *
     * @param uaLinkId 推广链接ID
     * @param uaGroupId 推广广告组ID
     * @return 用户回传key字符串
     */
    public static String generateUserCallbackKey(String uaLinkId, String uaGroupId) {
        String dimensionKey = generateDimensionKey(uaLinkId, uaGroupId);
        return dimensionKey + "_Y_N";
    }

    /**
     * 根据维度key生成用户回传key
     * 用于查询已计算完成但未回传的用户，格式为：dimension_key_Y_N
     *
     * @param dimensionKey 维度key
     * @return 用户回传key字符串
     */
    public static String generateUserCallbackKeyByDimension(String dimensionKey) {
        if (dimensionKey == null) {
            return null;
        }
        return dimensionKey + "_Y_N";
    }
}
