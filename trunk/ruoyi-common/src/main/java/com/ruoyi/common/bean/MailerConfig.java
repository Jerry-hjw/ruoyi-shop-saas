package com.ruoyi.common.bean;

public class MailerConfig {
    /**
     * 邮件服务器地址
     */
    protected String server;

    /**
     * 邮件服务器端口
     */
    protected int port;

    /**
     * 用户名
     */
    protected String username;

    /**
     * 密码
     */
    protected String password;

    /**
     * 发送者姓名
     */
    protected String fromName;

    /**
     * 是否启用tls
     */
    protected boolean tlsEnble;

    /**
     * 是否启用ssl
     */
    protected boolean sslEnable;

    public MailerConfig(String server, int port, String username, String password) {
        super();
        this.server = server;
        this.port = port;
        this.username = username;
        this.password = password;
    }

    public String getServer() {
        return server;
    }

    public void setServer(String server) {
        this.server = server;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFromName() {
        return fromName;
    }

    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    public boolean isTlsEnble() {
        return tlsEnble;
    }

    public void setTlsEnble(boolean tlsEnble) {
        this.tlsEnble = tlsEnble;
    }

    public boolean isSslEnable() {
        return sslEnable;
    }

    public void setSslEnable(boolean sslEnable) {
        this.sslEnable = sslEnable;
    }
}
