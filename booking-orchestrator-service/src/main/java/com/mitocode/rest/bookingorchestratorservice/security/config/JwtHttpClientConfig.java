package com.mitocode.rest.bookingorchestratorservice.security.config;

import com.mitocode.rest.bookingorchestratorservice.security.common.JwtPropagationInterceptor;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
@Profile("jwt | keycloak")
public class JwtHttpClientConfig {

    @Bean
    public BeanPostProcessor jwtInterceptorRegister(JwtPropagationInterceptor interceptor) {
        return new BeanPostProcessor() {
            @Override
            public @Nullable Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                // Añadir solo al builder load-balanced que usan los clientes del orquestador.
                if (bean instanceof RestClient.Builder builder && "loadBalancedRestClientBuilder".equals(beanName)) {
                    builder.requestInterceptor(interceptor);
                }
                return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
            }
        };
    }
}
