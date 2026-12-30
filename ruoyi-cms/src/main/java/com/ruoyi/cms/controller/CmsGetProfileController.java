package com.ruoyi.cms.controller;

import com.ruoyi.cms.util.FtpNewUtil;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.ftp.FTPTool;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.FileNotFoundException;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping
public class CmsGetProfileController {

    private static final Logger log = LoggerFactory.getLogger(CmsGetProfileController.class);


    @GetMapping("/profile/getFile")
    public void getProfile(String path, HttpServletResponse response) {
//        log.info("====================getFile begin==========================");
        String resourceSave = RuoYiConfig.getResourceSave();
        try {
            response.setHeader("Pragma", "No-cache");
            response.setHeader("Cache-Control", "no-cache");
            response.setDateHeader("Expires", 0);
            // 表明生成的响应是图片
            if(path.contains(".pdf")){
                response.setContentType("application/pdf;charset=utf-8");
            }else{
                response.setContentType("image/jpeg");
            }
//            log.info("====================resourceSave:"+resourceSave+"==========================");
            if ("ftp".equals(resourceSave)) {
//                log.info("====================Ftp Connecting==========================");
                FTPTool ftp = FtpNewUtil.getFtp();
//                log.info("====================Ftp Connected==========================");
                String basePath = path.substring(0, path.lastIndexOf("/") + 1).replace(Constants.RESOURCE_PREFIX, RuoYiConfig.getProfile());
                String fileName = path.substring(path.lastIndexOf("/") + 1);
//                log.info("====================Ftp Downloading==========================");
//                log.info("====================File Path:"+FtpNewUtil.getSavePath() + basePath+"==========================");
                ftp.download(FtpNewUtil.getSavePath() + basePath, fileName, response.getOutputStream());
//                log.info("====================Ftp Downloaded==========================");
            } else {
//                log.info("====================File Reading==========================");
//                log.info("====================File Path:" + path.replace(Constants.RESOURCE_PREFIX, RuoYiConfig.getProfile()) + "==========================");
                FileUtils.writeBytes(path.replace(Constants.RESOURCE_PREFIX, RuoYiConfig.getProfile()), response.getOutputStream());
//                log.info("====================File Reading Completed==========================");
            }
        } catch (FileNotFoundException e) {
            log.error("file not found " + e.getMessage());
        } catch (Exception e) {
            log.error(ExceptionUtils.getStackTrace(e));
        }

    }
}
