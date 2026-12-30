package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetOrderListRequestBody
 */
@Data
public class PromoterOrderListRequestBody extends RequestBody {

    @ApiModelProperty(value = "促销员ID", required = true, example = "77d53291b42e452b91bcca253cca0f54")
    private String promoterId;

    @ApiModelProperty(value = "状态", required = true, example = "订单状态（0待付款 1待发货 2已发货 3已收货 4已取消 5已完成 6已退款）")
    private Integer[] status;

    @ApiModelProperty(value = "开始时间", required = true, example = "2022-01-01")
    private String startTime;

    @ApiModelProperty(value = "结束时间", required = true, example = "2022-01-02")
    private String endTime;

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "下单人手机号", example = "0001")
    private String searchValue;

}
