package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpSupplierMonthlySettle;
import com.ruoyi.model.ErpSupplierMonthlySettleModel;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 【供应商月结清算】Mapper接口
 *
 * @author ruoyi
 * @date 2021-10-21
 */
public interface ErpSupplierMonthlySettleMapper extends BaseMapper<ErpSupplierMonthlySettle> {

    List<ErpSupplierMonthlySettle> selectListByQueryForm(ErpSupplierMonthlySettle queryForm);

    List<ErpSupplierMonthlySettleModel> selectErpSupplierMonthlySettleModelList(@Param("supplierId") Long supplierId, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    BigDecimal selectSalePrice(@Param("orderId") Long orderId, @Param("productId") Long productId, @Param("skuId") Long skuId);

}
