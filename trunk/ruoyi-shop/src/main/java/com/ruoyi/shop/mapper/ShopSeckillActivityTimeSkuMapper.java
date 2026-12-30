package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeSku;
import com.ruoyi.shop.model.activity.ProductDetailSkuModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 秒杀活动产品系列Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-11
 */
public interface ShopSeckillActivityTimeSkuMapper extends BaseMapper<ShopSeckillActivityTimeSku> {

    void deleteSkuWarehouse(@Param("ShopSeckillActivityTimeSku") List<ShopSeckillActivityTimeSku> shopSeckillActivityTimeSkus);

    List<ProductDetailSkuModel> getProductDetailSkuModel(@Param("activityProductId") Long activityProductId);

    List<ProductRfidModel> getRfidList(@Param("query") ErpRfidForm rfidForm);

}
