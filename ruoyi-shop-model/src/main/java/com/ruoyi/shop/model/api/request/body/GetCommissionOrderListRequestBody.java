package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

import java.util.Date;

@Data
public class GetCommissionOrderListRequestBody extends RequestBody {

    private String beginTime;

    private String endTime;

}
