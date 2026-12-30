package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopActivityProduct;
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
public interface IShopActivityProductService extends IService<ShopActivityProduct> {

    List<Map<String,Object>> getActivityProductList(ShopActivityProduct shopActivityProduct);

    List<Map<String,Object>> getExistenceSku(Long id);

    List<ErpWarehouseStock> getExistenceWarehouseSku(Long id);

    List<Map<String,Object>> getActivityProductList(Long id, Integer currentPage, Integer pageSize);

    List<Map<String,Object>> getActivityProductNoSku(Long activityId,String name);

    ProductDetailModel getProductDetailById(Long id);

}
