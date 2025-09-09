package com.security.apimanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Configuration
@Getter
@Setter
@ConfigurationProperties(prefix = "security.pkce")
public class PkceClientProperties {

    private String clientid;
    private String urlcallback;

}
