package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SearchProductRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量", example = "6", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1", required = true)
    private Integer currentPage;

    @ApiModelProperty(value = "仓库类型", example = "0->保税仓；1->国内仓； 2->海外仓", required = true)
    private Integer[] warehouseType;

    @ApiModelProperty(value = "是否按综合排序", example = "true")
    private Boolean sortByComprehensive;

    @ApiModelProperty(value = "是否按销量降序", example = "true")
    private Boolean isSortBySalesDesc;

    @ApiModelProperty(value = "是否按价格升序", example = "true")
    private Boolean isSortByPriceAsc;

    @ApiModelProperty(value = "是否按新品降序")
    private Boolean isSortByCreateTimeDesc;

    @ApiModelProperty(value = "查询值", example = "酒")
    private String searchValue;

    @ApiModelProperty(value = "品牌ID", example = "[0,1]")
    private Long[] brandId;

    @ApiModelProperty(value = "分类ID", example = "[0, 1]")
    private Long[] categoryId;

    @ApiModelProperty(value = "最低价", example = "0")
    private BigDecimal minPrice;

    @ApiModelProperty(value = "最高价", example = "10000")
    private BigDecimal maxPrice;

}
