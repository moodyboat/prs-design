package com.gdgp.metric.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 加密配置类
 * <p>
 * 从application.yml中读取加密配置，避免硬编码
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Component
@ConfigurationProperties(prefix = "encryption")
public class EncryptionConfig {

    /**
     * AES加密密钥（32字节）
     * 建议从环境变量读取：${ENC_AES_KEY}
     */
    private String key;

    /**
     * AES加密IV（16字节）
     * 建议从环境变量读取：${ENC_AES_IV}
     */
    private String iv;

    // ===== Getters and Setters =====

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }
}
