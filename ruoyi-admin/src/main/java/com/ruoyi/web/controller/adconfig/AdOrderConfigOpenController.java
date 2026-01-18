package com.ruoyi.web.controller.adconfig;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.constant.OpenWebStatus;
import com.ruoyi.system.domain.AdLevel;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.vo.AdOrderConfigVO;
import com.ruoyi.system.service.IAdLevelService;
import com.ruoyi.system.service.IAdOrderConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import com.ruoyi.common.annotation.Anonymous;

/**
 * 广告顺序配置开放接口 信息操作处理
 *
 * @author ruoyi
 * @date 2025-01-01
 */
@Api(tags = "广告顺序配置开放接口")
@RestController
@Anonymous
@RequestMapping("/open/adconfig")
public class AdOrderConfigOpenController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(AdOrderConfigOpenController.class);

    @Autowired
    private IAdOrderConfigService adOrderConfigService;

    @Autowired
    private IAdLevelService adLevelService;

    /**
     * 查询广告顺序配置（开放接口，无需登录认证）
     * 根据厂商和快应用包名查询广告顺序配置信息
     * 入参为预留字段，当前版本暂不使用，未来版本扩展使用
     * 返回按层级交叉排序的广告位ID列表
     * 兜底逻辑：依次尝试前3个最小ID的配置，直到找到有广告位的配置
     *
     * @param manufacturer 厂商（预留字段）
     * @param appBundle 快应用包名（预留字段）
     * @return 广告顺序配置信息
     */
    @ApiOperation("查询广告顺序配置（开放接口）")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "manufacturer", value = "厂商（预留字段）", dataType = "String", dataTypeClass = String.class, paramType = "query"),
        @ApiImplicitParam(name = "appBundle", value = "快应用包名（预留字段）", dataType = "String", dataTypeClass = String.class, paramType = "query")
    })
    @GetMapping("/query")
    public R<AdOrderConfigVO> query(@RequestParam(required = false) String manufacturer,
                                   @RequestParam(required = false) String appBundle)
    {
        // 查询前3个ID最小的有效配置（兜底逻辑）
        List<AdOrderConfig> configs = adOrderConfigService.selectTop3MinIdConfigs();
        if (configs == null || configs.isEmpty())
        {
            log.error("未找到有效的广告顺序配置");
            AdOrderConfigVO result = new AdOrderConfigVO();
            result.setSortedAdSlotIds(new ArrayList<>());
            return OpenWebStatus.SUCCESS.buildSuccess(result);
        }

        // 依次尝试前3个配置
        List<Long> sortedSlotIds = null;
        for (int i = 0; i < configs.size() && i < 3; i++)
        {
            AdOrderConfig config = configs.get(i);
            // 查询该配置下的所有层级（按levelOrder升序）
            List<AdLevel> levels = adLevelService.selectAdLevelListByConfigId(config.getId());

            // 执行交叉排序
            sortedSlotIds = sortAdSlots(levels);

            // 如果找到有效的广告位，立即返回
            if (!sortedSlotIds.isEmpty())
            {
                break;
            }
            else
            {
                log.error("广告顺序配置ID[{}]下未找到有效的广告位，尝试下一个配置", config.getId());
            }
        }

        // 如果所有配置都没有广告位，记录错误日志
        if (sortedSlotIds == null || sortedSlotIds.isEmpty())
        {
            log.error("前3个广告顺序配置均未找到有效的广告位");
        }

        // 构建返回结果
        AdOrderConfigVO result = new AdOrderConfigVO();
        result.setSortedAdSlotIds(sortedSlotIds != null ? sortedSlotIds : new ArrayList<>());

        return OpenWebStatus.SUCCESS.buildSuccess(result);
    }

    /**
     * 广告位ID交叉排序算法
     * 按列优先的方式对各层级的广告位ID进行排序
     *
     * @param levels 广告层级列表（已按levelOrder升序排序）
     * @return 排序后的广告位ID列表
     */
    public List<Long> sortAdSlots(List<AdLevel> levels)
    {
        List<Long> result = new ArrayList<>();

        if (levels == null || levels.isEmpty())
        {
            return result;
        }

        // 解析每个层级的广告位ID列表
        List<String[]> levelSlots = new ArrayList<>();
        for (AdLevel level : levels)
        {
            if (level.getAdSlotIds() != null && !level.getAdSlotIds().trim().isEmpty())
            {
                String[] slots = level.getAdSlotIds().split(",");
                levelSlots.add(slots);
            }
        }

        // 找出最大列数
        int maxColumns = levelSlots.stream()
            .mapToInt(slots -> slots.length)
            .max()
            .orElse(0);

        // 按列优先遍历，收集结果
        for (int col = 0; col < maxColumns; col++)
        {
            for (String[] levelSlot : levelSlots)
            {
                if (col < levelSlot.length)
                {
                    String slotIdStr = levelSlot[col].trim();
                    if (!slotIdStr.isEmpty())
                    {
                        try
                        {
                            Long slotId = Long.parseLong(slotIdStr);
                            result.add(slotId);
                        }
                        catch (NumberFormatException e)
                        {
                            log.warn("无效的广告位ID格式: {}, 跳过该ID", slotIdStr);
                        }
                    }
                }
            }
        }

        return result;
    }
}
