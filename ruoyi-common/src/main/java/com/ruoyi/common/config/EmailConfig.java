package com.ruoyi.common.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Data
@Component
public class EmailConfig {

    private static String server;
    private static Integer port;
    private static String username;
    private static String password;
    private static String fromName;
    private static String tlsEnble;
    private static String sslEnable;

    @Value("${mail.server}")
    private String serverYml;

    @Value("${mail.port}")
    private Integer portYml;

    @Value("${mail.username}")
    private String usernameYml;

    @Value("${mail.password}")
    private String passwordYml;

    @Value("${mail.from}")
    private String fromNameYml;

    @Value("${mail.smtp.starttls.enable}")
    private String tlsEnbleYml;

    @Value("${mail.smtp.ssl.enable}")
    private String sslEnableYml;


    @PostConstruct
    public void setSever(){
        server = this.serverYml;
    }

    public static String getSever(){
        return server;
    }

    @PostConstruct
    public void setPort() {
        port = this.portYml;
    }

    public static Integer getPort() {
        return port;
    }

    @PostConstruct
    public void setUsername() {
        username = this.usernameYml;
    }

    public static String getUsername() {
        return username;
    }

    @PostConstruct
    public void setPassword() {
        password = this.passwordYml;
    }

    public static String getPassword() {
        return password;
    }

    @PostConstruct
    public void setFromName() {
        fromName = this.fromNameYml;
    }

    public static String getFromName() {
        return fromName;
    }

    @PostConstruct
    public void setTlsEnble() {
        tlsEnble = this.tlsEnbleYml;
    }

    public static String getTlsEnble() {
        return tlsEnble;
    }

    @PostConstruct
    public void setSsLEnable() {
        sslEnable = this.sslEnableYml;
    }

    public static String getSslEnable() {
        return sslEnable;
    }
}
