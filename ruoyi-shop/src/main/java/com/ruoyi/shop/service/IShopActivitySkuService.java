package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.shop.domain.ShopActivitySku;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.model.activity.ProductDetailSkuModel;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品系列Service接口
 *
 * @author ruoyi
 * @date 2021-03-11
 */
public interface IShopActivitySkuService extends IService<ShopActivitySku> {

    boolean saveSecondKillSku(List<Map<String, Object>> skuForm);

    boolean editSecondKillSku(List<Map<String,Object>> skuForm);

    boolean searchIfHaveActivityProduct(Long productId,Long activityId);

    List<ErpWarehouseStock> getWarehouseData(Long skuId,Integer warehouseType,Long productId);

    List<Map<String,Object>> getWarehouseType(Long productId);

    List<ProductDetailSkuModel> getProductDetailSkuModel(Long activityProductId);

    ShopActivitySku getByAcProductId(Long activityProductId,Long id,Long skuId);

    List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm);

    List<ErpWarehouseStock> getWarehouseDataNew(Long skuId, Integer warehouseType, Long productId);
    List<ErpWarehouseStock> selectExistenceWarehouseData(Long id);
}
