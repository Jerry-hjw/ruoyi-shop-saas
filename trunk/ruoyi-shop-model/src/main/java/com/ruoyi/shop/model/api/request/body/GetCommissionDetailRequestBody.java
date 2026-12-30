package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

@Data
public class GetCommissionDetailRequestBody extends RequestBody {

    private Long id;

    private Boolean isWithdraw;

    private String type;

}
