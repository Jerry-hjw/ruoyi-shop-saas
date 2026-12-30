package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopHomeRecommendProduct;
import com.ruoyi.shop.mapper.ShopHomeRecommendProductMapper;
import com.ruoyi.shop.model.GetRecommendModel;
import com.ruoyi.shop.service.IShopHomeRecommendProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 人气推荐商品Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-03
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopHomeRecommendProductServiceImpl extends ServiceImpl<ShopHomeRecommendProductMapper, ShopHomeRecommendProduct> implements IShopHomeRecommendProductService {

    @Override
    public List<Long> getRecommendProduct() {
        return baseMapper.getRecommendProduct();
    }

    @Override
    public void deleteByProductId(Long id) {
        baseMapper.deleteByProductId(id);
    }

    @Override
    public List<ShopHomeRecommendProduct> getRecommendProductByProductId(Long id) {
        return baseMapper.getRecommendProductByProductId(id);
    }

    @Override
    public TableDataInfo getRecommendList(Integer pageSize, Integer currentPage) {
        if (StringUtils.isNotNull(pageSize) && StringUtils.isNotNull(currentPage)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        TableDataInfo rspData = new TableDataInfo();
        List<GetRecommendModel> list = baseMapper.getRecommendList();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }
}
