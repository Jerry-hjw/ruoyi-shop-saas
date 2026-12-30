package com.ruoyi.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.cms.domain.CmsFriendLink;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2020-10-21
 */
public interface ICmsFriendLinkService extends IService<CmsFriendLink> {

    boolean updateById(CmsFriendLink cmsFriendLink, MultipartFile filePath);

    List<CmsFriendLink> list(CmsFriendLink cmsFriendLink);

    boolean removeByIds(List<Long> ids);
}
