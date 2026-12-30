package com.ruoyi.model;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 【供应商月结清算】对象 erp_supplier_monthly_settle
 *
 * @author ruoyi
 * @date 2021-10-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_supplier_monthly_settle")
@KeySequence(value = "seq_erp_supplier_monthly_settle")
public class ErpSupplierMonthlySettleModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private Long productId;

    private Integer productType;

    private Long skuStockId;

    private Long supplierId;

    private BigDecimal inPrice;

    private Date receiveTime;

    private Long warehouseProductsId;

    private BigDecimal productPrice;

    /**
     * 是否套装单品
     */
    private Boolean isSingle;

    private Long combineProductId;

    private Long combineWarehouseProductsId;

}
