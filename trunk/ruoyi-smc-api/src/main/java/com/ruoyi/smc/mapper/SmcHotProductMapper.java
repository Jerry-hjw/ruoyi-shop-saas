package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopHomeNewProduct;
import com.ruoyi.smc.model.SmcHighCommissionModel;
import com.ruoyi.smc.model.SmcHotProductModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SmcHotProductMapper extends BaseMapper<ShopHomeNewProduct> {

    List<SmcHotProductModel> getHotList(@Param("franchiseeType") Integer franchiseeType, @Param("shareRatio") BigDecimal shareRatio);

    List<SmcHighCommissionModel> getHighCommissionList(@Param("franchiseeType") Integer franchiseeType);

    SmcHighCommissionModel getHighCommissionProduct(@Param("franchiseeType") Integer franchiseeType, @Param("productId") Long productId, @Param("warehouseType") Integer warehouseType);

}
