package com.ruoyi.model;

import com.ruoyi.model.domain.ErpCompositeDisassemble;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 复合商品拆装单Model
 */
@Data
public class ErpCompositeDisassembleModel extends ErpCompositeDisassemble {

    private String warehouseName;

    private String warehouseSubName;

    private String productName;

    private String skuName;

    private String productCode;

    private String rfid;

    private Long supplierId;

    private BigDecimal purchasePrice;

}
