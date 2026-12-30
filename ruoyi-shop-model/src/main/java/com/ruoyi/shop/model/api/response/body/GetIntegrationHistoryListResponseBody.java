package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetIntegrationHistoryListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "当前积分", example = "1000000")
    private Long currentIntegration;

    @ApiModelProperty(value = "会员等级")
    private String level;

    @ApiModelProperty(value = "会员等级说明")
    private String levelNote;

    @ApiModelProperty(value = "历史积分")
    private Integer historyIntegration;

    @ApiModelProperty(value = "距离下一等级所需积分")
    private Integer needIntegration;

    @ApiModelProperty(value = "消费折扣")
    private BigDecimal discountRate;

    @ApiModelProperty(value = "积分回馈倍率")
    private BigDecimal returnTimes;

    @ApiModelProperty(value = "历史积分列表", example = "")
    List<IntegrationHistoryModel> integrationHistoryModelList;

    @ApiModelProperty(value = "总记录数", example = "50")
    Long total;

}
