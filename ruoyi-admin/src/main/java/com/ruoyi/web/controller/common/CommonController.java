package com.ruoyi.web.controller.common;

import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig; // 仅下载接口用
import com.ruoyi.common.utils.oss.OssService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUtils;

@RestController
@RequestMapping("/common")
public class CommonController {
    private static final Logger log = LoggerFactory.getLogger(CommonController.class);
    @Autowired private OssService ossService;
    private static final String DELIM = ",";

    // --------- 文件下载：保留原本本地/profile 逻辑 ----------
    @GetMapping("/download")
    public void fileDownload(String fileName, Boolean delete, HttpServletResponse response) {
        try {
            if (!FileUtils.checkAllowDownload(fileName)) {
                throw new Exception(StringUtils.format("文件名称({})非法，不允许下载。", fileName));
            }
            String realFileName = System.currentTimeMillis() + fileName.substring(fileName.indexOf("_") + 1);
            String filePath = RuoYiConfig.getDownloadPath() + fileName;
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, realFileName);
            FileUtils.writeBytes(filePath, response.getOutputStream());
            if (delete) { FileUtils.deleteFile(filePath);}        
        } catch (Exception e) { log.error("下载文件失败", e);} }

    // --------- 单文件上传 (OSS) ----------
    @PostMapping("/upload")
    public AjaxResult upload(MultipartFile file) {
        try {
            String objectKey = ossService.upload(file, "upload");
            String url = ossService.getUrl(objectKey);
            AjaxResult ok = AjaxResult.success();
            ok.put("url", url);
            ok.put("objectKey", objectKey);
            ok.put("fileSize", file.getSize());
            ok.put("originalFilename", file.getOriginalFilename());
            return ok;
        } catch (Exception e) { log.error("上传失败", e); return AjaxResult.error(e.getMessage()); }
    }

    // --------- 多文件上传 ----------
    @PostMapping("/uploads")
    public AjaxResult uploads(List<MultipartFile> files) {
        try {
            List<String> urls = new ArrayList<>();
            List<String> keys = new ArrayList<>();
            List<String> origins = new ArrayList<>();
            for (MultipartFile f: files) {
                String k = ossService.upload(f, "upload");
                keys.add(k);
                urls.add(ossService.getUrl(k));
                origins.add(f.getOriginalFilename());
            }
            AjaxResult ok = AjaxResult.success();
            ok.put("urls", StringUtils.join(urls, DELIM));
            ok.put("objectKeys", StringUtils.join(keys, DELIM));
            ok.put("originalFilenames", StringUtils.join(origins, DELIM));
            return ok;
        } catch (Exception e){ log.error("多文件上传失败", e); return AjaxResult.error(e.getMessage()); }
    }

    // --------- 本地资源下载 ----------
    @GetMapping("/download/resource")
    public void resource(String resource, HttpServletResponse response) {
        try {
            if (!FileUtils.checkAllowDownload(resource)) { throw new Exception("资源非法"); }
            String localPath = RuoYiConfig.getProfile();
            String downloadPath = localPath + FileUtils.stripPrefix(resource);
            String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, downloadName);
            FileUtils.writeBytes(downloadPath, response.getOutputStream());
        } catch (Exception e) { log.error("下载文件失败", e);} }
}
