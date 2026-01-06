package com.ruoyi.web;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import java.io.InputStream;

@Component
public class CaptchaResourceChecker implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        System.out.println("========== [AJ-Captcha 路径资源自检] ==========");
        
        // 1. 测试单张图片读取
        String testPath = "images/jigsaw/original/bg1.png";
        InputStream is = getClass().getClassLoader().getResourceAsStream(testPath);
        
        if (is != null) {
            System.out.println("✅ 成功：找到单张图片 -> " + testPath);
            is.close();
        } else {
            System.err.println("❌ 失败：无法读取图片，请检查 target/classes 目录下是否存在 -> " + testPath);
        }
        String slidePath = "images/jigsaw/slidingBlock/1.png"; // 检查第一张滑块模板
        InputStream isSlide = getClass().getClassLoader().getResourceAsStream(slidePath);
        if (isSlide != null) {
            System.out.println("✅ 成功：找到滑块模板 -> " + slidePath);
            isSlide.close();
        } else {
            System.err.println("❌ 失败：未找到滑块模板图，请检查 images/jigsaw/slidingBlock 目录下是否有 1.png");
        }

        // 2. 扫描文件夹下的所有图片
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath*:images/jigsaw/original/*.png");
            System.out.println("📊 统计：在 original 目录下找到 " + resources.length + " 张图片");
            
            if (resources.length == 0) {
                System.err.println("⚠️ 警告：original 目录下没有任何 .png 图片，请检查文件名后缀是否为小写！");
            }
        } catch (Exception e) {
            System.err.println("❌ 扫描过程出错：" + e.getMessage());
        }
        
        System.out.println("===============================================");
    }
}