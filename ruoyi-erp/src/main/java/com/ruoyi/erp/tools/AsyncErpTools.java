package com.ruoyi.erp.tools;

import com.ruoyi.model.domain.ErpRfidStatusLog;
import com.ruoyi.model.domain.ErpSupplier;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.ShopProductErpModel;
import com.ruoyi.erp.service.IErpRfidStatusLogService;
import com.ruoyi.erp.service.IErpSupplierService;
import com.ruoyi.erp.service.IErpWarehouseService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class AsyncErpTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IErpRfidStatusLogService erpRfidStatusLogService;

    @Autowired
    private IErpWarehouseService erpWarehouseService;

    @Autowired
    private IErpSupplierService erpSupplierService;

    @Async
    public Long save(ErpWarehouseProducts erpWarehouseProducts, String operate, Integer operateType, String originalId) {
        Long id = null;
        try {
            Thread.sleep(2000);
            ErpRfidStatusLog erpRfidStatusLog = new ErpRfidStatusLog();
            ShopProductErpModel shopProduct = erpRfidStatusLogService.getProductById(erpWarehouseProducts.getProductId());
            ErpWarehouse erpWarehouse = erpWarehouseService.getById(erpWarehouseProducts.getWarehouseId());
            ErpSupplier erpSupplier = erpSupplierService.getById(erpWarehouseProducts.getSupplierId());
            if (erpSupplier != null) {
                erpRfidStatusLog.setSupplierName(erpSupplier.getName());
            }
            erpRfidStatusLog.setCreateTime(new Date());
            erpRfidStatusLog.setWarehouseProductId(erpWarehouseProducts.getId());
            erpRfidStatusLog.setProductName(shopProduct.getName());
            erpRfidStatusLog.setRfid(erpWarehouseProducts.getRfid());
            erpRfidStatusLog.setWarehouseName(erpWarehouse.getName());
            erpRfidStatusLog.setProductId(erpWarehouseProducts.getProductId());
            erpRfidStatusLog.setInPrice(erpWarehouseProducts.getInPrice());
            erpRfidStatusLog.setStatus(erpWarehouseProducts.getStatus());
            erpRfidStatusLog.setLiquidationStatus(erpWarehouseProducts.getLiquidationStatus());
            erpRfidStatusLog.setWarehouseProductType(erpWarehouseProducts.getWarehouseProductType());
            erpRfidStatusLog.setOperate(operate);
            erpRfidStatusLog.setOperateType(operateType);
            erpRfidStatusLog.setOriginalOrderId(originalId);
            erpRfidStatusLogService.save(erpRfidStatusLog);
            id = erpRfidStatusLog.getId();
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }
        return id;
    }

    @Async
    public void save(ErpWarehouseProducts erpWarehouseProducts, String operate, Integer operateType, String originalId, Long parentId) {
        try {
            Thread.sleep(2000);
            ErpRfidStatusLog erpRfidStatusLog = new ErpRfidStatusLog();
            ShopProductErpModel shopProduct = erpRfidStatusLogService.getProductById(erpWarehouseProducts.getProductId());
            ErpWarehouse erpWarehouse = erpWarehouseService.getById(erpWarehouseProducts.getWarehouseId());
            ErpSupplier erpSupplier = erpSupplierService.getById(erpWarehouseProducts.getSupplierId());
            if (erpSupplier != null) {
                erpRfidStatusLog.setSupplierName(erpSupplier.getName());
            }
            erpRfidStatusLog.setCreateTime(new Date());
            erpRfidStatusLog.setWarehouseProductId(erpWarehouseProducts.getId());
            erpRfidStatusLog.setProductName(shopProduct.getName());
            erpRfidStatusLog.setRfid(erpWarehouseProducts.getRfid());
            erpRfidStatusLog.setWarehouseName(erpWarehouse.getName());
            erpRfidStatusLog.setProductId(erpWarehouseProducts.getProductId());
            erpRfidStatusLog.setInPrice(erpWarehouseProducts.getInPrice());
            erpRfidStatusLog.setStatus(erpWarehouseProducts.getStatus());
            erpRfidStatusLog.setLiquidationStatus(erpWarehouseProducts.getLiquidationStatus());
            erpRfidStatusLog.setWarehouseProductType(erpWarehouseProducts.getWarehouseProductType());
            erpRfidStatusLog.setOperate(operate);
            erpRfidStatusLog.setOperateType(operateType);
            erpRfidStatusLog.setOriginalOrderId(originalId);
            erpRfidStatusLog.setParentId(parentId);
            erpRfidStatusLogService.save(erpRfidStatusLog);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }

    }

}
