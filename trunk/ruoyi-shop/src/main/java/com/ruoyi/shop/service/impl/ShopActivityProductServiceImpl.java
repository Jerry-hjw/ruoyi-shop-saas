package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopActivityProduct;
import com.ruoyi.shop.mapper.ShopActivityProductMapper;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.model.activity.ProductDetailModel;
import com.ruoyi.shop.service.IShopActivityProductService;
import com.ruoyi.shop.service.IShopActivitySkuService;
import com.ruoyi.shop.service.IShopProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-10
 */
@Service
public class ShopActivityProductServiceImpl extends ServiceImpl<ShopActivityProductMapper, ShopActivityProduct> implements IShopActivityProductService {

    @Autowired
    private IShopProductService shopProductService;
    @Autowired
    private IShopActivitySkuService shopActivitySkuService;

    @Override
    public List<Map<String, Object>> getActivityProductList(ShopActivityProduct shopActivityProduct) {
        return shopProductService.selectActivityProduct(shopActivityProduct.getActivityId());
    }

    @Override
    public List<Map<String, Object>> getExistenceSku(Long id) {
        return shopProductService.selectExistenceActivitySku(id);
    }

    @Override
    public List<ErpWarehouseStock> getExistenceWarehouseSku(Long id) {
        return shopActivitySkuService.selectExistenceWarehouseData(id);
    }

    @Override
    public List<Map<String, Object>> getActivityProductList(Long id, Integer currentPage, Integer pageSize) {
        if (StringUtils.isNotNull(currentPage) && StringUtils.isNotNull(pageSize)) {
            PageHelper.startPage(currentPage, pageSize);
        } else {
            PageHelper.startPage(1, 4);
        }
        return baseMapper.selectActivityProduct(id);
    }

    @Override
    public List<Map<String, Object>> getActivityProductNoSku(Long activityId, String name) {
        return baseMapper.selectActivityProductNoSku(activityId, name);
    }

    @Override
    public ProductDetailModel getProductDetailById(Long id) {
        return baseMapper.getProductDetailById(id);
    }
}
