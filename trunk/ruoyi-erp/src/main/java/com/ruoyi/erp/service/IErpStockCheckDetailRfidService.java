package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpStockCheckDetailRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockCheckDetailRfidForm;
import com.ruoyi.model.ErpStockCheckDetailRfidModel;
import com.ruoyi.model.ProductRfidModel;

import java.util.List;

/**
 * @author haojun.wu
 */
public interface IErpStockCheckDetailRfidService extends IService<ErpStockCheckDetailRfid> {

    TableDataInfo getTableDataInfoByCheckIdAndProductId(ErpStockCheckDetailRfidForm queryForm);

    List<ErpStockCheckDetailRfid> getListByCheckIdAndRfidList(Long checkId, List<String> rfidList, Integer checkStatus);

    List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm);

    List<ErpStockCheckDetailRfid> getRfidListByCheckId(Long checkId);

    List<ErpStockCheckDetailRfidModel> getCheckedListByCheckId(Long checkId);

    List<String> getNotCheckRfidListByCheckId(Long checkId);

}
