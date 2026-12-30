package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopChangeProductPrice;
import com.ruoyi.shop.form.ShopChangeProductPriceForm;
import com.ruoyi.shop.model.ShopAloneProductChangePriceDetailModel;
import com.ruoyi.shop.model.ShopChangeProductPriceIndexModel;
import com.ruoyi.shop.model.ShopProductChangePriceDetailExport;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 改价单Mapper接口
 *
 * @author ruoyi
 * @date 2022-02-14
 */
public interface ShopChangeProductPriceMapper extends BaseMapper<ShopChangeProductPrice> {

    List<ShopChangeProductPriceIndexModel> getModelListByForm(ShopChangeProductPriceForm queryForm);

    ShopAloneProductChangePriceDetailModel getDetailModelByQuery(@Param("productId")Long productId, @Param("warehouseType") Integer warehouseType,@Param("skuStockId") Long skuStockId);

    List<ShopAloneProductChangePriceDetailModel> getChangePriceRecord(ShopChangeProductPriceForm queryForm);

    BigDecimal getPriceByQuery(@Param("productId")Long productId, @Param("warehouseType")Integer warehouseType,@Param("skuStockId") Long skuStockId);

    List<ShopProductChangePriceDetailExport> getExportChangeProductPrice(Long changePriceId);
}
