package com.ruoyi.cms.util;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.extra.ftp.Ftp;
import cn.hutool.extra.ftp.FtpMode;
import com.ruoyi.cms.controller.CmsGetProfileController;
import com.ruoyi.common.utils.ftp.FTPTool;
import com.ruoyi.common.utils.ftp.FTPUtil;
import com.ruoyi.system.service.ISysConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;

@Component("ftpNewUtil")
public class FtpNewUtil {

    private static final Logger log = LoggerFactory.getLogger(FtpNewUtil.class);

    private static ISysConfigService sysConfigService;

    public static FTPTool getFtp(){
        String host = sysConfigService.selectConfigByKey("resourece.ftp.host");
        String port = sysConfigService.selectConfigByKey("resourece.ftp.port");
        String user = sysConfigService.selectConfigByKey("resourece.ftp.user");
        String password = sysConfigService.selectConfigByKey("resourece.ftp.password");
        String connectTimeout = sysConfigService.selectConfigByKey("resourece.ftp.connect.timeout");
        String dataTimeout = sysConfigService.selectConfigByKey("resourece.ftp.data.timeout");
        String mode = sysConfigService.selectConfigByKey("resourece.ftp.mode");
        log.info("====================Ftp host:"+host+" ==========================");
        log.info("====================Ftp port:"+port+" ==========================");
        log.info("====================Ftp user:"+user+" ==========================");
//        log.info("====================Ftp password:"+password+" ==========================");
        log.info("====================Ftp host:"+host+" ==========================");
        log.info("====================Ftp connectTimeout:"+connectTimeout+" ==========================");
        log.info("====================Ftp dataTimeout:"+dataTimeout+" ==========================");
        log.info("====================Ftp mode:"+mode+" ==========================");
        FTPTool ftp = new FTPTool(host,Integer.parseInt(port),user,password, CharsetUtil.CHARSET_UTF_8, FtpMode.valueOf(mode),Integer.parseInt(connectTimeout),Integer.parseInt(dataTimeout));
        return ftp;
    }

    public static ISysConfigService getSysConfigService() {
        return sysConfigService;
    }

    public static String getSavePath(){
        return sysConfigService.selectConfigByKey("resourece.ftp.save.path");
    }

    @Autowired
    public void setCouponInfoService(ISysConfigService sysConfigService) {
        FtpNewUtil.sysConfigService = sysConfigService;
    }

    public static void main(String[] args) {
        FTPTool ftp = new FTPTool("__REDACTED_IP__",21,"root","Aa123456",10000,10000);
        boolean f = ftp.upload("/home/ruoyi/uploadPath/icon/",new File("E:\\uploadPath\\icon\\pig.png"));
        System.out.println(f);
    }
}
