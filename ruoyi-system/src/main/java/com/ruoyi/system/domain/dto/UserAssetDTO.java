package com.ruoyi.system.domain.dto;

import com.ruoyi.system.domain.AssetDomains;
import com.ruoyi.system.domain.UserAsset;
import lombok.Data;
import java.util.List;

@Data
public class UserAssetDTO extends UserAsset {
    // 关联的市场源码标题
    private String marketTitle;
    
    // 关联的市场源码封面
    private String marketCover;

    // 关联的域名列表
    private List<AssetDomains> domains;
    
    // 统计：捕获的数据量
    private Long capturedCount;
}