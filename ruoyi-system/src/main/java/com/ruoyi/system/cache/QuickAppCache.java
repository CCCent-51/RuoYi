package com.ruoyi.system.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.mapper.QuickAppMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 快应用本地缓存（双向索引）
 * 遵循规范：使用 Caffeine，数据模型以 Cache 结尾，字段瘦身
 */
@Component
public class QuickAppCache {
    private static final Logger log = LoggerFactory.getLogger(QuickAppCache.class);

    /**
     * 快应用缓存模型
     */
    public static class QuickAppCacheModel {
        private Long appId;
        private String appBundle;
        private String appName;

        public QuickAppCacheModel() {}

        public QuickAppCacheModel(Long appId, String appBundle, String appName) {
            this.appId = appId;
            this.appBundle = appBundle;
            this.appName = appName;
        }

        public Long getAppId() { return appId; }
        public void setAppId(Long appId) { this.appId = appId; }
        public String getAppBundle() { return appBundle; }
        public void setAppBundle(String appBundle) { this.appBundle = appBundle; }
        public String getAppName() { return appName; }
        public void setAppName(String appName) { this.appName = appName; }
    }

    private final LoadingCache<String, QuickAppCacheModel> bundleCache;
    private final LoadingCache<Long, QuickAppCacheModel> idCache;

    @Autowired
    private QuickAppMapper quickAppMapper;

    public QuickAppCache() {
        this.bundleCache = Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(Duration.ofHours(12))
                .build(this::loadByBundle);

        this.idCache = Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(Duration.ofHours(12))
                .build(this::loadById);
    }

    /**
     * 根据包名获取快应用缓存信息
     */
    public QuickAppCacheModel getByBundleFromLCache(String bundle) {
        if (StringUtils.isEmpty(bundle)) return null;
        try {
            return bundleCache.get(bundle);
        } catch (Exception e) {
            log.error("QuickAppCache.getByBundleFromLCache# 异常 bundle={} msg={}", bundle, e.getMessage());
            return null;
        }
    }

    /**
     * 根据 appId 获取快应用缓存信息
     */
    public QuickAppCacheModel getByIdFromLCache(Long appId) {
        if (appId == null) return null;
        try {
            return idCache.get(appId);
        } catch (Exception e) {
            log.error("QuickAppCache.getByIdFromLCache# 异常 appId={} msg={}", appId, e.getMessage());
            return null;
        }
    }

    private QuickAppCacheModel loadByBundle(String bundle) {
        QuickApp app = quickAppMapper.selectQuickAppByBundle(bundle);
        if (app == null) return null;
        QuickAppCacheModel model = convert(app);
        // 方案 B：交叉回填，保证双向索引一致性
        idCache.put(model.getAppId(), model);
        return model;
    }

    private QuickAppCacheModel loadById(Long appId) {
        QuickApp app = quickAppMapper.selectQuickAppByAppId(appId);
        if (app == null) return null;
        QuickAppCacheModel model = convert(app);
        // 方案 B：交叉回填
        bundleCache.put(model.getAppBundle(), model);
        return model;
    }

    private QuickAppCacheModel convert(QuickApp app) {
        QuickAppCacheModel model = new QuickAppCacheModel();
        model.setAppId(app.getAppId());
        model.setAppBundle(app.getAppBundle());
        model.setAppName(app.getAppName());
        return model;
    }
}
