/**
 * 素材配置类型定义
 */

declare namespace API {
  // 素材配置
  interface MaterialConfig {
    configId?: number;
    packageType?: string; // 1=应用，9=其他
    packageName?: string;
    manufacturer?: number;
    channel?: string;
    status?: string;
    delFlag?: string;
    createBy?: string;
    createTime?: string;
    updateBy?: string;
    updateTime?: string;
    remark?: string;
    // 关联的素材列表（查询详情时返回）
    backgroundMaterials?: MaterialPool[];
    popupMaterials?: MaterialPool[];
  }

  // 素材配置列表响应
  interface MaterialConfigPageResult {
    code: number;
    msg: string;
    total: number;
    rows: Array<MaterialConfig>;
  }

  // 素材配置详情响应
  interface MaterialConfigInfoResult {
    code: number;
    msg: string;
    data: MaterialConfig;
  }

  // 素材配置关联
  interface MaterialConfigRelation {
    relationId?: number;
    configId?: number;
    materialId?: number;
    relationType?: string; // 0=背景，1=弹窗
    sortOrder?: number;
    createBy?: string;
    createTime?: string;
  }
}

