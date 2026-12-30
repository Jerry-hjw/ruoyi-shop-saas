package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpStockOutDetail;
import com.ruoyi.model.StockOutDetailModel;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-04-20
 */
public interface IErpStockOutDetailService extends IService<ErpStockOutDetail> {

    List<StockOutDetailModel> getStockOutDetailByStockOutId(Long stockOutId);

    void deleteByStockInId(Long stockOutId);

    void deleteById(Long Id);

}
