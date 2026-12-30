package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopDomesticWarehouse;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.model.ShopWarehouseProductModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品国内仓管理Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-16
 */
public interface ShopDomesticWarehouseMapper extends BaseMapper<ShopDomesticWarehouse> {

    List<ShopWarehouseProductModel> selectShopProductList(@Param("isSortByPriceAsc") Boolean isSortByPriceAsc, @Param("isSortBySales") Boolean isSortBySales);

    Long countShopProductList();

    int updateShowPriceId(@Param("id") Long id, @Param("showPriceSkuId") Long showPriceSkuId);

    int updateByProductId(ShopSuperWarehouse shopSuperWarehouse);

    int addSale(@Param("id") Long id,@Param("count") Long count);
}
