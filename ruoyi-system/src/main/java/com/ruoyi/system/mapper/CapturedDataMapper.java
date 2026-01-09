package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.vo.CapturedDataVO;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface CapturedDataMapper {
    List<CapturedDataVO> selectCapturedList(@Param("assetId") Integer assetId, @Param("account") String account);
    
    String selectPayloadById(Integer id);
    
    CapturedDataVO selectDetailById(Integer id);
    
    int updateReadStatus(Integer id);
    
    int deleteBatch(Integer[] ids);

    List<Map<String,String>> selectCountByMarketStatus();
}