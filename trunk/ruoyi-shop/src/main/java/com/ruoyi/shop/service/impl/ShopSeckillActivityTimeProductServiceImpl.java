package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeProduct;
import com.ruoyi.shop.mapper.ShopActivitySkuMapper;
import com.ruoyi.shop.mapper.ShopProductMapper;
import com.ruoyi.shop.mapper.ShopSeckillActivityTimeProductMapper;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.model.activity.ProductDetailModel;
import com.ruoyi.shop.service.IShopSeckillActivityTimeProductService;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopSeckillActivityTimeProductServiceImpl extends ServiceImpl<ShopSeckillActivityTimeProductMapper, ShopSeckillActivityTimeProduct> implements IShopSeckillActivityTimeProductService {

    private final ShopProductMapper shopProductMapper;
//
//    private final ShopSkuStockMapper shopSkuStockMapper;

    private final ShopActivitySkuMapper shopActivitySkuMapper;

    @Override
    public List<Map<String, Object>> getSeckillActivityTimeProduct(ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct) {
        return shopProductMapper.selectSeckillActivityTimeProduct(shopSeckillActivityTimeProduct);
    }

    @Override
    public List<Map<String, Object>> getExistenceSku(Long id) {
        return shopProductMapper.selectExistenceSku(id);
    }

    @Override
    public List<ErpWarehouseStock> getExistenceWarehouseSku(Long id) {
        return shopActivitySkuMapper.selectExistenceSecondkillWarehouseData(id);
    }

    @Override
    public List<Map<String, Object>> getSeckillActivityTimeProductNoSku(Long activityId, String name) {
        return baseMapper.selectActivityProductNoSku(activityId, name);
    }

    @Override
    public ProductDetailModel getProductDetailById(Long id) {
        return baseMapper.getProductDetailById(id);
    }

    @Override
    public List<Map<String, Object>> getSeckillActivityTimeProductList(Long activityId, String name) {
        return baseMapper.getSeckillActivityTimeProductList(activityId, name);
    }
}
