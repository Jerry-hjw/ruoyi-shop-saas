package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopChangeExchange;
import com.ruoyi.shop.model.ShopChangeExchangeModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 汇率变动Mapper接口
 *
 * @author ruoyi
 * @date 2023-08-30
 */
public interface ShopChangeExchangeMapper extends BaseMapper<ShopChangeExchange> {

    List<ShopChangeExchangeModel> getPendingList(@Param("currencyFrom") String currencyFrom, @Param("status") Integer status);

}
