export enum AdMatchStrategyFieldNameEnum {
    CHANNEL_ID = 'channel_id',
    APP_BUNDLE = 'app_bundle',
    LINK_ID = 'link_id',
  }
  
  export const AdMatchStrategyFieldNameLabelMap: Record<string, string> = {
    [AdMatchStrategyFieldNameEnum.CHANNEL_ID]: '渠道ID',
    [AdMatchStrategyFieldNameEnum.APP_BUNDLE]: '包名',
    [AdMatchStrategyFieldNameEnum.LINK_ID]: '链接ID',
  };
  
  export enum AdMatchStrategyMatchTypeEnum {
    IN = 'in',
  }
  
  export const AdMatchStrategyMatchTypeLabelMap: Record<string, string> = {
    [AdMatchStrategyMatchTypeEnum.IN]: '是其中一个',
  };
  