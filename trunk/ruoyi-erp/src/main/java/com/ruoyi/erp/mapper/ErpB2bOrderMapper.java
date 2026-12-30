package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpB2bOrder;
import com.ruoyi.model.B2bOrderModel;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 【内部销售单】Mapper接口
 *
 * @author ruoyi
 * @date 2021-09-22
 */
public interface ErpB2bOrderMapper extends BaseMapper<ErpB2bOrder> {

    List<B2bOrderModel> getB2bOrderList(@Param("model") B2bOrderModel b2bOrderModel);

    void updateB2bOrderStatusById(@Param("b2bOrderId") Long b2bOrderId, @Param("status") Integer statusCode, @Param("date") Date date);

    void OrderStockOutFinish(@Param("b2bOrderId") Long b2bOrderId);


}
