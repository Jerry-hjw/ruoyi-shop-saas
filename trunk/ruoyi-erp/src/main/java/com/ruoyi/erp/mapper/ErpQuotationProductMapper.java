package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpQuotationProduct;
import com.ruoyi.model.ErpQuotationModel;
import com.ruoyi.model.TempModel;

import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:16-11:58
 */
public interface ErpQuotationProductMapper extends BaseMapper<ErpQuotationProduct> {


    List<ErpQuotationModel> findList(ErpQuotationModel erpQuotation);

    /**
     * 跟据复合商品去拿单品
     *
     * @param productId
     * @return
     */
    Long getProductCombinIdByProductMainId(Long productId);

    /**
     * 跟据单品去拿复合商品
     *
     * @param productId
     * @return
     */
    List<Long> getProductMainIdByProductCombinId(Long productId);

      /*@MapKey("product_id")
      Map<Integer, TempModel> getProductInfo();*/

    List<TempModel> getProductInfo();

    List<ErpQuotationModel> getAllQuotationRecode(ErpQuotationModel erpQuotation);

}
