package com.ruoyi.pos.tools;

import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.domain.ErpWarehouseProductsAreaItem;
import com.ruoyi.erp.form.ErpInventoryForm;
import com.ruoyi.erp.form.ErpWarehouseProductsQueryForm;
import com.ruoyi.erp.form.WarehouseProductAreaQueryForm;
import com.ruoyi.model.ErpInventoryModel;
import com.ruoyi.model.ErpSubInventoryModel;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpSubInventoryService;
import com.ruoyi.erp.service.IErpWarehouseProductsAreaItemService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.pos.model.PosInventoryModel;
import com.ruoyi.pos.model.WarehouseProductsAreaItemModel;
import com.ruoyi.pos.model.request.GetInventoryListRequestBody;
import com.ruoyi.pos.model.request.GetRfidListRequestBody;
import com.ruoyi.pos.model.request.GetWarehouseProductsAreaItemRequestBody;
import com.ruoyi.pos.utils.PosCommonUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 同步数据工具
 * @author zhengyhu
 */
@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PosSynchronizationDataTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IErpInventoryService erpInventoryService;

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    private final IErpWarehouseProductsAreaItemService erpWarehouseProductsAreaItemService;

    private final IErpSubInventoryService erpSubInventoryService;

    public TableDataInfo getInventoryList(GetInventoryListRequestBody requestBody ) {
        if (requestBody == null) {
            return null;
        }
        ErpInventoryForm queryForm = new ErpInventoryForm();
        queryForm.setPageSize(requestBody.getPageSize() == null ? 10 : requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage() == null ? 0 : requestBody.getCurrentPage());
        queryForm.setWarehouseId(requestBody.getWarehouseId());
        queryForm.setUpdateTime(requestBody.getUpdateTime());

        List<ErpInventoryModel> list = erpInventoryService.selectListForPos(queryForm);

        List<PosInventoryModel> resultList = new ArrayList<>();

        TableDataInfo rspData = new TableDataInfo();
        if (CollectionUtils.isEmpty(list)) {
        	return rspData;
        } else {
        	PosInventoryModel model;
        	for (ErpInventoryModel record : list) {
        		model = new PosInventoryModel();
        		BeanUtils.copyProperties(record, model);
        		model.setSaleQuantity(record.getSalesInventory() == null?0:record.getSalesInventory());
        		model.setProductSku(PosCommonUtil.getSpecStringBySpData(record.getProductSku()));
        		resultList.add(model);
        	}
        	rspData.setRows(resultList);
    		rspData.setTotal(new PageInfo(list).getTotal());
        }


        return rspData;
    }

    public TableDataInfo getRfidList(GetRfidListRequestBody requestBody ) {
        if (requestBody == null) {
            return null;
        }
        ErpWarehouseProductsQueryForm queryForm = new ErpWarehouseProductsQueryForm();
        queryForm.setPageSize(requestBody.getPageSize() == null ? 10 : requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage() == null ? 1 : requestBody.getCurrentPage());
        queryForm.setWarehouseId(requestBody.getWarehouseId());
        if (requestBody.getWarehouseSubId() != null) {
            queryForm.setWarehouseSubId(requestBody.getWarehouseSubId());
        }
        queryForm.setUpdateTime(requestBody.getUpdateTime());

        List<ErpWarehouseProducts> list =  erpWarehouseProductsService.selectRfidList(queryForm);
        erpWarehouseProductsService.countRfidList(queryForm);

        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(erpWarehouseProductsService.countRfidList(queryForm));

        return rspData;
    }

    public TableDataInfo getWarehouseProductAreaList(GetWarehouseProductsAreaItemRequestBody requestBody) {
        if (requestBody == null) {
            return null;
        }
        WarehouseProductAreaQueryForm queryForm = new WarehouseProductAreaQueryForm();
        if (requestBody.getCurrentPage() == null || requestBody.getCurrentPage() == 0) {
            requestBody.setCurrentPage(1);
        }
        queryForm.setPageSize(requestBody.getPageSize() == null ? 10 : requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        queryForm.setWarehouseId(requestBody.getWarehouseId());
        queryForm.setUpdateTime(requestBody.getUpdateTime());
        if (requestBody.getSubWarehouseId() == null) {
            queryForm.setSubWarehouseId(requestBody.getSubWarehouseId());
        }
        TableDataInfo tableDataInfo = new TableDataInfo();
        List<ErpWarehouseProductsAreaItem> list = erpWarehouseProductsAreaItemService.getList(queryForm);
        tableDataInfo.setRows(list);
        tableDataInfo.setTotal(erpWarehouseProductsAreaItemService.countList(queryForm));
        return tableDataInfo;
    }

    public List<WarehouseProductsAreaItemModel> buildAreaItemModels(List<ErpWarehouseProductsAreaItem> list) {
        List<WarehouseProductsAreaItemModel> modelList = new ArrayList<>(list.size());
        for (ErpWarehouseProductsAreaItem item : list) {
            WarehouseProductsAreaItemModel model = new WarehouseProductsAreaItemModel();
            model.setId(item.getId());
            model.setWarehouseId(item.getWarehouseId());
            model.setSubWarehouseId(item.getSubWarehouseId());
            model.setName(item.getName());
            model.setParentId(item.getParentId());
            model.setSort(item.getSort());
            model.setUpdateTime(item.getUpdateTime());
            modelList.add(model);
        }
        return modelList;
    }

    public TableDataInfo getSubInventoryList(GetInventoryListRequestBody requestBody) {
        if (requestBody == null) {
            return null;
        }
        ErpInventoryForm queryForm = new ErpInventoryForm();
        queryForm.setPageSize(requestBody.getPageSize() == null ? 10 : requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage() == null ? 0 : requestBody.getCurrentPage());
        queryForm.setWarehouseId(requestBody.getWarehouseId());
        queryForm.setUpdateTime(requestBody.getUpdateTime());

        queryForm.setWarehouseSubId(requestBody.getWarehouseSubId());
        List<ErpSubInventoryModel> list = erpSubInventoryService.selectListForPos(queryForm);


        List<PosInventoryModel> resultList = new ArrayList<>();

        TableDataInfo rspData = new TableDataInfo();
        if (CollectionUtils.isEmpty(list)) {
            return rspData;
        } else {
            PosInventoryModel model;
            for (ErpSubInventoryModel record : list) {
                model = new PosInventoryModel();
                BeanUtils.copyProperties(record, model);
                model.setSaleQuantity(record.getSalesInventory() == null?0:record.getSalesInventory());
                model.setProductSku(PosCommonUtil.getSpecStringBySpData(record.getProductSku()));
                resultList.add(model);
            }
            rspData.setRows(resultList);
            rspData.setTotal(new PageInfo(list).getTotal());
        }


        return rspData;
    }
}
