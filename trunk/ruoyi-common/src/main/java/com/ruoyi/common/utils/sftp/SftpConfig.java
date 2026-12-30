package com.ruoyi.common.utils.sftp;

import lombok.Data;

@Data
public class SftpConfig {

    /** 密钥地址 */
    private String privateKeyPath;
    /** 口令 */
    private String passphrase;

    private String ip;

    private Integer port;

    private String username;

    private String pwd;

    /**本地路径*/
    private String path;

    /**sftp路径*/
    private String baseDir;






}
