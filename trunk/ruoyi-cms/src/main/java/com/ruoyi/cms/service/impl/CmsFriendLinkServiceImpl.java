package com.ruoyi.cms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.cms.domain.CmsFriendLink;
import com.ruoyi.cms.mapper.CmsFriendLinkMapper;
import com.ruoyi.cms.service.ICmsFriendLinkService;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.ExceptionUtil;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2020-10-21
 */
@Service
public class CmsFriendLinkServiceImpl extends ServiceImpl<CmsFriendLinkMapper, CmsFriendLink> implements ICmsFriendLinkService {
    public Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CmsFriendLinkMapper cmsFriendLinkMapper;

    @Override
    public List<CmsFriendLink> list(CmsFriendLink cmsFriendLink) {
        return this.cmsFriendLinkMapper.selectFriendLinkList(cmsFriendLink);
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        boolean isRemove = false;
        List<String> filePathList = new ArrayList<String>();
        try {
            for (Long id : ids) {
                CmsFriendLink cmsFriendLink = this.getById(id);
                filePathList.add(RuoYiConfig.getProfile() + cmsFriendLink.getLogo().replace(Constants.RESOURCE_PREFIX, ""));
            }
            isRemove = super.removeByIds(ids);
        } catch (Exception e) {
            logger.error(ExceptionUtil.getExceptionMessage(e));
        }
        for (String filePath : filePathList) {
            FileUtils.deleteFile(filePath);
        }
        return isRemove;
    }

    @Override
    public boolean updateById(CmsFriendLink cmsFriendLink, MultipartFile filePath) {
        String fileNew = "";
        boolean isUpdate;
        CmsFriendLink cmsFriendLinkOld = this.getById(cmsFriendLink.getId());
        String filePathOld = cmsFriendLinkOld.getLogo();
        BeanUtils.copyNotNullProperties(cmsFriendLink, cmsFriendLinkOld);
        try {
            if (filePath != null && !filePath.isEmpty()) {
                fileNew = FileUploadUtils.upload(RuoYiConfig.getProfile(), filePath).replace("//", "/");
                cmsFriendLinkOld.setLogo(fileNew);
            }
            isUpdate = this.updateById(cmsFriendLinkOld);
            if (isUpdate && filePath != null) {
                FileUtils.deleteFile(RuoYiConfig.getProfile() + filePathOld.replace(Constants.RESOURCE_PREFIX, ""));
            } else if (!isUpdate) {
                FileUtils.deleteFile(RuoYiConfig.getProfile() + fileNew.replace(Constants.RESOURCE_PREFIX, ""));
            }
        } catch (Exception e) {
            logger.error(ExceptionUtil.getExceptionMessage(e));
            FileUtils.deleteFile(RuoYiConfig.getProfile() + fileNew.replace(Constants.RESOURCE_PREFIX, ""));
            throw new RuntimeException();
        }
        return isUpdate;
    }
}
