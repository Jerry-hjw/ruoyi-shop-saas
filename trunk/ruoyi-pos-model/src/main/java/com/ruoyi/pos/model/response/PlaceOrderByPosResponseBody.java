package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.InvalidRfidModel;
import com.ruoyi.pos.model.PosOrderListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetWarehouseResponseBody
 *
 * @author ruoyi
 */
@Data
public class PlaceOrderByPosResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总条数")
    private String orderSn;

    @ApiModelProperty(value = "匹配不成功的RFID列表")
    private List<InvalidRfidModel> invalidRfidModelList;

}
