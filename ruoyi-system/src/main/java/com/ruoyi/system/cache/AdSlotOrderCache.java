package com.ruoyi.system.cache;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.ruoyi.common.enums.AdShowTypeEnum;
import com.ruoyi.common.enums.PriceMode;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.AdLevel;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import com.ruoyi.system.mapper.AdLevelMapper;
import com.ruoyi.system.mapper.AdOrderConfigMapper;
import com.ruoyi.system.mapper.AdSlotMapper;

/**
 * 本地缓存：C端广告位顺序列表
 *
 * key：广告顺序配置id (configId)
 * value：广告位顺序快照（不包含随机与排序结果）
 *
 * 缓存策略：
 *  - refreshAfterWrite：3分钟（访问到期后异步刷新）
 *  - expireAfterWrite ：10分钟（硬到期）
 *  - maximumSize：500
 *
 * @author ruoyi
 * @date 2025-01-30
 */
@Component
public class AdSlotOrderCache
{
    private static final Logger log = LoggerFactory.getLogger(AdSlotOrderCache.class);

    private static final int FORCE_FULL_SCREEN_TOP_N = 5;

    private final LoadingCache<Long, DefaultSnapshot> cache;

    @Autowired
    private AdOrderConfigMapper adOrderConfigMapper;

    @Autowired
    private AdLevelMapper adLevelMapper;

    @Autowired
    private AdSlotMapper adSlotMapper;

    public AdSlotOrderCache()
    {
        this.cache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(Duration.ofMinutes(5))
            .refreshAfterWrite(Duration.ofMinutes(4))
            .build(this::loadByConfigId);
    }

    /**
     * 获取指定配置的广告位顺序列表（带缓存）
     * 遵循规范：查询本地缓存的方法以FromLCache结尾
     *
     * @param configId 配置ID
     * @return 已排好序的广告位列表（可能为空列表，但不为 null）
     */
    public List<AdSlotOrderVO> getByConfigIdFromLCache(Long configId)
    {
        if (configId == null)
        {
            return Collections.emptyList();
        }
        try
        {
            DefaultSnapshot snapshot = cache.get(configId);
            return buildVoListFromSnapshot(snapshot);
        }
        catch (Exception e)
        {
            log.error("AdSlotOrderCache.getByConfigIdFromLCache# 从缓存获取广告位顺序失败 configId={} msg={}", configId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * 主动失效指定配置缓存
     */
    public void invalidate(Long configId)
    {
        if (configId != null)
        {
            cache.invalidate(configId);
        }
    }

    /**
     * 清空所有缓存
     */
    public void clear()
    {
        cache.invalidateAll();
    }

    /**
     * 加载指定 configId 的数据（给 Caffeine 使用）
     */
    private DefaultSnapshot loadByConfigId(Long configId)
    {
        if (configId == null)
        {
            return DefaultSnapshot.empty();
        }
        return buildSnapshotSafely(configId);
    }

    /**
     * 构建广告位顺序快照（带总异常保护）
     */
    private DefaultSnapshot buildSnapshotSafely(Long configId)
    {
        try
        {
            return buildSnapshotInternal(configId);
        }
        catch (Exception e)
        {
            log.error("AdSlotOrderCache.buildSnapshotSafely# 构建广告位顺序快照异常 configId={} msg={}", configId, e.getMessage(), e);
            return DefaultSnapshot.empty();
        }
    }

    /**
     * 构建快照
     */
    private DefaultSnapshot buildSnapshotInternal(Long configId)
    {
        // 1. 校验配置是否存在且有效
        AdOrderConfig config = adOrderConfigMapper.selectAdOrderConfigById(configId);
        if (config == null || config.getId() == null)
        {
            log.warn("AdSlotOrderCache.buildSnapshotInternal# 未找到有效的广告顺序配置 configId={}", configId);
            return DefaultSnapshot.empty();
        }

        // 2. 查询该配置下所有有效 level（按层级升序）
        List<AdLevel> levelList;
        try
        {
            levelList = adLevelMapper.selectAdLevelListByConfigId(configId);
        }
        catch (Exception e)
        {
            log.error("AdSlotOrderCache.buildSnapshotInternal# 查询配置下广告层级异常 configId={} msg={}", configId, e.getMessage(), e);
            return DefaultSnapshot.empty();
        }

        if (levelList == null || levelList.isEmpty())
        {
            log.warn("AdSlotOrderCache.buildSnapshotInternal# 配置id={} 未找到有效的广告层级", configId);
            return DefaultSnapshot.empty();
        }

        // 3. 按层级解析广告位ID
        List<List<Long>> levelSlotIdList = new ArrayList<>();
        Set<Long> uniqueSlotIds = new HashSet<>();
        int validLevelCount = 0;

        for (AdLevel level : levelList)
        {
            if (level == null)
            {
                continue;
            }
            List<Long> parsedIds = parseAdSlotIds(level, configId);
            if (parsedIds.isEmpty())
            {
                continue;
            }

            levelSlotIdList.add(parsedIds);
            validLevelCount++;
            uniqueSlotIds.addAll(parsedIds);
        }

        if (validLevelCount == 0 || levelSlotIdList.isEmpty() || uniqueSlotIds.isEmpty())
        {
            log.warn("AdSlotOrderCache.buildSnapshotInternal# 配置id={} 的所有层级广告位ID均不可用", configId);
            return DefaultSnapshot.empty();
        }

        // 4. 批量查询广告位详情并构建 slotMap
        Map<Long, AdSlot> slotMap = querySlotMapBySlotIds(uniqueSlotIds);
        if (slotMap.isEmpty())
        {
            log.warn("AdSlotOrderCache.buildSnapshotInternal# 批量查询广告位详情结果为空 configId={}", configId);
            return DefaultSnapshot.empty();
        }

        return new DefaultSnapshot(configId, levelSlotIdList, slotMap);
    }

    private Map<Long, AdSlot> querySlotMapBySlotIds(Set<Long> uniqueIds)
    {
        if (uniqueIds == null || uniqueIds.isEmpty())
        {
            return Collections.emptyMap();
        }

        String joinedIds = uniqueIds.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(","));

        List<AdSlot> slots;
        try
        {
            AdSlot param = new AdSlot();
            param.setAdSlotIds(joinedIds);
            slots = adSlotMapper.selectAdSlotList(param);
        }
        catch (Exception e)
        {
            log.error("AdSlotOrderCache.querySlotMapBySlotIds# 批量查询广告位详情异常 msg={}", e.getMessage(), e);
            return Collections.emptyMap();
        }

        if (slots == null || slots.isEmpty())
        {
            return Collections.emptyMap();
        }

        Map<Long, AdSlot> slotMap = new HashMap<>(slots.size());
        for (AdSlot slot : slots)
        {
            if (slot != null && slot.getAdSlotId() != null)
            {
                slotMap.put(slot.getAdSlotId(), slot);
            }
        }

        return slotMap;
    }

    private List<AdSlotOrderVO> buildVoListFromSnapshot(DefaultSnapshot snapshot)
    {
        if (snapshot == null || snapshot.isEmpty())
        {
            return Collections.emptyList();
        }

        // 1) 每层复制并 shuffle，避免污染缓存
        List<List<Long>> shuffledLevelSlotIdList = new ArrayList<>();
        for (List<Long> lvl : snapshot.getLevelSlotIdList())
        {
            if (lvl == null || lvl.isEmpty())
            {
                continue;
            }
            List<Long> copied = new ArrayList<>(lvl);
            Collections.shuffle(copied);
            shuffledLevelSlotIdList.add(copied);
        }

        if (shuffledLevelSlotIdList.isEmpty())
        {
            log.warn("AdSlotOrderCache.buildVoListFromSnapshot# 快照configId={} 层级广告位列表为空", snapshot.getConfigId());
            return Collections.emptyList();
        }

        // 2) 轮询生成顺序
        List<Long> orderedSlotIds = buildOrderedSlotIdList(shuffledLevelSlotIdList);
        if (orderedSlotIds.isEmpty())
        {
            log.warn("AdSlotOrderCache.buildVoListFromSnapshot# 快照configId={} 轮询后广告位ID列表为空", snapshot.getConfigId());
            return Collections.emptyList();
        }

        // 3) 组装 VO
        List<AdSlotOrderVO> result = new ArrayList<>();
        Map<Long, AdSlot> slotMap = snapshot.getSlotMap();

        for (Long slotId : orderedSlotIds)
        {
            AdSlot slot = slotMap.get(slotId);
            if (slot == null)
            {
                log.warn("AdSlotOrderCache.buildVoListFromSnapshot# 查询不到广告位详情，adSlotId={} configId={}", slotId, snapshot.getConfigId());
                continue;
            }
            AdSlotOrderVO vo = convertToVo(slot);
            if (vo != null)
            {
                result.add(vo);
            }
        }

        // 4) 强制前5个全屏
        forceTopNFullScreen(result, FORCE_FULL_SCREEN_TOP_N);

        return result;
    }

    private void forceTopNFullScreen(List<AdSlotOrderVO> list, int topN)
    {
        if (list == null || list.isEmpty() || topN <= 0)
        {
            return;
        }

        int limit = Math.min(topN, list.size());
        Integer fullScreenCode = AdShowTypeEnum.FULL_SCREEN.getCode();
        for (int i = 0; i < limit; i++)
        {
            AdSlotOrderVO vo = list.get(i);
            if (vo != null)
            {
                vo.setShowType(fullScreenCode);
            }
        }
    }

    private List<Long> parseAdSlotIds(AdLevel level, Long configId)
    {
        List<Long> res = new ArrayList<>();
        String rawIds = level.getAdSlotIds();
        if (StringUtils.isEmpty(rawIds))
        {
            log.warn("AdSlotOrderCache.parseAdSlotIds# 配置id={} levelId={} 的广告位ID列表为空，已跳过", configId, level.getId());
            return res;
        }

        String[] parts = rawIds.split(",");
        Set<Long> dedup = new HashSet<>();
        for (String part : parts)
        {
            if (StringUtils.isEmpty(part))
            {
                continue;
            }
            String trimmed = part.trim();
            if (StringUtils.isEmpty(trimmed))
            {
                continue;
            }
            try
            {
                Long id = Long.valueOf(trimmed);
                if (dedup.add(id))
                {
                    res.add(id);
                }
            }
            catch (NumberFormatException e)
            {
                log.warn("AdSlotOrderCache.parseAdSlotIds# 配置id={} levelId={} 解析广告位ID失败 原始值={} msg={}",
                    configId, level.getId(), trimmed, e.getMessage());
            }
        }
        return res;
    }

    private List<Long> buildOrderedSlotIdList(List<List<Long>> levelSlotIdList)
    {
        List<Long> ordered = new ArrayList<>();
        if (levelSlotIdList == null || levelSlotIdList.isEmpty())
        {
            return ordered;
        }

        int levelCount = levelSlotIdList.size();
        int[] indexArr = new int[levelCount];
        boolean hasRemaining = true;

        while (hasRemaining)
        {
            hasRemaining = false;
            for (int i = 0; i < levelCount; i++)
            {
                List<Long> lvl = levelSlotIdList.get(i);
                int idx = indexArr[i];
                if (lvl == null || lvl.isEmpty() || idx >= lvl.size())
                {
                    continue;
                }
                ordered.add(lvl.get(idx));
                indexArr[i] = idx + 1;
                if (indexArr[i] < lvl.size())
                {
                    hasRemaining = true;
                }
            }
        }
        return ordered;
    }

    private AdSlotOrderVO convertToVo(AdSlot slot)
    {
        if (slot == null)
        {
            return null;
        }

        AdSlotOrderVO vo = new AdSlotOrderVO();
        vo.setId(slot.getAdSlotId());
        vo.setSlotId(slot.getAdnSlotId());

        AdShowTypeEnum showTypeEnum = AdShowTypeEnum.random();
        vo.setShowType(showTypeEnum != null ? showTypeEnum.getCode() : null);

        String priceMode = slot.getPriceMode();
        vo.setPriceMode(priceMode);

        Long priceFen = 0L;
        PriceMode mode = PriceMode.getByCode(priceMode);
        if (mode == PriceMode.MANAGED)
        {
            BigDecimal floorPrice = slot.getFloorPrice();
            if (floorPrice != null)
            {
                BigDecimal fen = floorPrice.multiply(BigDecimal.valueOf(100L));
                priceFen = fen.setScale(0, BigDecimal.ROUND_HALF_UP).longValue();
            }
        }
        else if (mode == PriceMode.BIDDING)
        {
            priceFen = 0L;
        }

        vo.setPriceFen(priceFen);

        return vo;
    }

    private static final class DefaultSnapshot
    {
        private final Long configId;
        private final List<List<Long>> levelSlotIdList;
        private final Map<Long, AdSlot> slotMap;

        private DefaultSnapshot(Long configId, List<List<Long>> levelSlotIdList, Map<Long, AdSlot> slotMap)
        {
            this.configId = configId;
            this.levelSlotIdList = levelSlotIdList != null ? levelSlotIdList : Collections.emptyList();
            this.slotMap = slotMap != null ? slotMap : Collections.emptyMap();
        }

        public static DefaultSnapshot empty()
        {
            return new DefaultSnapshot(null, Collections.emptyList(), Collections.emptyMap());
        }

        public boolean isEmpty()
        {
            return configId == null || levelSlotIdList == null || levelSlotIdList.isEmpty() || slotMap == null || slotMap.isEmpty();
        }

        public Long getConfigId()
        {
            return configId;
        }

        public List<List<Long>> getLevelSlotIdList()
        {
            return levelSlotIdList;
        }

        public Map<Long, AdSlot> getSlotMap()
        {
            return slotMap;
        }
    }
}
