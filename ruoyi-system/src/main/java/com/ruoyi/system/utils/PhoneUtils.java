/*
 * =====================================================
 * File: PhoneUtils.java
 * 工具类：校验中国手机号、固定电话及国际 E.164 号码
 * =====================================================
 */
package com.ruoyi.system.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
 
public final class PhoneUtils {
    // 中国大陆手机：支持可选 +86 或 86 前缀，允许分隔符
    private static final Pattern CHINA_MOBILE_NORMAL = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern CHINA_MOBILE_WITH_PREFIX = Pattern.compile("^(?:\\+?86)?1[3-9]\\d{9}$");
 
    // 固定电话：区号 3-4 位，可选括号/短横，7-8 位号码，可选分机
    private static final Pattern FIXED_LINE_NORMAL =
        Pattern.compile("^(?:0\\d{2,3}-?)?\\d{7,8}(?:-\\d{1,4})?$");
 
    // 国际 E.164：+ 开头后跟 8-15 位数字，可选分隔
    private static final Pattern E164_NORMAL =
        Pattern.compile("^\\+?[1-9]\\d{7,14}$");
 
    private PhoneUtils() { /* 私有构造，禁止实例化 */ }
 
    /**
     * 是否为中国大陆手机
     * @param phone 原始输入
     * @param allowSeparators 是否允许空格、-、() 分隔符
     */
    public static boolean isChinaMobile(String phone, boolean allowSeparators) {
        if (phone == null) return false;
        String normalized = normalize(phone, allowSeparators);
        return CHINA_MOBILE_WITH_PREFIX.matcher(normalized).matches();
    }
 
    /**
     * 是否为国内固定电话
     * @param phone 原始输入
     * @param allowSeparators 是否允许空格、-、() 分隔符
     */
    public static boolean isFixedLine(String phone, boolean allowSeparators) {
        if (phone == null) return false;
        String normalized = normalize(phone, allowSeparators);
        return FIXED_LINE_NORMAL.matcher(normalized).matches();
    }
 
    /**
     * 是否为国际 E.164 格式
     * @param phone 原始输入
     * @param allowSeparators 是否允许空格、- 分隔符
     */
    public static boolean isE164(String phone, boolean allowSeparators) {
        if (phone == null) return false;
        String normalized = normalize(phone, allowSeparators, false);
        return E164_NORMAL.matcher(normalized).matches();
    }
 
    /**
     * 批量过滤合法号码（任意一种类型）
     */
    public static List<String> filterValidPhones(List<String> phones,
                                                 boolean allowSeparators) {
        if (phones == null) return new ArrayList<String>();
        return phones.stream()
            .filter(p -> isChinaMobile(p, allowSeparators)
                      || isFixedLine(p, allowSeparators)
                      || isE164(p, allowSeparators))
            .collect(Collectors.toList());
    }
 
    /**
     * 根据分隔符配置归一化号码
     * @param input 原始
     * @param allowSeparators 是否允许移除括号、空格、短横
     */
    private static String normalize(String input, boolean allowSeparators) {
        return normalize(input, allowSeparators, true);
    }
 
    /**
     * 归一化内部方法
     * @param input 原始
     * @param allowSeparators 是否移除分隔符
     * @param allowParentheses 是否移除括号
     */
    private static String normalize(String input,
                                    boolean allowSeparators,
                                    boolean allowParentheses) {
        String s = input.trim();
        if (allowSeparators) {
            s = s.replaceAll("[\\s\\-]", "");
        }
        if (allowParentheses) {
            s = s.replaceAll("[()]", "");
        }
        return s;
    }
}