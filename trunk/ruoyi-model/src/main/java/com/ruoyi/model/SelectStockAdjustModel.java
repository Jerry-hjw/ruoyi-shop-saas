package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockAdjust;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;


@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class SelectStockAdjustModel extends ErpStockAdjust {
    private String productName;
    private String productSku;
    private String unitName;
    private String warehouseName;
    private String warehouseSubName;
    private String stockAdjust;


}
