package com.ruoyi.shop.model.api.request.body.product;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetProductByKeywordRequestBody extends RequestBody {

    @ApiModelProperty(value = "关键字", example = "手机")
    private String keyword;

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "是否为点击搜索按钮", required = true, example = "0")
    private Integer type;

    @ApiModelProperty(value = "是否按销量排序", required = true, example = "true")
    private Boolean isSortBySales;

    /**
     * null 不按銷量排序
     * true     asc
     * false    desc
     */
    @ApiModelProperty(value = "是否按销量小到大排序", required = true, example = "true")
    private Boolean isSortByPriceAsc;
}
