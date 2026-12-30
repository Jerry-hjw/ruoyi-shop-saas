package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockTransferDetail;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ErpStockTransferDetailModel extends ErpStockTransferDetail
        implements Serializable {

    private static final long serialVersionUID = 1L;

    private String productName;

    private String skuStockName;

    private String unitName;

    private Integer stockQuantity;

}
