package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.SourceTypeEnums;
import com.ruoyi.model.domain.ErpSubInventory;
import com.ruoyi.model.domain.ErpSubInventoryHistory;
import com.ruoyi.erp.mapper.ErpSubInventoryHistoryMapper;
import com.ruoyi.model.ErpSubInventoryHistoryModel;
import com.ruoyi.erp.service.IErpSubInventoryHistoryService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

/**
 * 子仓库库存 Service业务层处理
 *
 * @author ruoyi
 * @date 2022-06-27
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpSubInventoryHistoryServiceImpl extends ServiceImpl<ErpSubInventoryHistoryMapper, ErpSubInventoryHistory> implements IErpSubInventoryHistoryService {

//    private static final Logger log = LoggerFactory.getLogger(ErpSubInventoryHistoryServiceImpl.class);



    @Override
    public List<ErpSubInventoryHistoryModel> selectList(ErpSubInventoryHistoryModel erpInventoryHistory) {
        if (StringUtils.isNotBlank(erpInventoryHistory.getCreateTimeBegin())) {
            erpInventoryHistory.setCreateTimeBegin(erpInventoryHistory.getCreateTimeBegin() + " 00:00:00");
        }
        if (StringUtils.isNotBlank(erpInventoryHistory.getCreateTimeEnd())) {
            erpInventoryHistory.setCreateTimeEnd(erpInventoryHistory.getCreateTimeEnd() + " 23:59:59");
        }
        List<ErpSubInventoryHistoryModel> historyModelList = baseMapper.selectInventoryHistoryList(erpInventoryHistory);
        historyModelList.forEach(model -> {
            if (model.getCombineStock() != null && model.getCombineStock() > 0) {
                if (model.getUnitCost() != null) {
                    model.setSingleCostPrice(model.getUnitCost().divide(new BigDecimal(model.getCombineStock()), 2, RoundingMode.HALF_UP));
                }
            }
        });
        return historyModelList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAddSalesInventoryHistory(ErpSubInventory subInventory, Integer salesInventory) {
        ErpSubInventoryHistory inventoryHistory = new ErpSubInventoryHistory();
        inventoryHistory.setWarehouseId(subInventory.getWarehouseId());
        inventoryHistory.setWarehouseSubId(subInventory.getWarehouseSubId());
        inventoryHistory.setProductId(subInventory.getProductId());
        inventoryHistory.setSkuStockId(subInventory.getSkuStockId());

        inventoryHistory.setSourceType(SourceTypeEnums.ADD_SALES_INVENTORY.getCode());
        //变动前数量
        inventoryHistory.setBeforeQuantity(subInventory.getStockQuantity());
        //变动数量
        inventoryHistory.setChangeQuantity(salesInventory);
        //冻结前数量
        inventoryHistory.setLockBeforeQuantity(subInventory.getLockQuantity());
        //冻结变动数量
        inventoryHistory.setLockChangeQuantity(salesInventory);
        //变动后数量
        inventoryHistory.setAfterQuantity(subInventory.getStockQuantity()-salesInventory);
        //冻结变动后数量
        inventoryHistory.setLockAfterQuantity(subInventory.getLockQuantity()+salesInventory);
        inventoryHistory.setUnitId(subInventory.getUnitId());
        inventoryHistory.setCreateTime(new Date());
        save(inventoryHistory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveReduceSalesInventory(ErpSubInventory subInventory, Integer absSalesInventory) {
        ErpSubInventoryHistory inventoryHistory = new ErpSubInventoryHistory();

        inventoryHistory.setWarehouseId(subInventory.getWarehouseId());
        inventoryHistory.setWarehouseSubId(subInventory.getWarehouseSubId());
        inventoryHistory.setProductId(subInventory.getProductId());
        inventoryHistory.setSkuStockId(subInventory.getSkuStockId());
        inventoryHistory.setSourceType(SourceTypeEnums.REDUCE_SALES_INVENTORY.getCode());
        //变动前数量
        inventoryHistory.setBeforeQuantity(subInventory.getStockQuantity());
        //变动数量
        inventoryHistory.setChangeQuantity(absSalesInventory);
        //变动后数量
        inventoryHistory.setAfterQuantity(subInventory.getStockQuantity()+absSalesInventory);
        //冻结前数量
        inventoryHistory.setLockBeforeQuantity(subInventory.getLockQuantity());
        //冻结变动数量
        inventoryHistory.setLockChangeQuantity(absSalesInventory);
        //冻结变动后数量
        inventoryHistory.setLockAfterQuantity(subInventory.getLockQuantity()-absSalesInventory);
        inventoryHistory.setUnitId(subInventory.getUnitId());
        inventoryHistory.setCreateTime(new Date());

        save(inventoryHistory);
    }

}
