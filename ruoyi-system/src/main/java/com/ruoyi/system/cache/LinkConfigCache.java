package com.ruoyi.system.cache;

import java.time.Duration;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.ruoyi.system.domain.LinkConfig;
import com.ruoyi.system.mapper.LinkConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 本地缓存：LinkConfig （key=linkConfigId）
 */
@Component
public class LinkConfigCache
{
    private final Cache<Long, LinkConfig> cache;

    private static final Logger log = LoggerFactory.getLogger(LinkConfigCache.class);

    @Autowired
    private LinkConfigMapper linkConfigMapper;

    public LinkConfigCache()
    {
        this.cache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(Duration.ofMinutes(3))
            .build();
    }

    public LinkConfig get(Long linkConfigId)
    {
        if (linkConfigId == null) return null;
        return cache.get(linkConfigId, id -> loadFromDb(id));
    }

    private LinkConfig loadFromDb(Long id)
    {
        try
        {
            return linkConfigMapper.selectLinkConfigById(id);
        }
        catch (Exception e)
        {
            log.error("LinkConfigCache.loadFromDb# load failed id={} msg={}", id, e.getMessage(), e);
            return null;
        }
    }

    public void put(Long id, LinkConfig cfg)
    {
        if (id == null || cfg == null) return;
        cache.put(id, cfg);
    }

    public void invalidate(Long id)
    {
        if (id == null) return;
        cache.invalidate(id);
    }

    public void invalidateAll(java.util.Collection<Long> ids)
    {
        if (ids == null || ids.isEmpty()) return;
        cache.invalidateAll(ids);
    }

    public void clear()
    {
        cache.invalidateAll();
    }

    /**
     * 批量读取（read-through），单次建议不超过20条
     */
    public java.util.List<LinkConfig> getAll(java.util.Collection<Long> ids)
    {
        java.util.List<LinkConfig> res = new java.util.ArrayList<>();
        if (ids == null || ids.isEmpty()) return res;
        // limit to 20
        java.util.List<Long> idList = new java.util.ArrayList<>();
        int c = 0;
        for (Long id : ids)
        {
            if (c >= 20) break;
            idList.add(id);
            c++;
        }

        // get present from cache
        java.util.Map<Long, LinkConfig> present = new java.util.HashMap<>(cache.getAllPresent(idList));

        // collect missing ids
        java.util.List<Long> missing = new java.util.ArrayList<>();
        for (Long id : idList)
        {
            if (!present.containsKey(id)) missing.add(id);
        }

        // batch load missing from DB
        if (!missing.isEmpty())
        {
            try
            {
                java.util.List<LinkConfig> loaded = linkConfigMapper.selectLinkConfigByIds(missing);
                if (loaded != null)
                {
                    for (LinkConfig lc : loaded)
                    {
                        if (lc != null && lc.getLinkConfigId() != null)
                        {
                            cache.put(lc.getLinkConfigId(), lc);
                            present.put(lc.getLinkConfigId(), lc);
                        }
                    }
                }
            }
            catch (Exception e)
            {
                log.error("LinkConfigCache.getAll# 批量加载失败 ids={} msg={}", missing, e.getMessage(), e);
            }
        }

        // assemble result in input order
        for (Long id : idList)
        {
            res.add(present.get(id));
        }
        return res;
    }
}


