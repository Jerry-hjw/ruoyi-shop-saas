package com.ruoyi.cms.service;

import com.ruoyi.cms.domain.CmsArticle;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 文章Service接口
 *
 * @author ruoyi
 * @date 2021-04-13
 */
public interface ICmsArticleService extends IService<CmsArticle> {

    TableDataInfo getArticleListByCategoryId(Long categoryId, Integer currentPage, Integer pageSize);

}
