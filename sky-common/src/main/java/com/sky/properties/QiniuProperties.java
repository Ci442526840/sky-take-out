package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 七牛云存储配置
 */
@Component
@ConfigurationProperties(prefix = "sky.qiniu")
@Data
public class QiniuProperties {

    /**
     * 七牛云 AccessKey
     */
    private String accessKey;

    /**
     * 七牛云 SecretKey
     */
    private String secretKey;

    /**
     * 存储空间名称
     */
    private String bucket;

    /**
     * 外链域名，需带协议头，例如 https://xxx.clouddn.com
     */
    private String domain;

}
