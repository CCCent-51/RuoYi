package com.ruoyi.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import java.io.InputStream;

@Slf4j
@Component
public class CaptchaResourceChecker implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        log.info("========== [AJ-Captcha 路径资源自检] ==========");
        
        // 1. 测试单张图片读取
        String testPath = "images/jigsaw/original/bg1.png";
        InputStream is = getClass().getClassLoader().getResourceAsStream(testPath);
        
        if (is != null) {
            log.info("✅ 成功：找到单张图片 -> {}", testPath);
            is.close();
        } else {
            log.error("❌ 失败：无法读取图片，请检查 target/classes 目录下是否存在 -> {}", testPath);
        }
        String slidePath = "images/jigsaw/slidingBlock/1.png"; // 检查第一张滑块模板
        InputStream isSlide = getClass().getClassLoader().getResourceAsStream(slidePath);
        if (isSlide != null) {
            isSlide.close();
        } else {
            log.error("❌ 失败：未找到滑块模板图，请检查 images/jigsaw/slidingBlock 目录下是否有 1.png");
        }

        // 2. 扫描文件夹下的所有图片
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath*:images/jigsaw/original/*.png");
            log.info("\uD83D\uDCCA 统计：在 original 目录下找到 {} 张图片", resources.length);
            
            if (resources.length == 0) {
                log.error("⚠️ 警告：original 目录下没有任何 .png 图片，请检查文件名后缀是否为小写！");
            }
        } catch (Exception e) {
            log.error("❌ 扫描过程出错：{}", e.getMessage());
        }
        
        log.info("===============================================");
    }
}