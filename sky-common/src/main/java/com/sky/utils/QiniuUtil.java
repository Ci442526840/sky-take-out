package com.sky.utils;

import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
import com.qiniu.util.Auth;
import com.sky.properties.QiniuProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 七牛云文件上传工具类
 */
@Component
@Slf4j
public class QiniuUtil {

    private final Auth auth;
    private final UploadManager uploadManager;
    private final String bucket;
    private final String domain;

    public QiniuUtil(QiniuProperties properties) {
        this.auth = Auth.create(properties.getAccessKey(), properties.getSecretKey());
        this.uploadManager = new UploadManager(Configuration.create());
        this.bucket = properties.getBucket();
        this.domain = properties.getDomain() == null ? "" : properties.getDomain().replaceAll("/+$", "");
    }

    /**
     * 文件上传
     *
     * @param bytes      文件字节数组
     * @param objectName 保存到七牛云的文件名
     * @return 文件外链地址
     */
    public String upload(byte[] bytes, String objectName) {
        try {
            String upToken = auth.uploadToken(bucket, objectName);
            Response response = uploadManager.put(bytes, objectName, upToken);
            if (!response.isOK()) {
                throw new RuntimeException(response.bodyString());
            }
            DefaultPutRet putRet = response.jsonToObject(DefaultPutRet.class);
            String url = domain + "/" + putRet.key;
            log.info("文件上传到七牛云: {}", url);
            return url;
        } catch (Exception e) {
            log.error("七牛云文件上传失败", e);
            throw new RuntimeException("七牛云文件上传失败", e);
        }
    }
}
