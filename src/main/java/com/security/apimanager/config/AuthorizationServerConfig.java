package com.security.apimanager.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.proc.SecurityContext;
import com.security.apimanager.properties.ClientAuthProperties;
import com.security.apimanager.properties.PkceClientProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

import java.util.UUID;

@Configuration
public class AuthorizationServerConfig {

    private final PkceClientProperties pkceProps;
    private final ClientAuthProperties confidentialProps;
    private final PasswordEncoder passwordEncoder;

    public AuthorizationServerConfig(
            PkceClientProperties pkceProps,
            ClientAuthProperties confidentialProps,
            PasswordEncoder passwordEncoder) {
        this.pkceProps = pkceProps;
        this.confidentialProps = confidentialProps;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        // === Cliente PKCE (Angular) ===
        RegisteredClient angularPkce = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(pkceProps.getClientId())
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUris(uris -> uris.addAll(pkceProps.getRedirectUris()))
                .scopes(scopes -> scopes.addAll(pkceProps.getScopes()))
                .clientSettings(ClientSettings.builder().requireProofKey(true).build())
                .build();

        // === Cliente confidential (ej: Gateway/BFF) ===
        RegisteredClient confidential = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(confidentialProps.getClientId())
                .clientSecret(passwordEncoder.encode(confidentialProps.getClientSecret()))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .redirectUris(uris -> uris.addAll(confidentialProps.getRedirectUris()))
                .scopes(scopes -> scopes.addAll(confidentialProps.getScopes()))
                .build();

        return new InMemoryRegisteredClientRepository(angularPkce, confidential);
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .issuer("http://localhost:9090") // o carga desde properties si prefieres
                .build();
    }

    @Bean
    public com.nimbusds.jose.jwk.source.JWKSource<SecurityContext> jwkSource() throws Exception {
        RSAKey rsa = new RSAKeyGenerator(2048).keyID(UUID.randomUUID().toString()).generate();
        JWKSet jwkSet = new JWKSet(rsa);
        return (selector, ctx) -> selector.select(jwkSet);
    }
}
