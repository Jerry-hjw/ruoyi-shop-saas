package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class SetOrderNoteRequestBody extends RequestBody {

    @ApiModelProperty(value = "订单备注",example = "多放辣")
    private String note;

}
