package com.ruoyi.erp.tools;

import com.ruoyi.model.domain.ErpWarehouseProducts;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RfidStatusLogTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

//    @Autowired
//    private IErpRfidStatusLogService erpRfidStatusLogService;
//
//    @Autowired
//    private IErpWarehouseService erpWarehouseService;
//
//    @Autowired
//    private IErpSupplierService erpSupplierService;

    @Autowired
    private AsyncErpTools asyncErpTools;

    public Long save(ErpWarehouseProducts erpWarehouseProducts, String operate, Integer operateType, String originalId) {
        Long id = null;
        try {
            ErpWarehouseProducts erpWarehouseProducts1 = new ErpWarehouseProducts();
            BeanUtils.copyProperties(erpWarehouseProducts, erpWarehouseProducts1);
            this.asyncErpTools.save(erpWarehouseProducts1, operate, operateType, originalId);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }
        return id;
    }

    public void save(ErpWarehouseProducts erpWarehouseProducts, String operate, Integer operateType, String originalId, Long parentId) {
        try {
            ErpWarehouseProducts erpWarehouseProducts1 = new ErpWarehouseProducts();
            BeanUtils.copyProperties(erpWarehouseProducts, erpWarehouseProducts1);
            this.asyncErpTools.save(erpWarehouseProducts1, operate, operateType, originalId, parentId);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }

    }

}
