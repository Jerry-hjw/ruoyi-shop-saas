package com.ruoyi.cms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.cms.domain.CmsPosterNews;
import com.ruoyi.cms.mapper.CmsPosterNewsMapper;
import com.ruoyi.cms.model.CmsPosterNewsModel;
import com.ruoyi.cms.service.ICmsPosterNewsService;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ExceptionUtil;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.framework.web.service.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2020-09-17
 */
@Service
public class CmsPosterNewsServiceImpl extends ServiceImpl<CmsPosterNewsMapper, CmsPosterNews> implements ICmsPosterNewsService {

    public Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private TokenService tokenService;

    @Override
    @Transactional(rollbackFor=RuntimeException.class)
    public boolean updateById(CmsPosterNewsModel cmsPosterNewsModel, MultipartFile file) {
        boolean re;
        boolean isUpload = false;
        String fileOld;
        String fileNew = "";
        CmsPosterNews cmsPosterNewsOld = this.getById(Long.parseLong(cmsPosterNewsModel.getIdStr()));
        fileOld = cmsPosterNewsOld.getFilePath();
        BeanUtils.copyNotNullProperties(cmsPosterNewsModel,cmsPosterNewsOld);
        try {
            if (file != null && !file.isEmpty())
            {
                fileNew = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//","/");
                cmsPosterNewsOld.setFilePath(fileNew);
                isUpload = true;
            }
            // 获取当前的用户
            LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
            cmsPosterNewsOld.setUpdateTime(new Date());
            cmsPosterNewsOld.setUpdateBy(loginUser.getUsername());
            re = this.updateById(cmsPosterNewsOld);
            //当数据更新完成并且有新文件上传则刪除旧文件
            if(re && isUpload){
                FileUtils.deleteFile(RuoYiConfig.getProfile() + fileOld.replace(Constants.RESOURCE_PREFIX,""));
            }else if(!re && isUpload){
                FileUtils.deleteFile(RuoYiConfig.getProfile() + fileNew.replace(Constants.RESOURCE_PREFIX,""));
            }
        }catch (Exception e){
            logger.error(ExceptionUtil.getExceptionMessage(e));
            if(isUpload){
                FileUtils.deleteFile(RuoYiConfig.getProfile() + fileNew.replace(Constants.RESOURCE_PREFIX,""));
            }
            throw new RuntimeException();
        }
        return re;
    }

    @Override
    @Transactional(rollbackFor=RuntimeException.class)
    public boolean removeByIds(List<Long> ids) {
        boolean re;
        List<String> filePaths = new ArrayList<String>();
        try {
            for(Long id : ids){
                CmsPosterNews cmsPosterNews = this.getById(id);
                filePaths.add(RuoYiConfig.getProfile() + cmsPosterNews.getFilePath().replace(Constants.RESOURCE_PREFIX,""));
            }
            re = super.removeByIds(ids);
        }catch (Exception e){
            logger.error(ExceptionUtil.getExceptionMessage(e));
            throw new RuntimeException();
        }
        for(String filePath : filePaths){
            FileUtils.deleteFile(filePath);
        }
        return re;
    }
}
