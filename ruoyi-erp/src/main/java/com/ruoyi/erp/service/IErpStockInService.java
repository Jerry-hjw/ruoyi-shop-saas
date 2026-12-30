package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockInForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.model.StockInDetailModel;
import com.ruoyi.model.StockInModel;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-04-09
 */
public interface IErpStockInService extends IService<ErpStockIn> {

    @Transactional
    void addStockIn(StockInModel stockInModel, HttpServletRequest request);

    @Transactional
    void addStorage(StockInModel stockInModel, HttpServletRequest request) throws Exception;

    @Transactional
    void updateByStockIn(StockInModel stockInModel, HttpServletRequest request) throws Exception;


    TableDataInfo selectList(ErpStockInForm queryForm);

    List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm);

    int getPrintCount(ErpRfidForm rfidForm);

    Map<String, Object> getReportMap(Long id);

    void updatePurchaseDeliveryOrderDetail(ErpStockIn erpStockIn, List<StockInDetailModel> detailList, int updateType);

}
