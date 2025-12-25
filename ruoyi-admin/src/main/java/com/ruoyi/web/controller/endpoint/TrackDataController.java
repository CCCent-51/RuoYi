package com.ruoyi.web.controller.endpoint;

import com.ruoyi.common.core.domain.PageResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;
import com.ruoyi.system.service.ITrackDataService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/track")
public class TrackDataController {

    @Resource
    private ITrackDataService trackDataService;

    /**
     * 分页查询追踪数据
     */
    @PostMapping("/page")
    public R<PageResult<TrackDataDTO>> pageQuery(@RequestBody TrackQueryDTO query) {
        PageResult<TrackDataDTO> result = trackDataService.pageQuery(query);
        return R.ok(result);
    }

    /**
     * 批量删除数据（按sessionId）
     */
    @PostMapping("/delete")
    public R<Void> deleteData(@RequestBody List<String> sessionIds) {
        trackDataService.deleteByIds(sessionIds);
        return R.ok();
    }

    /**
     * 清空所有数据
     */
    @PostMapping("/clearAll")
    public R<Void> clearAll() {
        trackDataService.clearAll();
        return R.ok();
    }

    /**
     * 导出数据
     */
    @PostMapping("/export")
    public void exportData(@RequestBody TrackQueryDTO query, javax.servlet.http.HttpServletResponse response) {
        // 实现导出逻辑（参考之前的示例，基于query查询数据后导出为Excel）
    }
}
