package com.markerhub.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 跨域白名单配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "markerhub.cors")
public class CorsProperties {

    private List<String> allowedOrigins = new ArrayList<>();

    public boolean isAllowedOrigin(String origin) {
        return origin != null && allowedOrigins.contains(origin);
    }
}
