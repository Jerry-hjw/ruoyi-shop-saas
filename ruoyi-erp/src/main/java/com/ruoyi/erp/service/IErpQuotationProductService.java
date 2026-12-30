package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpQuotationProduct;
import com.ruoyi.model.ErpQuotationModel;

import java.util.List;
import java.util.Map;

/**
 * @author ligenlin
 * @create 2022-05:17-11:17
 */

public interface IErpQuotationProductService extends IService<ErpQuotationProduct> {
    List<ErpQuotationModel> findList(ErpQuotationModel erpQuotation);

    /**
     * 跟据复合商品去拿单品
     */
    Long getProductCombinIdByProductMainId(Long productId);

    List<Long> getProductMainIdByProductCombinId(Long productId);

    Map<String, Object> getQuotationRecode(ErpQuotationModel erpQuotation);
}
