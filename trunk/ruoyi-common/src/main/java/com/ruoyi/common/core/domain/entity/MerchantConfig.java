package com.ruoyi.common.core.domain.entity;

import com.ruoyi.common.core.domain.BaseEntity;

public class MerchantConfig extends BaseEntity {
  private Long id;
  private String name;
  private String domainName;
  private String dbName;
  private String dbHost;
  private String dbPort;
  private String dbUser;
  private String dbPwd;
  private String redisHost;
  private String redisPort;
  private String redisPwd;
  private int redisDbIndex;
  private String remark;
  private String createDbStatus;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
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

  public int getRedisDbIndex() {
    return redisDbIndex;
  }

  public void setRedisDbIndex(int redisDbIndex) {
    this.redisDbIndex = redisDbIndex;
  }

  public String getCreateDbStatus() {
    return createDbStatus;
  }

  public void setCreateDbStatus(String createDbStatus) {
    this.createDbStatus = createDbStatus;
  }

  public String getRemark() {
    return remark;
  }
  public void setRemark(String remark) {
    this.remark = remark;
  }

}
