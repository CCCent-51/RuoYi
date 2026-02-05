package com.ruoyi.common.utils.oss;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.PutObjectRequest;
import com.ruoyi.common.config.OssProperties;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * OSS 上传/删除/获取URL 工具服务
 */
@Service
public class OssService {

    private static final Logger log = LoggerFactory.getLogger(OssService.class);

    private final OSS ossClient;
    private final OssProperties props;

    public OssService(OSS ossClient, OssProperties props) {
        this.ossClient = ossClient;
        this.props = props;
    }

    /**
     * 上传文件，返回 objectKey
     */
    public String upload(MultipartFile file, String dir) throws IOException {
        String original = file.getOriginalFilename();
        String ext = FilenameUtils.getExtension(original);
        String objectKey = buildKey(dir, ext);
        try (InputStream in = file.getInputStream()) {
            PutObjectRequest req = new PutObjectRequest(props.getBucketName(), objectKey, in);
            ossClient.putObject(req);
            // 如需修改 ACL 可使用 ossClient.setObjectAcl(...)
            log.info("OssService.upload# 上传素材成功，objectKey:{}，original:{}", objectKey, original);
            return objectKey;
        }
    }

    public void delete(String objectKey) {
        ossClient.deleteObject(props.getBucketName(), objectKey);
    }

    /**
     * 获取公共访问 URL
     */
    public String getUrl(String objectKey) {
        if (props.getPublicDomain() != null && !props.getPublicDomain().isEmpty()) {
            return props.getPublicDomain().replaceAll("/$", "") + "/" + objectKey;
        }
        return String.format("https://%s.%s/%s", props.getBucketName(), props.getEndpoint().replaceFirst("https?://", ""), objectKey);
    }

    private String buildKey(String dir, String ext) {
        StringBuilder sb = new StringBuilder();
        if (dir != null && !dir.isEmpty()) {
            sb.append(dir.endsWith("/") ? dir : dir + "/");
        }
        sb.append(UUID.randomUUID());
        if (ext != null && !ext.isEmpty()) {
            sb.append('.').append(ext);
        }
        return sb.toString();
    }
}

