package com.ruoyi.common.flood.service;

import com.ruoyi.common.flood.model.RequestSignature;

import javax.servlet.http.HttpServletRequest;

/**
 * 签名验证服务接口
 *
 * @author ruoyi
 */
public interface SignatureService {

    /**
     * 验证请求签名
     *
     * @param request  HTTP 请求
     * @param appSecret 应用密钥
     * @return true 表示验证通过
     */
    boolean verifySignature(HttpServletRequest request, String appSecret);

    /**
     * 验证请求签名（带 body）
     *
     * @param request   HTTP 请求
     * @param body      请求体
     * @param appSecret 应用密钥
     * @return true 表示验证通过
     */
    boolean verifySignature(HttpServletRequest request, String body, String appSecret);

    /**
     * 验证签名对象
     *
     * @param signature 签名对象
     * @param appSecret 应用密钥
     * @return true 表示验证通过
     */
    boolean verifySignature(RequestSignature signature, String appSecret);

    /**
     * 生成签名
     *
     * @param appId     应用 ID
     * @param timestamp 时间戳
     * @param nonce     随机字符串
     * @param body      请求体
     * @param appSecret 应用密钥
     * @return 签名
     */
    String generateSignature(String appId, long timestamp, String nonce, String body, String appSecret);

    /**
     * 检查 nonce 是否已使用（防重放）
     *
     * @param nonce 随机字符串
     * @return true 表示已使用
     */
    boolean isNonceUsed(String nonce);

    /**
     * 标记 nonce 已使用
     *
     * @param nonce  随机字符串
     * @param expire 过期时间（秒）
     */
    void markNonceUsed(String nonce, int expire);

    /**
     * 检查时间戳是否有效
     *
     * @param timestamp 时间戳
     * @param tolerance 容差时间（秒）
     * @return true 表示有效
     */
    boolean isTimestampValid(long timestamp, int tolerance);
}
