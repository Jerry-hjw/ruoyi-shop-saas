package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopPortionReturnProduct;
import com.ruoyi.shop.model.ShopReturnOrderItemRfidModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 退货商品Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-07
 */
public interface ShopPortionReturnProductMapper extends BaseMapper<ShopPortionReturnProduct> {

    List<ShopPortionReturnProduct> getReturnGoodsList(@Param("id") Long id);

    Integer getRefundCount(Long id);

    List<ShopReturnOrderItemRfidModel> selectReturnOrderItemList(@Param("returnApplyId") Long returnApplyId);
}
