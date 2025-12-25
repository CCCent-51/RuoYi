package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface TrackDataMapper {
    /**
     * 分页查询追踪数据（关联4张表）
     */
    List<TrackDataDTO> queryTrackData(@Param("query") TrackQueryDTO query);

    /**
     * 查询总条数（用于分页）
     */
    Long countTrackData(@Param("query") TrackQueryDTO query);

    void deleteAllUserSession();

    void deleteUserSessionByIds(List<String> sessionIds);
}
