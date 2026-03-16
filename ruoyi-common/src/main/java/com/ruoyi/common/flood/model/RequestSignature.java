package com.ruoyi.common.flood.model;

import java.io.Serializable;

/**
 * 请求签名信息
 *
 * @author ruoyi
 */
public class RequestSignature implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 应用 ID
     */
    private String appId;

    /**
     * 时间戳（毫秒）
     */
    private long timestamp;

    /**
     * 随机字符串
     */
    private String nonce;

    /**
     * 签名
     */
    private String signature;

    /**
     * 请求数据摘要
     */
    private String bodyHash;

    public RequestSignature() {
    }

    public RequestSignature(String appId, long timestamp, String nonce, String signature) {
        this.appId = appId;
        this.timestamp = timestamp;
        this.nonce = nonce;
        this.signature = signature;
    }

    // Getters and Setters
    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getBodyHash() {
        return bodyHash;
    }

    public void setBodyHash(String bodyHash) {
        this.bodyHash = bodyHash;
    }

    @Override
    public String toString() {
        return "RequestSignature{" +
                "appId='" + appId + '\'' +
                ", timestamp=" + timestamp +
                ", nonce='" + nonce + '\'' +
                ", signature='" + signature + '\'' +
                ", bodyHash='" + bodyHash + '\'' +
                '}';
    }
}
