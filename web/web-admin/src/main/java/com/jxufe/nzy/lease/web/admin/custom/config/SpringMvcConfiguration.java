package com.jxufe.nzy.lease.web.admin.custom.config;

import com.jxufe.nzy.lease.web.admin.custom.converter.StringToBaseEnumConverterFactory;
import com.jxufe.nzy.lease.web.admin.custom.interceptor.AuthenticationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SpringMvcConfiguration implements WebMvcConfigurer {
    private StringToBaseEnumConverterFactory stringToBaseEnumConverterFactory;

    private AuthenticationInterceptor authenticationInterceptor;

    @Autowired
    public void setStringToBaseEnumConverterFactory(StringToBaseEnumConverterFactory stringToBaseEnumConverterFactory) {
        this.stringToBaseEnumConverterFactory = stringToBaseEnumConverterFactory;
    }

    @Autowired
    public void setAuthenticationInterceptor(AuthenticationInterceptor authenticationInterceptor) {
        this.authenticationInterceptor = authenticationInterceptor;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(this.stringToBaseEnumConverterFactory);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this.authenticationInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login/**");
    }
}
