package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.ruoyi.common.enums.AdMatchStrategyFieldNameEnum;
import com.ruoyi.common.enums.AdMatchStrategyMatchTypeEnum;
import com.ruoyi.system.domain.AdMatchStrategyConfig;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.vo.AdMatchStrategyConfigVO;
import com.ruoyi.system.mapper.AdMatchStrategyConfigMapper;
import com.ruoyi.system.mapper.AdOrderConfigMapper;
import com.ruoyi.system.service.IAdMatchStrategyConfigService;

@Service
public class AdMatchStrategyConfigServiceImpl implements IAdMatchStrategyConfigService
{
    private static final Logger log = LoggerFactory.getLogger(AdMatchStrategyConfigServiceImpl.class);

    private static final int MATCH_VALUE_MAX_LENGTH = 3000;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private AdMatchStrategyConfigMapper adMatchStrategyConfigMapper;

    @Autowired
    private AdOrderConfigMapper adOrderConfigMapper;

    @Override
    public AdMatchStrategyConfig selectAdMatchStrategyConfigByStrategyId(Long strategyId)
    {
        return adMatchStrategyConfigMapper.selectAdMatchStrategyConfigByStrategyId(strategyId);
    }

    @Override
    public List<AdMatchStrategyConfigVO> selectAdMatchStrategyConfigList(AdMatchStrategyConfig adMatchStrategyConfig)
    {
        List<AdMatchStrategyConfig> list = adMatchStrategyConfigMapper.selectAdMatchStrategyConfigList(adMatchStrategyConfig);
        if (CollectionUtils.isEmpty(list))
        {
            return new ArrayList<>();
        }

        List<Long> configIds = list.stream()
            .map(AdMatchStrategyConfig::getConfigId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        Map<Long, String> configNameMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(configIds))
        {
            // 业务层连表：批量查询配置名称
            List<AdOrderConfig> configs = selectAdOrderConfigsByIds(configIds);
            if (!CollectionUtils.isEmpty(configs))
            {
                configNameMap = configs.stream()
                    .collect(Collectors.toMap(AdOrderConfig::getId, AdOrderConfig::getConfigName, (a, b) -> a));
            }
        }

        List<AdMatchStrategyConfigVO> result = new ArrayList<>(list.size());
        for (AdMatchStrategyConfig item : list)
        {
            AdMatchStrategyConfigVO vo = new AdMatchStrategyConfigVO();
            BeanUtils.copyProperties(item, vo);
            vo.setConfigName(configNameMap.get(item.getConfigId()));
            result.add(vo);
        }
        return result;
    }

    @Override
    public int insertAdMatchStrategyConfig(AdMatchStrategyConfig adMatchStrategyConfig)
    {
        validateForSave(adMatchStrategyConfig, null);

        long now = System.currentTimeMillis() / 1000;
        adMatchStrategyConfig.setValid(1);
        adMatchStrategyConfig.setCreateTimeUnix(now);
        adMatchStrategyConfig.setUpdateTimeUnix(now);

        log.info("AdMatchStrategyConfigServiceImpl.insertAdMatchStrategyConfig# 插入了一条数据，appId:{}, configId:{}, sequence:{}",
            adMatchStrategyConfig.getAppId(), adMatchStrategyConfig.getConfigId(), adMatchStrategyConfig.getSequence());

        return adMatchStrategyConfigMapper.insertAdMatchStrategyConfig(adMatchStrategyConfig);
    }

    @Override
    public int updateAdMatchStrategyConfig(AdMatchStrategyConfig adMatchStrategyConfig)
    {
        if (adMatchStrategyConfig == null || adMatchStrategyConfig.getStrategyId() == null)
        {
            throw new IllegalArgumentException("策略ID不能为空");
        }

        AdMatchStrategyConfig db = adMatchStrategyConfigMapper.selectAdMatchStrategyConfigByStrategyId(adMatchStrategyConfig.getStrategyId());
        if (db == null)
        {
            throw new IllegalArgumentException("策略不存在或已删除");
        }

        // 不允许修改 appId
        adMatchStrategyConfig.setAppId(db.getAppId());

        validateForSave(adMatchStrategyConfig, db.getStrategyId());

        long now = System.currentTimeMillis() / 1000;
        adMatchStrategyConfig.setUpdateTimeUnix(now);

        log.info("AdMatchStrategyConfigServiceImpl.updateAdMatchStrategyConfig# 更新了一条数据，strategyId:{}, appId:{}, configId:{}, sequence:{}",
            adMatchStrategyConfig.getStrategyId(), adMatchStrategyConfig.getAppId(), adMatchStrategyConfig.getConfigId(), adMatchStrategyConfig.getSequence());

        return adMatchStrategyConfigMapper.updateAdMatchStrategyConfig(adMatchStrategyConfig);
    }

    @Override
    public int deleteAdMatchStrategyConfigByStrategyIds(Long[] strategyIds)
    {
        if (strategyIds == null || strategyIds.length == 0)
        {
            return 0;
        }
        log.info("AdMatchStrategyConfigServiceImpl.deleteAdMatchStrategyConfigByStrategyIds# 批量软删除，ids:{}", (Object) strategyIds);
        return adMatchStrategyConfigMapper.deleteAdMatchStrategyConfigByStrategyIds(strategyIds);
    }

    @Override
    public int deleteAdMatchStrategyConfigByStrategyId(Long strategyId)
    {
        if (strategyId == null)
        {
            return 0;
        }
        log.info("AdMatchStrategyConfigServiceImpl.deleteAdMatchStrategyConfigByStrategyId# 软删除，id:{}", strategyId);
        return adMatchStrategyConfigMapper.deleteAdMatchStrategyConfigByStrategyId(strategyId);
    }

    @Override
    public boolean checkSequenceUnique(AdMatchStrategyConfig adMatchStrategyConfig)
    {
        if (adMatchStrategyConfig == null || adMatchStrategyConfig.getAppId() == null || adMatchStrategyConfig.getSequence() == null)
        {
            return true;
        }
        Long excludeId = adMatchStrategyConfig.getStrategyId();
        int count = adMatchStrategyConfigMapper.countSequenceExists(adMatchStrategyConfig.getAppId(), adMatchStrategyConfig.getSequence(), excludeId);
        return count == 0;
    }

    private void validateForSave(AdMatchStrategyConfig config, Long excludeStrategyId)
    {
        if (config == null)
        {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        if (config.getAppId() == null)
        {
            throw new IllegalArgumentException("快应用ID不能为空");
        }
        if (config.getConfigId() == null)
        {
            throw new IllegalArgumentException("关联配置不能为空");
        }
        if (config.getSequence() == null)
        {
            throw new IllegalArgumentException("序号不能为空");
        }
        if (!StringUtils.hasText(config.getMatchCondition()))
        {
            throw new IllegalArgumentException("匹配条件不能为空");
        }

        // 校验 configId 与 appId 归属
        AdOrderConfig orderConfig = adOrderConfigMapper.selectAdOrderConfigById(config.getConfigId());
        if (orderConfig == null)
        {
            throw new IllegalArgumentException("关联配置不存在或已删除");
        }
        if (!config.getAppId().equals(orderConfig.getAppId()))
        {
            throw new IllegalArgumentException("关联配置与快应用不匹配");
        }

        // 校验 sequence 唯一性
        int count = adMatchStrategyConfigMapper.countSequenceExists(config.getAppId(), config.getSequence(), excludeStrategyId);
        if (count > 0)
        {
            throw new IllegalArgumentException("序号已存在，不允许重复");
        }

        // 校验 matchCondition JSON
        List<MatchConditionItem> items;
        try
        {
            items = OBJECT_MAPPER.readValue(config.getMatchCondition(), new TypeReference<List<MatchConditionItem>>() {});
        }
        catch (Exception e)
        {
            log.warn("AdMatchStrategyConfigServiceImpl.validateForSave# matchCondition解析失败，matchCondition:{}", config.getMatchCondition(), e);
            throw new IllegalArgumentException("匹配条件格式不正确");
        }

        if (CollectionUtils.isEmpty(items))
        {
            throw new IllegalArgumentException("匹配条件不能为空");
        }

        // 校验字段名唯一性
        List<String> fieldNames = items.stream()
            .map(MatchConditionItem::getFieldName)
            .filter(StringUtils::hasText)
            .collect(Collectors.toList());
        long uniqueCount = fieldNames.stream().distinct().count();
        if (uniqueCount < fieldNames.size())
        {
            throw new IllegalArgumentException("相同的条件字段最多只能有一个");
        }

        for (MatchConditionItem item : items)
        {
            validateItem(item);
        }
    }

    private void validateItem(MatchConditionItem item)
    {
        if (item == null)
        {
            throw new IllegalArgumentException("匹配条件不能为空");
        }
        if (!StringUtils.hasText(item.getFieldName()))
        {
            throw new IllegalArgumentException("字段名不能为空");
        }
        if (!AdMatchStrategyFieldNameEnum.isValid(item.getFieldName()))
        {
            throw new IllegalArgumentException("字段名不合法");
        }
        if (!StringUtils.hasText(item.getMatchType()))
        {
            throw new IllegalArgumentException("匹配符不能为空");
        }
        if (!AdMatchStrategyMatchTypeEnum.isValid(item.getMatchType()))
        {
            throw new IllegalArgumentException("匹配符不合法");
        }
        if (!StringUtils.hasText(item.getMatchValue()))
        {
            throw new IllegalArgumentException("匹配值不能为空");
        }

        String matchValue = item.getMatchValue();
        if (matchValue.length() > MATCH_VALUE_MAX_LENGTH)
        {
            throw new IllegalArgumentException("匹配值长度不能超过" + MATCH_VALUE_MAX_LENGTH);
        }
        if (matchValue.contains(" "))
        {
            throw new IllegalArgumentException("匹配值不允许包含空格");
        }
        if (matchValue.contains("，"))
        {
            throw new IllegalArgumentException("匹配值仅支持英文逗号分隔");
        }
        if (matchValue.startsWith(",") || matchValue.endsWith(","))
        {
            throw new IllegalArgumentException("匹配值不允许以逗号开头或结尾");
        }
        if (matchValue.contains(",,"))
        {
            throw new IllegalArgumentException("匹配值不允许出现连续逗号");
        }
    }

    private List<AdOrderConfig> selectAdOrderConfigsByIds(List<Long> ids)
    {
        if (CollectionUtils.isEmpty(ids))
        {
            return new ArrayList<>();
        }
        return adOrderConfigMapper.selectAdOrderConfigByIds(ids);
    }

    public static class MatchConditionItem
    {
        private String fieldName;
        private String matchType;
        private String matchValue;

        public String getFieldName()
        {
            return fieldName;
        }

        public void setFieldName(String fieldName)
        {
            this.fieldName = fieldName;
        }

        public String getMatchType()
        {
            return matchType;
        }

        public void setMatchType(String matchType)
        {
            this.matchType = matchType;
        }

        public String getMatchValue()
        {
            return matchValue;
        }

        public void setMatchValue(String matchValue)
        {
            this.matchValue = matchValue;
        }
    }
}

