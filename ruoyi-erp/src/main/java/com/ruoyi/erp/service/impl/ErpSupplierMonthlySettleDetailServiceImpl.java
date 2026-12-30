package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpSupplierMonthlySettleDetail;
import com.ruoyi.erp.mapper.ErpSupplierMonthlySettleDetailMapper;
import com.ruoyi.model.ErpSupplierMonthlySettleDetailModel;
import com.ruoyi.erp.service.IErpSupplierMonthlySettleDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-10-22
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpSupplierMonthlySettleDetailServiceImpl extends ServiceImpl<ErpSupplierMonthlySettleDetailMapper, ErpSupplierMonthlySettleDetail> implements IErpSupplierMonthlySettleDetailService {

    private final ErpSupplierMonthlySettleDetailMapper supplierMonthlySettleDetailMapper;

    @Override
    public List<ErpSupplierMonthlySettleDetailModel> getModelList(Long settleId, Integer settleMonth) {
        return supplierMonthlySettleDetailMapper.selectModelList(settleId, settleMonth);
    }

}
