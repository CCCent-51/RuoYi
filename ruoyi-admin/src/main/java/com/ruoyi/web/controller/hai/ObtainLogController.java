package com.ruoyi.web.controller.hai;

import com.ruoyi.system.service.HaiLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/info")
public class ObtainLogController {

    @Autowired
    private HaiLogService haiLogService;


}
