package com.ruoyi.model;

import com.ruoyi.model.domain.ErpConstitute;
import lombok.Data;

@Data
public class CombinModel extends ErpConstitute {
    private String warehouseName;//仓库

    private String warehouseSubName;//子仓库

    private String productName;//组合商品名称

    private String unitName;//组合单位名称

    private String warehouseType;

    private String createName;

    /**
     * 原组装数量
     */
    private Integer oldQty;

}
