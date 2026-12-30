package com.ruoyi.cms.service.impl;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.cms.mapper.CmsArticleCategoryMapper;
import com.ruoyi.cms.domain.CmsArticleCategory;
import com.ruoyi.cms.service.ICmsArticleCategoryService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 文章分类Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-09
 */
@Service
public class CmsArticleCategoryServiceImpl extends ServiceImpl<CmsArticleCategoryMapper, CmsArticleCategory> implements ICmsArticleCategoryService {
}
