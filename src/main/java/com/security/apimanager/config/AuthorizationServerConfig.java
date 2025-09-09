package com.security.apimanager.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;
import java.util.UUID;

@Configuration
public class AuthorizationServerConfig {
        @Value("${security.oauth2.client.id}")
        private String username;

        @Value("${security.oauth2.client.secret}")
        private String password;

        @Value("${security.pkce.urlcallback}")
        private String callBack;

        @Value("${security.pkce.clientid}")
        private String pkceClientId;

        @Bean
        public RegisteredClientRepository registeredClientRepository() {
                PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                RegisteredClient backendClient = RegisteredClient.withId(UUID.randomUUID().toString())
                                .clientId(username)
                                .clientSecret(passwordEncoder.encode(password))
                                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                                .scope("api.read")
                                .tokenSettings(TokenSettings.builder()
                                                .accessTokenTimeToLive(Duration.ofMinutes(30))
                                                .build())
                                .build();

                RegisteredClient spaClient = RegisteredClient.withId(UUID.randomUUID().toString())
                                .clientId(pkceClientId)
                                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                                .redirectUri(callBack)
                                .scope("openid")
                                .scope("profile")
                                .clientSettings(ClientSettings.builder()
                                                .requireAuthorizationConsent(false)
                                                .requireProofKey(true)
                                                .build())
                                .tokenSettings(TokenSettings.builder()
                                                .accessTokenTimeToLive(Duration.ofMinutes(30))
                                                .build())
                                .build();

                return new InMemoryRegisteredClientRepository(backendClient, spaClient);
        }

        @Bean
        public AuthorizationServerSettings authorizationServerSettings() {
                return AuthorizationServerSettings.builder().build();
        }
}
