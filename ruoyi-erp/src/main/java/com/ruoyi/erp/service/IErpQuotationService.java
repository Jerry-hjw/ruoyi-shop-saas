package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpQuotation;
import com.ruoyi.model.ErpQuotationModel;

import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:14-13:03
 */
public interface IErpQuotationService extends IService<ErpQuotation> {
    ErpQuotationModel detail(Long id);

    void saveErpQuotation(ErpQuotationModel erpQuotationModel);

    List<ErpQuotationModel> queryQuotation(ErpQuotationModel erpQuotation);

    List<ErpQuotationModel> queryQuotationNew(ErpQuotationModel erpQuotation);

    Integer approveErpQuotation(ErpQuotationModel erpQuotation);
}
