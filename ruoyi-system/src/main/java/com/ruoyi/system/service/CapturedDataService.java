package com.ruoyi.system.service;

import java.util.Map;

public interface CapturedDataService {
    Map<String, Object> selectPageList(int page, int size, Integer assetId, String account);
    Object selectById(Integer id);
    boolean updateReadStatus(Integer id);
    boolean deleteBatch(Integer[] ids);
}