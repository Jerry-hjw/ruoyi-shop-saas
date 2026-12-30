package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpStockCheckDetail;
import com.ruoyi.model.CheckDetailModel;
import com.ruoyi.model.CheckModel;

import java.math.BigDecimal;
import java.util.List;

/**
 * 盘点单详情Service接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface IErpStockCheckDetailService extends IService<ErpStockCheckDetail> {
    List<CheckDetailModel> getCheckDetailModelByCheckId(CheckModel checkModel);

    void deleteByCheckId(Long id);
    int updateActualQuantityById(Long id, BigDecimal actualQuantity, BigDecimal differentlQuantity);
    List<CheckDetailModel> getCheckDetailModelByCheckIdByPage(CheckModel checkModel);

}
