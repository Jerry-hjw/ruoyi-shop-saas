package com.ruoyi.pay.sdk.fas.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@PropertySource("classpath:/pay/fas/fas.properties")
@Configuration
@Data
public class FasConfig {

    @Value("${fas.merchant.number}")
    private String merchantNo;
    @Value("${fas.secret.key}")
    private String merchkey;
    @Value("${fas.verification.bank.url}")
    private String bankUrl;

    @Bean
    public FasConfig getFasConfig(){
        return new FasConfig();
    }
}
