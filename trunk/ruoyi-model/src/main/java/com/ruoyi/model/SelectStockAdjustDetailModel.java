package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockAdjustDetail;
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
public class SelectStockAdjustDetailModel extends ErpStockAdjustDetail {
    private String productName;
    private String productSku;
    private Long unitId;
    private String unitName;
    private String warehouseName;

}
