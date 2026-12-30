package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.B2bOrderDetailRfidModel;
import com.ruoyi.model.InnerSaleProductModel;
import com.ruoyi.model.domain.ErpB2bOrderDetail;
import com.ruoyi.model.B2bOrderDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【内部销售单详情】Mapper接口
 *
 * @author ruoyi
 * @date 2021-09-22
 */
public interface ErpB2bOrderDetailMapper extends BaseMapper<ErpB2bOrderDetail> {

    List<B2bOrderDetailModel> getB2bOrderDetailList(@Param("id") Long id);

    List<B2bOrderDetailModel> getErpB2bOrderDetail(@Param("id") Long id);

    List<B2bOrderDetailRfidModel> getDetailRfidListByErpB2bOrderId(@Param("id") Long id);

}
