package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;

import java.util.List;

public interface ITrackDataService {
    PageResult<TrackDataDTO> pageQuery(TrackQueryDTO query);

    void deleteByIds(List<String> sessionIds);

    void clearAll();
}
