package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetPayTypeRequestBody extends RequestBody {

    private Integer warehouseType;

    private Long id;

}
