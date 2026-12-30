package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpStockAdjust;
import com.ruoyi.erp.form.ErpStockAdjustForm;
import com.ruoyi.model.SelectStockAdjustModel;
import com.ruoyi.model.StockAdjustModel;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 调节单Service接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface IErpStockAdjustService extends IService<ErpStockAdjust> {

    @Transactional
    void addStockAdjust(StockAdjustModel stockAdjustModel, HttpServletRequest request);

    @Transactional
    List<SelectStockAdjustModel> selectErpStockAdjustList(ErpStockAdjust erpStockAdjust);

    @Transactional
    void updateByStockAdjust(StockAdjustModel stockAdjustModel, HttpServletRequest request);

    @Transactional
    void addStorage(StockAdjustModel stockAdjustModel, HttpServletRequest request);

    @Transactional
    TableDataInfo getErpStockAdjustModelList(ErpStockAdjustForm queryForm);

    @Transactional
    StockAdjustModel getErpStockAdjustModel(Long adjustId, Long warehouseId);

    void updateInventoryAndInsertHistory(ErpStockAdjust erpStockAdjust);

    List<SelectStockAdjustModel> selectErpStockAdjustListByWarehouseId(ErpStockAdjust erpStockAdjust);
}
