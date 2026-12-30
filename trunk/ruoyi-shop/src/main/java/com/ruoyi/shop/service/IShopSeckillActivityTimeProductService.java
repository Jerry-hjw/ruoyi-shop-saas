package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeProduct;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.model.activity.ProductDetailModel;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品Service接口
 *
 * @author ruoyi
 * @date 2021-03-10
 */
public interface IShopSeckillActivityTimeProductService extends IService<ShopSeckillActivityTimeProduct> {

    List<Map<String,Object>> getSeckillActivityTimeProduct(ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct);

    List<Map<String,Object>> getExistenceSku(Long id);

    List<ErpWarehouseStock> getExistenceWarehouseSku(Long id);

    List<Map<String,Object>> getSeckillActivityTimeProductNoSku(Long activityId,String name);

    ProductDetailModel getProductDetailById(Long id);

    List<Map<String, Object>> getSeckillActivityTimeProductList(Long activityId, String name);
}
