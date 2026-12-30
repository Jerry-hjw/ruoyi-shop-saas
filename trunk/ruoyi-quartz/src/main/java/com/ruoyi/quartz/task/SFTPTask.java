package com.ruoyi.quartz.task;

import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.constant.SystemConfigTypeConstant;
import com.ruoyi.common.utils.sftp.SftpConfig;
import com.ruoyi.common.utils.sftp.SftpUtil;
import com.ruoyi.system.service.ISysConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 定时任务调度测试
 *
 * @author ruoyi
 */
@Component("SFTPTask")
public class SFTPTask {

    private static Logger LOGGER = LoggerFactory.getLogger(SFTPTask.class);

   /* @Autowired
    private IAnalyseMarketDATAXmlService iAnalyseMarketDATAXmlService;*/

    @Autowired
    private ISysConfigService iSysConfigService;

    public void download() {
        SftpConfig sftpConfig = new SftpConfig();
        String sftpConfigIp = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_IP);
        String sftpConfigPort = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_PORT);
        String sftpConfigUser = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_USER);
        String sftpConfigPassword = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_PASSWORD);
        String sftpConfigBaseDir = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_DOWNLOAD_PATH);
        String sftpConfigPath = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_LOCAL_PATH);
//        String sftpConfigPath = Constants.MARKET_XML;
        sftpConfig.setIp(sftpConfigIp);
        sftpConfig.setPort(Integer.valueOf(sftpConfigPort));
        sftpConfig.setUsername(sftpConfigUser);
        sftpConfig.setPwd(sftpConfigPassword);
        sftpConfig.setBaseDir(sftpConfigBaseDir);
        sftpConfig.setPath(sftpConfigPath);
        String baseDir = sftpConfig.getBaseDir();
        String path = sftpConfig.getPath();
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

        // 从sftp下载xml文件
        SftpUtil.down(sftpConfig, baseDir, activityZhFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, activityEnFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, activityPtFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, streetZhFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, streetEnFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, streetPtFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, foodZhFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, foodEnFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, foodPtFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, gateZhFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, gateEnFile, path, null);
        SftpUtil.down(sftpConfig, baseDir, gatePtFile, path, null);

        // 解析xml文件
        /*iAnalyseMarketDATAXmlService.getMarketDataToDB(streetZhPath, streetEnPath, streetPtPath,
                activityZhPath, activityEnPath, activityPtPath,
                foodZhPath, foodEnPath, foodPtPath,
                gateZhPath, gateEnPath, gatePtPath);*/
    }

    public void analysis() {
        String path = iSysConfigService.getByTypeKeyAndConfigKey(SystemConfigTypeConstant.EASYGO_FTP_CONFIG, SystemConfigConstant.FTP_SERVER_LOCAL_PATH);
//        String path = Constants.MARKET_XML;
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
        // 解析xml文件
        /*iAnalyseMarketDATAXmlService.getMarketDataToDB(streetZhPath, streetEnPath, streetPtPath,
                activityZhPath, activityEnPath, activityPtPath,
                foodZhPath, foodEnPath, foodPtPath,
                gateZhPath, gateEnPath, gatePtPath);*/

    }
}
