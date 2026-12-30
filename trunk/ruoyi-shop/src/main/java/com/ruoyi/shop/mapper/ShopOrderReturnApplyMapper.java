package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单退货申请Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-09
 */
public interface ShopOrderReturnApplyMapper extends BaseMapper<ShopOrderReturnApply> {
    ShopOrderReturnApply getOrderReturnApplyDetailsData(@Param("id") Long id);

    List<ShopOrderReturnApply> getList(@Param("returnApply") ShopOrderReturnApply shopOrderReturnApply);
}
