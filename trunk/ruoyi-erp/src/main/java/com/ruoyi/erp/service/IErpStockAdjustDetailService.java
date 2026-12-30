package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpStockAdjustDetail;
import com.ruoyi.model.SelectStockAdjustDetailModel;

import java.util.List;

/**
 * 调节单详情Service接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface IErpStockAdjustDetailService extends IService<ErpStockAdjustDetail> {

    List<SelectStockAdjustDetailModel> selectErpStockAdjustList(Long id);
    void deleteByAdjustId(Long AdjustId);

}
