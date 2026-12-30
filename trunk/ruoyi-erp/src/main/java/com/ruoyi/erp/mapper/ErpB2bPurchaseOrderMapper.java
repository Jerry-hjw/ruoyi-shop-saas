package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpB2bPurchaseOrderModel;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2023-06-25
 */
public interface ErpB2bPurchaseOrderMapper extends BaseMapper<ErpB2bPurchaseOrder> {

    List<ErpB2bPurchaseOrderDetailModel> getDetailModel(Long id);

    String getTxCurrencyNameByCode(String currencyCode);

    List<ErpB2bPurchaseOrder> getB2bPurchaseList(@Param("model") ErpB2bPurchaseOrderModel erpB2bPurchaseOrder);
}
