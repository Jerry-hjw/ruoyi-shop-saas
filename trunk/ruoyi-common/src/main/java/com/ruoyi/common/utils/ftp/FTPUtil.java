package com.ruoyi.common.utils.ftp;


import cn.hutool.extra.ftp.FtpMode;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.net.ftp.FTPClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.SocketException;

public class FTPUtil {

    private static Logger logger = LoggerFactory.getLogger(FTPUtil.class);

    /**
     * 获取FTPClient对象(连接ftp)
     * @param ftpHost FTP主机服务器
     * @param ftpPassword FTP 登录密码
     * @param ftpUserName FTP登录用户名
     * @param ftpPort FTP端口 默认为21
     * @return
     */
    public static FTPClient getFTPClient(String ftpHost, int ftpPort,
                                         String ftpUserName, String ftpPassword, FtpMode mode) {
        FTPClient ftpClient = null;
        try {
            ftpClient = new FTPClient();
            ftpClient.connect(ftpHost, ftpPort);// 连接FTP服务器
            ftpClient.login(ftpUserName, ftpPassword);// 登陆FTP服务器
            if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
                logger.info("未连接到FTP,用户名或密码错误!");
                ftpClient.disconnect();
            } else {
                if (mode != null) {
                    switch(mode) {
                        case Active:
                            ftpClient.enterLocalActiveMode();
                            break;
                        case Passive:
                            ftpClient.enterLocalPassiveMode();
                    }
                }
                logger.info("FTP连接成功!");
            }
        } catch (SocketException e) {
            e.printStackTrace();
            logger.info("FTP的IP地址可能错误，请正确配置。");
        } catch (IOException e) {
            e.printStackTrace();
            logger.info("FTP的端口错误,请正确配置。");
        }
        return ftpClient;
    }

    /**
     *
     * ftp下载文件
     * @param remotePath
     * @param fileName
     * @param localPath
     * @return
     */
    public static boolean downFile(String ftpHost,int ftpPort,
                                   String ftpUserName, String ftpPassword,
                                   String remotePath,String fileName,String localPath, FtpMode mode) {
        boolean success = false;
        FTPClient ftpClient = getFTPClient(ftpHost, ftpPort, ftpUserName, ftpPassword,mode);
        try {
            ftpClient.changeWorkingDirectory(remotePath);//转移到FTP服务器目录
            FTPFile[] fs = ftpClient.listFiles();
            for(FTPFile ff:fs){
                if(ff.getName().equals(fileName)){
                    File localFile = new File(localPath + ff.getName());
                    if (!localFile.getParentFile().exists()) {
                        localFile.getParentFile().mkdirs();
                    }
                    OutputStream is = new FileOutputStream(localFile);
                    ftpClient.retrieveFile(ff.getName(), is);
                    is.close();
                }
            }
            ftpClient.logout();
            success = true;
        } catch (IOException e) {
            logger.info("FTP下载失败");
            e.printStackTrace();
        } finally {
            if (ftpClient.isConnected()) {
                try {
                    ftpClient.disconnect();
                } catch (IOException ioe) {
                    logger.info("FTP不能正常关闭");
                }
            }
        }
        logger.info("FTP下载成功");
        return success;
    }
}
