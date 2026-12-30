package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.ShopSkuStockModel;
import com.ruoyi.model.domain.ErpSubInventory;
import com.ruoyi.erp.form.ErpInventoryForm;
import com.ruoyi.erp.mapper.ErpSubInventoryMapper;
import com.ruoyi.model.ErpSubInventoryModel;
import com.ruoyi.erp.service.IErpSubInventoryHistoryService;
import com.ruoyi.erp.service.IErpSubInventoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2022-06-27
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpSubInventoryServiceImpl extends ServiceImpl<ErpSubInventoryMapper, ErpSubInventory> implements IErpSubInventoryService {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final IErpSubInventoryHistoryService subInventoryHistoryService;
    @Override
    public List<ErpSubInventoryModel> selectList(ErpSubInventoryModel erpInventory) {

        List<ErpSubInventoryModel> list = baseMapper.selectInventoryList(erpInventory);

        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }

        for (ErpSubInventoryModel model : list) {
            if (model.getSkuStockId() != null) {
                ShopSkuStockModel skuInfo = baseMapper.getSubInventorySkuPrice(model.getSkuStockId());
                if (skuInfo != null) {
                    model.setProductPrice(skuInfo.getPrice());
                    model.setAgentPrice(skuInfo.getAgentPrice());
                    model.setSecAgentPrice(skuInfo.getSecAgentPrice());
                    model.setRegionalAgentPrice(skuInfo.getRegionalAgentPrice());
                    model.setProvincialAgentPrice(skuInfo.getProvincialAgentPrice());
                }
            }
            if (model.getCombineStock() != null && model.getCombineStock() > 0) {
                if (model.getUnitCost() != null) {
                    model.setSingleCostPrice(model.getUnitCost().divide(new BigDecimal(model.getCombineStock()), 2, RoundingMode.HALF_UP));
                }
            }
        }

        return list;
    }

    @Override
    public List<ErpSubInventoryModel> selectListForPos(ErpInventoryForm queryForm) {
        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        ErpSubInventoryModel erpSubInventoryModel = new ErpSubInventoryModel();
        erpSubInventoryModel.setWarehouseId(queryForm.getWarehouseId());
        erpSubInventoryModel.setWarehouseSubId(queryForm.getWarehouseSubId());
        erpSubInventoryModel.setUpdateItmeStr(queryForm.getUpdateTime());
        List<ErpSubInventoryModel> list = baseMapper.selectInventoryListForPos(erpSubInventoryModel);


        if (CollectionUtils.isEmpty(list)) {
            return null;
        }

        for (ErpSubInventoryModel model : list) {
            if (model.getSkuStockId() != null) {
                ShopSkuStockModel skuInfo = baseMapper.getSubInventorySkuPrice(model.getSkuStockId());
                if (skuInfo != null) {
                    model.setProductPrice(skuInfo.getPrice());
                    model.setAgentPrice(skuInfo.getAgentPrice());
                    model.setSecAgentPrice(skuInfo.getSecAgentPrice());
                }
            }
        }
        return list;
    }

    @Override
    public ErpSubInventory getSubInventory(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpSubInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpSubInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpSubInventory::getWarehouseSubId, warehouseSubId);
        lqw.eq(ErpSubInventory::getProductId, productId);
        if (skuStockId == null) {
            lqw.isNull(ErpSubInventory::getSkuStockId);
        } else {
            lqw.eq(ErpSubInventory::getSkuStockId, skuStockId);
        }

        return this.getOne(lqw);
    }

    /*@Override
    public List<ErpSubInventory> getInventory(Long warehouseSubId, Long productId, Long skuStockId) {
        return erpSubInventoryMapper.getInventory(warehouseSubId, productId, skuStockId);
    }*/

    @Override
    public Integer getAvailableStock(Long warehouseSubId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpSubInventory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpSubInventory::getWarehouseSubId, warehouseSubId);
        queryWrapper.eq(ErpSubInventory::getProductId, productId);
        if (skuStockId != null) {
            queryWrapper.eq(ErpSubInventory::getSkuStockId, skuStockId);
        }
        return this.getOne(queryWrapper).getStockQuantity();
    }

    @Override
    public ErpSubInventory getUnitCostAndStockQty(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId) {

        return baseMapper.getUnitCostAndStockQty(warehouseId, warehouseSubId, productId, skuStockId);
    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    @Transactional(rollbackFor = Exception.class)
    public void updateErpSubInventoryAndHistory(Long warehouseSubId, Integer sales, Long warehouseId, Long productId, Long skuStockId, int flag) {
        //检查子仓库是否存在此记录
        ErpSubInventory subInventory = getSubInventory(warehouseId, warehouseSubId, productId, skuStockId);
        if (flag == 1) {
            if (subInventory.getStockQuantity()<sales){
                log.error("产品："+productId+" 规格："+skuStockId+" 在仓库："+warehouseId+" 子仓库："+warehouseSubId+" 可用库存为"+subInventory.getStockQuantity());
                log.error("产品："+productId+" 规格："+skuStockId+" 本次增加的可销售数为"+subInventory.getStockQuantity());
                throw  new RuntimeException("系统错误，请和系统管理员联系！");
            }
            //子库存流水
            subInventoryHistoryService.saveAddSalesInventoryHistory(subInventory,sales);
            subInventory.setStockQuantity(subInventory.getStockQuantity() - sales);
            subInventory.setLockQuantity(subInventory.getLockQuantity() + sales);
            if (subInventory.getSalesInventory() == null) {
                subInventory.setSalesInventory(0);
            }
            Integer qty = (subInventory.getSalesInventory() == null ? 0 : subInventory.getSalesInventory()) + sales;
            subInventory.setSalesInventory(qty);
            updateById(subInventory);


        } else {
            //增加可用库存
            Integer absSalesInventory = Math.abs(sales);
            if (subInventory.getLockQuantity()<absSalesInventory){
                log.error("产品："+productId+" 规格："+skuStockId+" 在仓库："+warehouseId+" 子仓库："+warehouseSubId+" 冻结库存为"+subInventory.getLockQuantity());
                log.error("产品："+productId+" 规格："+skuStockId+" 本次减少的可销售数为"+absSalesInventory);
                throw  new RuntimeException("系统错误，请和系统管理员联系！");
            }
            subInventoryHistoryService.saveReduceSalesInventory(subInventory,absSalesInventory);
            subInventory.setStockQuantity(subInventory.getStockQuantity() + absSalesInventory);
            subInventory.setLockQuantity(subInventory.getLockQuantity() - absSalesInventory);

            Integer qty = (subInventory.getSalesInventory() == null ? 0 : subInventory.getSalesInventory()) - absSalesInventory;
            subInventory.setSalesInventory(qty <= 0 ? 0 : qty);
            updateById(subInventory);
        }
    }

}
