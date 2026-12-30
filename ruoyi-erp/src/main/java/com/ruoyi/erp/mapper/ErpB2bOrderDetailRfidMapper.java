package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpB2bOrderDetailRfid;
import org.apache.ibatis.annotations.Param;

/**
 * 【内部销售单详情商品rfid】Mapper接口
 *
 * @author ruoyi
 * @date 2021-09-26
 */
public interface ErpB2bOrderDetailRfidMapper extends BaseMapper<ErpB2bOrderDetailRfid> {

    ErpB2bOrderDetailRfid getOnGoingByRfid(@Param("wpi") Long wpi);

}
