package com.ruoyi.erp.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpPurchasePaymentApply;
import com.ruoyi.model.ErpPurchasePaymentApplyModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购支付Mapper接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface ErpPurchasePaymentApplyMapper extends BaseMapper<ErpPurchasePaymentApply> {

    List<ErpPurchasePaymentApplyModel> getApplyListByPurchaseId(Long id);

    List<ErpPurchasePaymentApplyModel> getListByQuery(ErpPurchasePaymentApplyModel query);

    ErpPurchasePaymentApplyModel getDetailsById(Long id);
}
