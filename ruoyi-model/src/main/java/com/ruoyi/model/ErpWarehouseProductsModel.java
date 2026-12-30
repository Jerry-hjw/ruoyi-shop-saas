package com.ruoyi.model;

import com.ruoyi.model.domain.ErpWarehouseProducts;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * ErpWarehouseProducts model
 *
 * @author ruoyi
 * @date 2021-04-08
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ErpWarehouseProductsModel extends ErpWarehouseProducts implements Serializable {

    private static final long serialVersionUID = 1L;

    private String warehouseName;

    private String warehouseSubName;

    private String productName;

    @ApiModelProperty(value = "品牌ID", example = "1")
    private Long brandId;

    @ApiModelProperty(value = "产品分类ID", example = "1")
    private Long productCategoryId;

    @ApiModelProperty(value = "价格", example = "1000")
    private BigDecimal price;
}
