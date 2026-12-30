package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

@Data
public class GetCommentsListRequestBody extends RequestBody {

    private Integer currentPage;

    private Integer pageSize;

    private Long productId;

    private Integer warehouseType;
}
