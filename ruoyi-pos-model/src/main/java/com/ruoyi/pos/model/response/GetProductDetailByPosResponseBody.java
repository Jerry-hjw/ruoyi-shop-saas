package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosProductListModel;
import com.ruoyi.pos.model.PosWarehouseModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * GetWarehouseResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetProductDetailByPosResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品列表")
    List<PosProductListModel> posProductListModelList;

}
