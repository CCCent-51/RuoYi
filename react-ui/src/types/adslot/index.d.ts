/**
 * 广告位类型定义
 */

declare namespace API {
  // 广告位
  interface AdSlot {
    id?: number; // 主键ID（自增，编辑时不可修改）
    slotId?: number; // 广告位ID（业务标识，唯一键）
    slotName?: string; // 广告位名称
    adType?: string; // B:Banner，N:信息流广告，S:开屏广告，R:激励视频广告，I:插屏广告，M:互推盒子广告
    status?: string; // 0=启用，1=未启用
    priceMode?: string; // M=托管(底价), B=bidding
    floorPrice?: number; // 广告位底价（元，保留2位小数）
    remark?: string; // 备注
    delFlag?: string; // 删除标志
    createBy?: string; // 创建人（列表显示，编辑页面不展示）
    createTime?: string; // 创建时间（列表显示，编辑页面不展示）
    updateBy?: string; // 修改人（列表显示，编辑页面不展示）
    updateTime?: string; // 更新时间（列表显示，编辑页面不展示）
  }

  // 广告位列表响应
  interface AdSlotPageResult {
    code: number;
    msg: string;
    total: number;
    rows: Array<AdSlot>;
  }

  // 广告位详情响应
  interface AdSlotInfoResult {
    code: number;
    msg: string;
    data: AdSlot;
  }
}

