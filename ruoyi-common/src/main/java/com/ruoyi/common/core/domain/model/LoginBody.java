package com.ruoyi.common.core.domain.model;

/**
 * 用户登录对象
 *
 * @author ruoyi
 */
public class LoginBody {
    /**
     * 用户名
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 验证码
     */
    private String code;

    /**
     * 唯一标识
     */
    private String uuid = "";

    private Boolean isBackupLogin;

    private String domainName;
    private String dbName;
    private String dbHost;
    private String dbPort;
    private String dbUser;
    private String dbPwd;
    private String redisHost;
    private String redisPort;
    private String redisPwd;
    private String redisDbIndex;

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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public Boolean getBackupLogin() {
        return isBackupLogin;
    }

    public void setBackupLogin(Boolean backupLogin) {
        isBackupLogin = backupLogin;
    }

  public String getDomainName() {
    return domainName;
  }

  public void setDomainName(String domainName) {
    this.domainName = domainName;
  }

  public String getDbName() {
    return dbName;
  }

  public void setDbName(String dbName) {
    this.dbName = dbName;
  }

  public String getDbHost() {
    return dbHost;
  }

  public void setDbHost(String dbHost) {
    this.dbHost = dbHost;
  }

  public String getDbPort() {
    return dbPort;
  }

  public void setDbPort(String dbPort) {
    this.dbPort = dbPort;
  }

  public String getDbUser() {
    return dbUser;
  }

  public void setDbUser(String dbUser) {
    this.dbUser = dbUser;
  }

  public String getDbPwd() {
    return dbPwd;
  }

  public void setDbPwd(String dbPwd) {
    this.dbPwd = dbPwd;
  }

  public String getRedisHost() {
    return redisHost;
  }

  public void setRedisHost(String redisHost) {
    this.redisHost = redisHost;
  }

  public String getRedisPort() {
    return redisPort;
  }

  public void setRedisPort(String redisPort) {
    this.redisPort = redisPort;
  }

  public String getRedisPwd() {
    return redisPwd;
  }

  public void setRedisPwd(String redisPwd) {
    this.redisPwd = redisPwd;
  }

  public String getRedisDbIndex() {
    return redisDbIndex;
  }

  public void setRedisDbIndex(String redisDbIndex) {
    this.redisDbIndex = redisDbIndex;
  }
}
