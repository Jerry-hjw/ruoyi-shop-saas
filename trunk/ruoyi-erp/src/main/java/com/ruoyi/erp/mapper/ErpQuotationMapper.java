package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpQuotation;
import com.ruoyi.model.ErpQuotationDetailModel;

import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:14-12:59
 */
public interface ErpQuotationMapper extends BaseMapper<ErpQuotation> {
    List<ErpQuotationDetailModel> getDetail(Long id);

}
