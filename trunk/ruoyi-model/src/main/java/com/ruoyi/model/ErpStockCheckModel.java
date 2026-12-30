package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockCheck;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * 盘点单Model
 */
@Data
@ToString
public class ErpStockCheckModel extends ErpStockCheck implements Serializable {

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 子仓库ID
     */
    private String warehouseSubName;

    /**
     * 盘点人
     */
    private String operatorName;

    /**
     * 审核人
     */
    private String approverName;

}
