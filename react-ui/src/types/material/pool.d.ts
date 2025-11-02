/**
 * 素材池类型定义
 */

declare namespace API {
  // 素材池
  interface MaterialPool {
    materialId?: number;
    title?: string;
    materialType?: string; // 0=背景，1=弹窗
    materialUrl?: string;
    fileSize?: number;
    fileExt?: string;
    status?: string; // 0=正常，1=停用
    delFlag?: string;
    createBy?: string;
    createTime?: string;
    updateBy?: string;
    updateTime?: string;
    remark?: string;
  }

  // 素材池列表响应
  interface MaterialPoolPageResult {
    code: number;
    msg: string;
    total: number;
    rows: Array<MaterialPool>;
  }

  // 素材池详情响应
  interface MaterialPoolInfoResult {
    code: number;
    msg: string;
    data: MaterialPool;
  }
}

