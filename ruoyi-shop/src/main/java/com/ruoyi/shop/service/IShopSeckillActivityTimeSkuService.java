package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeSku;
import com.ruoyi.shop.model.activity.ProductDetailSkuModel;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品系列Service接口
 *
 * @author ruoyi
 * @date 2021-03-11
 */
public interface IShopSeckillActivityTimeSkuService extends IService<ShopSeckillActivityTimeSku> {

    boolean saveSecondKillSku(List<Map<String, Object>> skuForm);

    boolean editSecondKillSku(List<Map<String,Object>> skuForm);

    boolean searchIfHaveSecondkillProduct(Long productId,Long seckillTimeId);

    List<ProductDetailSkuModel> getProductDetailSkuModel(Long activityProductId);

    ShopSeckillActivityTimeSku getByAcProductId(Long activityProductId,Long id,Long skuId);

    List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm);

}
