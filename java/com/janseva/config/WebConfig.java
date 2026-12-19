package com.janseva.config;

import com.janseva.security.AuthorizationInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthorizationInterceptor authorizationInterceptor;

    public WebConfig(AuthorizationInterceptor authorizationInterceptor) {
        this.authorizationInterceptor = authorizationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authorizationInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/resources/**",
                        "/error",
                        "/favicon.ico",
                        "/login",
                        "/LoginServlet",
                        "/register",
                        "/RegisterServlet",
                        "/otp",
                        "/otp/**",
                        "/VerifyOTPServlet",
                        "/admin/login",
                        "/AdminLoginServlet",
                        "/fps/login",
                        "/fpsLoginServlet",
                        "/delivery/login",
                        "/deliveryLoginServlet",
                        "/logout");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/", "classpath:/static/");
    }
}
