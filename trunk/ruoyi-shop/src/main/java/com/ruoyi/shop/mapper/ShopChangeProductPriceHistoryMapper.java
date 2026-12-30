package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopChangeProductPriceHistory;
import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * 调价单历史Mapper接口
 *
 * @author ruoyi
 * @date 2022-02-17
 */
public interface ShopChangeProductPriceHistoryMapper extends BaseMapper<ShopChangeProductPriceHistory> {

     List<ShopChangeProductPriceHistory> selectShopChangeProductPriceHistory(ShopChangeProductPriceHistory shopChangeProductPriceHistory);

     List<ShopChangeProductPriceHistory> getHistoryList(@Param("productId") Long productId);
}
