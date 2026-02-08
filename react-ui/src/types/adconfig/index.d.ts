/**
 * 广告顺序配置类型定义
 */

declare namespace API {
  // 广告顺序配置
  interface AdOrderConfig {
    id?: number; // 主键ID（自增，编辑时不可修改）
    appId?: number; // 快应用ID
    configName?: string; // 配置名称
    valid?: number; // 是否有效（1有效 null删除）
    createBy?: string; // 创建人（列表显示，编辑页面不展示）
    createTime?: string; // 创建时间（列表显示，编辑页面不展示）
    updateBy?: string; // 修改人（列表显示，编辑页面不展示）
    updateTime?: string; // 更新时间（列表显示，编辑页面不展示）
    remark?: string; // 备注
  }

  // 广告顺序配置列表响应
  interface AdOrderConfigPageResult {
    code: number;
    msg: string;
    total: number;
    rows: Array<AdOrderConfig>;
  }

  // 广告顺序配置详情响应
  interface AdOrderConfigInfoResult {
    code: number;
    msg: string;
    data: AdOrderConfig;
  }

  // 广告层级
  interface AdLevel {
    id?: number; // 主键ID（自增，编辑时不可修改）
    configId?: number; // 配置ID（关联ad_order_config.id）
    manufacturer?: string; // 厂商（1:荣耀，2:VIVO，3:华为，4:OPPO，5:小米）
    slotType?: string; // 代码位类型（N:原生）
    slotPrice?: number; // 代码位价格（保留两位小数）
    levelOrder?: number; // 代码位层级（同一配置下不能重复）
    adSlotIds?: string; // 广告位ID列表（英文逗号分隔，绑定ad_slot表的ad_slot_id）
    valid?: number; // 是否有效（1有效 null删除）
    createBy?: string; // 创建人（列表显示，编辑页面不展示）
    createTime?: string; // 创建时间（列表显示，编辑页面不展示）
    updateBy?: string; // 修改人（列表显示，编辑页面不展示）
    updateTime?: string; // 更新时间（列表显示，编辑页面不展示）
  }

  // 广告层级列表响应
  interface AdLevelListResult {
    code: number;
    msg: string;
    data: Array<AdLevel>;
  }

  // 广告层级详情响应
  interface AdLevelInfoResult {
    code: number;
    msg: string;
    data: AdLevel;
  }
}

