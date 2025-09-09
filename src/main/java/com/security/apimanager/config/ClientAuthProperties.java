package com.security.apimanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Configuration
@Getter
@Setter
@ConfigurationProperties(prefix = "security.oauth2.client")
public class ClientAuthProperties {

    private String id;
    private String secret;
    private List<String> scopes;

}
