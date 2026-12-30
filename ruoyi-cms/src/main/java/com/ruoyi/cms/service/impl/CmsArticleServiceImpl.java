package com.ruoyi.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.ArticleStatusEnums;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.cms.mapper.CmsArticleMapper;
import com.ruoyi.cms.domain.CmsArticle;
import com.ruoyi.cms.service.ICmsArticleService;

import java.util.List;

/**
 * 文章Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@Service
public class CmsArticleServiceImpl extends ServiceImpl<CmsArticleMapper, CmsArticle> implements ICmsArticleService {

    @Override
    public TableDataInfo getArticleListByCategoryId(Long categoryId, Integer currentPage, Integer pageSize) {
        if (pageSize != null && currentPage != null) {
            PageHelper.startPage(currentPage, pageSize);
        }

        LambdaQueryWrapper<CmsArticle> lqw = new LambdaQueryWrapper<>();
        lqw.eq(CmsArticle::getArticleCategoryId, categoryId);
        lqw.eq(CmsArticle::getStatus, ArticleStatusEnums.ON.getCode());
        lqw.orderByDesc(CmsArticle::getCreateTime);
        List<CmsArticle> list = super.list(lqw);

        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo(list).getTotal());
        return rspData;
    }

}
