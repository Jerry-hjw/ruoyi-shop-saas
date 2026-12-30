package com.ruoyi.quartz.task;

import cn.hutool.extra.ftp.FtpMode;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.constant.SystemConfigTypeConstant;
import com.ruoyi.common.utils.ftp.FTPUtil;
import com.ruoyi.system.service.ISysConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("FTPTask")
public class FTPTask {

    private static Logger log = LoggerFactory.getLogger(SFTPTask.class);

   /* @Autowired
    private IAnalyseMarketDATAXmlService iAnalyseMarketDATAXmlService;*/

    @Autowired
    private ISysConfigService iSysConfigService;

    public void ftpDownload() {
        log.info("====================ftpDownload begin==========================");
        String ftpConfigIp = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_IP);
        String ftpConfigPort = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_PORT);
        String ftpConfigUser = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_USER);
        String ftpConfigPassword = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_PASSWORD);
        String ftpConfigBaseDir = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_DOWNLOAD_PATH);
//        String ftpConfigPath = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_LOCAL_PATH);
        String ftpConfigPath = Constants.MARKET_XML;

        //远程目录
        String baseDir = ftpConfigBaseDir;
        //本地目录
        String path = ftpConfigPath;
        String activityZhFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_ACTIVITY_ZH);
        String activityEnFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_ACTIVITY_EN);
        String activityPtFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_ACTIVITY_PT);
        String streetZhFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_STREET_ZH);
        String streetEnFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_STREET_EN);
        String streetPtFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_STREET_PT);
        String foodZhFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_FOOD_ZH);
        String foodEnFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_FOOD_EN);
        String foodPtFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_FOOD_PT);
        String gateZhFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_GATE_ZH);
        String gateEnFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_GATE_EN);
        String gatePtFile = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_GATE_PT);
        String activityZhPath = path + activityZhFile;
        String activityEnPath = path + activityEnFile;
        String activityPtPath = path + activityPtFile;
        String streetZhPath = path + streetZhFile;
        String streetEnPath = path + streetEnFile;
        String streetPtPath = path + streetPtFile;
        String foodZhPath = path + foodZhFile;
        String foodEnPath = path + foodEnFile;
        String foodPtPath = path + foodPtFile;
        String gateZhPath = path + gateZhFile;
        String gateEnPath = path + gateEnFile;
        String gatePtPath = path + gatePtFile;

        // 从ftp下载xml文件到本地
        log.info("====================Ftp Downloading==========================");
        String mode = iSysConfigService.selectConfigByKey("ftp.server.mode");
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,activityZhFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,activityEnFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,activityPtFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,streetZhFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,streetEnFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,streetPtFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,foodZhFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,foodEnFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,foodPtFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,gateZhFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,gateEnFile,path, FtpMode.valueOf(mode));
        FTPUtil.downFile(ftpConfigIp,Integer.parseInt(ftpConfigPort),ftpConfigUser,ftpConfigPassword,ftpConfigBaseDir,gatePtFile,path, FtpMode.valueOf(mode));
        log.info("====================Ftp Downloaded==========================");
        // 解析xml文件
       /* iAnalyseMarketDATAXmlService.getMarketDataToDB(streetZhPath, streetEnPath, streetPtPath,
                activityZhPath, activityEnPath, activityPtPath,
                foodZhPath, foodEnPath, foodPtPath,
                gateZhPath, gateEnPath, gatePtPath);*/
        log.info("====================Completed==========================");
    }

}
