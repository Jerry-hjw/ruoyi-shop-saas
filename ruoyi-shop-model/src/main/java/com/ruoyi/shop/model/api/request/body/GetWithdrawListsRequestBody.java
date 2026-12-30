package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

@Data
public class GetWithdrawListsRequestBody extends RequestBody {

    private Integer currentPage;

    private Integer pageSize;

    private Integer status;

    private String start;

    private String end;
}
