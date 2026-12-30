package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetail;
import com.ruoyi.shop.model.ShopProductChangePriceDetailModel;
import org.apache.ibatis.annotations.Param;

/**
 * 改价单详情Mapper接口
 *
 * @author ruoyi
 * @date 2022-02-17
 */
public interface ShopChangeProductPriceDetailMapper extends BaseMapper<ShopChangeProductPriceDetail> {

    ShopProductChangePriceDetailModel getDetailListById(@Param("changeProductPriceId")Long changeProductPriceId);
}
