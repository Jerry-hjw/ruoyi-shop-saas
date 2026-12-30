package com.ruoyi.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.cms.domain.CmsPosterNews;
import com.ruoyi.cms.model.CmsPosterNewsModel;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2020-09-17
 */
public interface ICmsPosterNewsService extends IService<CmsPosterNews> {

    boolean updateById(CmsPosterNewsModel cmsPosterNewsModel, MultipartFile file);

    boolean removeByIds(List<Long> ids);

}
