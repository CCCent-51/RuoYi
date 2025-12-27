package com.ruoyi.web.controller.hai;

import com.ruoyi.common.utils.Result;
import com.ruoyi.common.annotation.OperLog;
import com.ruoyi.system.domain.Fish;
import com.ruoyi.system.service.FishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/sub")
public class FishController {


    @Autowired
    private FishService fishService;

    @PostMapping(value = "/spInfo",consumes = MediaType.APPLICATION_JSON_VALUE)
    @OperLog(value = "保存/更新提交信息")
    public Result<?> spInfo(@RequestBody Fish fish, HttpServletRequest request) {
        return fishService.saveUpdateInfo(fish);
    }

    @GetMapping("/list")
    public Result<?> list(Fish fish,HttpServletRequest request) {
        return fishService.listFish(fish);
    }
}
