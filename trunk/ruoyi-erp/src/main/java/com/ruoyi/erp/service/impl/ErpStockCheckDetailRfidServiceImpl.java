package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpStockCheckDetailRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockCheckDetailRfidForm;
import com.ruoyi.erp.mapper.ErpStockCheckDetailRfidMapper;
import com.ruoyi.model.ErpStockCheckDetailRfidModel;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.erp.service.IErpStockCheckDetailRfidService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * @author haojun.wu
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockCheckDetailRfidServiceImpl extends ServiceImpl<ErpStockCheckDetailRfidMapper, ErpStockCheckDetailRfid> implements IErpStockCheckDetailRfidService {

    private final ErpStockCheckDetailRfidMapper checkDetailRfidMapper;

    @Override
    public TableDataInfo getTableDataInfoByCheckIdAndProductId(ErpStockCheckDetailRfidForm queryForm) {
        TableDataInfo rspData = new TableDataInfo();
        if (queryForm.getCheckId() == null || queryForm.getProductId() == null) {
            rspData.setRows(new ArrayList<>());
            rspData.setTotal(0);
            return rspData;
        }

        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        List<ErpStockCheckDetailRfidModel> list = this.checkDetailRfidMapper.selectListModelByCheckIdAndProductId(queryForm);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public List<ErpStockCheckDetailRfid> getListByCheckIdAndRfidList(Long checkId, List<String> rfidList, Integer checkStatus) {
        return this.checkDetailRfidMapper.selectListByCheckIdAndRfidList(checkId, rfidList, checkStatus);
    }

    @Override
    public List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm) {
        return this.checkDetailRfidMapper.selectProductRfidModelList(rfidForm);
    }

    @Override
    public List<ErpStockCheckDetailRfid> getRfidListByCheckId(Long checkId) {
        return this.checkDetailRfidMapper.selectRfidListByCheckId(checkId);
    }

    @Override
    public List<ErpStockCheckDetailRfidModel> getCheckedListByCheckId(Long checkId) {
        return this.checkDetailRfidMapper.selectCheckedListByCheckId(checkId);
    }

    @Override
    public List<String> getNotCheckRfidListByCheckId(Long checkId) {
        return this.checkDetailRfidMapper.selectNotCheckRfidListByCheckId(checkId);
    }

}
