package com.ruoyi.system.cache;

import java.time.Duration;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.ruoyi.system.domain.LaunchLink;
import com.ruoyi.system.mapper.LaunchLinkMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 本地缓存：LaunchLink （key=linkId）
 * 缓存条目仅缓存 valid = 1 的记录（mapper.selectLaunchLinkByLinkId 已包含 valid = 1 条件）
 */
@Component
public class LaunchLinkCache
{
    private final Cache<String, LaunchLink> cache;

    @Autowired
    private LaunchLinkMapper launchLinkMapper;

    private static final Logger log = LoggerFactory.getLogger(LaunchLinkCache.class);

    public LaunchLinkCache()
    {
        this.cache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(Duration.ofMinutes(3))
            .build();
    }

    public LaunchLink get(String linkId)
    {
        if (linkId == null) return null;
        return cache.get(linkId, id -> loadFromDb(id));
    }

    private LaunchLink loadFromDb(String linkId)
    {
        try
        {
            return launchLinkMapper.selectLaunchLinkByLinkId(linkId);
        }
        catch (Exception e)
        {
            log.error("LaunchLinkCache.loadFromDb# load failed linkId={} msg={}", linkId, e.getMessage(), e);
            return null;
        }
    }

    public void put(String linkId, LaunchLink launchLink)
    {
        if (linkId == null || launchLink == null) return;
        cache.put(linkId, launchLink);
    }

    public void invalidate(String linkId)
    {
        if (linkId == null) return;
        cache.invalidate(linkId);
    }

    public void invalidateAll(java.util.Collection<String> linkIds)
    {
        if (linkIds == null || linkIds.isEmpty()) return;
        cache.invalidateAll(linkIds);
    }

    public void clear()
    {
        cache.invalidateAll();
    }

    /**
     * 批量读取（read-through），单次建议不超过20条
     */
    public java.util.List<LaunchLink> getAll(java.util.Collection<String> linkIds)
    {
        java.util.List<LaunchLink> res = new java.util.ArrayList<>();
        if (linkIds == null || linkIds.isEmpty()) return res;
        // limit to 20
        java.util.List<String> idList = new java.util.ArrayList<>();
        int c = 0;
        for (String id : linkIds)
        {
            if (c >= 20) break;
            idList.add(id);
            c++;
        }

        // get present from cache
        java.util.Map<String, LaunchLink> present = new java.util.HashMap<>(cache.getAllPresent(idList));

        // collect missing ids
        java.util.List<String> missing = new java.util.ArrayList<>();
        for (String id : idList)
        {
            if (!present.containsKey(id)) missing.add(id);
        }

        // batch load missing from DB
        if (!missing.isEmpty())
        {
            try
            {
                java.util.List<LaunchLink> loaded = launchLinkMapper.selectLaunchLinkByLinkIds(missing);
                if (loaded != null)
                {
                    for (LaunchLink ll : loaded)
                    {
                        if (ll != null && ll.getLinkId() != null)
                        {
                            cache.put(ll.getLinkId(), ll);
                            present.put(ll.getLinkId(), ll);
                        }
                    }
                }
            }
            catch (Exception e)
            {
                log.error("LaunchLinkCache.getAll# 批量加载失败 ids={} msg={}", missing, e.getMessage(), e);
            }
        }

        // assemble result in input order
        for (String id : idList)
        {
            res.add(present.get(id));
        }
        return res;
    }
}


