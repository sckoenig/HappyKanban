package com.happykanbangroup.happykanban.config;

import com.happykanbangroup.happykanban.userdata.logic.api.WebSocketAuthenticatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.security.access.expression.SecurityExpressionHandler;
import org.springframework.security.config.annotation.web.messaging.MessageSecurityMetadataSourceRegistry;
import org.springframework.security.config.annotation.web.socket.AbstractSecurityWebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;


/**
 * The configuration of the websocket
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig extends AbstractSecurityWebSocketMessageBrokerConfigurer implements WebSocketMessageBrokerConfigurer {

    private final WebSocketAuthenticatorService webSocketAuthenticatorService;
    private final AllowOwnIDMessageSecurityExpressionHandler allowOwnIDMessageSecurityExpressionHandler;

    @Autowired
    public WebSocketConfig(WebSocketAuthenticatorService webSocketAuthenticatorService, AllowOwnIDMessageSecurityExpressionHandler allowOwnIDMessageSecurityExpressionHandler) {
        this.webSocketAuthenticatorService = webSocketAuthenticatorService;
        this.allowOwnIDMessageSecurityExpressionHandler = allowOwnIDMessageSecurityExpressionHandler;
    }

    @Value("${app.webUrl}")
    private String webUrl;


    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // /topic is the default data broker and /queue is the broker used to send responses to a single session
        config.enableSimpleBroker("/topic", "/queue");
        // the prefix of every message send to this server
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // the connection of the websocket has to be started with /websocket
        registry.addEndpoint("/websocket").setAllowedOrigins(webUrl).withSockJS();
    }

    @Override
    protected void configureInbound(MessageSecurityMetadataSourceRegistry messages) {
        // since "non authenticated" session are authenticated as user with no special rights,
        // we need to check for the authority instead
        String userAuthority = webSocketAuthenticatorService.defaultAuthority().getAuthority();
        messages.nullDestMatcher().permitAll()
                .simpDestMatchers("/app/register").permitAll()
                .simpDestMatchers("/app/resetPassword/**").permitAll()
                .simpDestMatchers("/app/forgotPassword").permitAll()
                .simpDestMatchers("/app/**").hasAuthority(userAuthority)
                //since /user/queue/ only sends responses to individual sessions,
                // this destination does not need an authentication to be subscribed to
                .simpSubscribeDestMatchers("/user/queue/**").permitAll()
                .simpSubscribeDestMatchers("/topic/privateForUser/**").access("hasAuthorityUserAndIswOwn(\"/topic/privateForUser/\")")
                .simpSubscribeDestMatchers("/topic/privateForBoard/**").access("hasAuthorityUserHasAccessToBoard(\"/topic/privateForBoard/\")")
                .simpSubscribeDestMatchers("/user/**", "/topic/*").hasAuthority(userAuthority)
                .anyMessage().denyAll();
    }

    @Bean
    public SecurityExpressionHandler<Message<Object>> messageSecurityExpressionHandler() {
        return allowOwnIDMessageSecurityExpressionHandler;
    }

    @Override
    protected boolean sameOriginDisabled() {
        return true;
    }

    private static final int KB_SIZE_LIMIT = 50_00;

    @Override
    public void configureWebSocketTransport(WebSocketTransportRegistration registry) {
        registry.setMessageSizeLimit(KB_SIZE_LIMIT * 1024);
        registry.setSendBufferSizeLimit(KB_SIZE_LIMIT * 1024);
        registry.setSendTimeLimit(KB_SIZE_LIMIT * 1024);
    }

    @Bean()
    @Profile("live")
    public ServletServerContainerFactoryBean createServletServerContainerFactoryBean() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxTextMessageBufferSize(KB_SIZE_LIMIT * 1024);
        container.setMaxSessionIdleTimeout(KB_SIZE_LIMIT * 1024L);
        container.setAsyncSendTimeout(KB_SIZE_LIMIT * 1024L);
        container.setMaxBinaryMessageBufferSize(KB_SIZE_LIMIT * 1024);
        return container;
    }
}
