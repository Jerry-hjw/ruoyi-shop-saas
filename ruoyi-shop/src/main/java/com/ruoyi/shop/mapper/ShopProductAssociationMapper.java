package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductAssociation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品与商品关联表Mapper接口
 *
 * @author ruoyi
 * @date 2022-02-10
 */
public interface ShopProductAssociationMapper extends BaseMapper<ShopProductAssociation> {

    List<ShopProduct> getProductByMainId(@Param("productId") Long productId,@Param("warehouseType") Integer warehouseType);

}
