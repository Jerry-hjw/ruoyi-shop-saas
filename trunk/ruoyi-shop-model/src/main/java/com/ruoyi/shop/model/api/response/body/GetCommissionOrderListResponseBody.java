package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetCommissionOrderListResponseBody extends ResponseBody {

    private List<CommissionOrderDetailModel> commissionOrderDetailModelList;
}
