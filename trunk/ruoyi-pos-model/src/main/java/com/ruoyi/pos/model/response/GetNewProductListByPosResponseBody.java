package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosNewProductModel;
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
public class GetNewProductListByPosResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总条数")
    private Long total;

    @ApiModelProperty(value = "商品列表")
    private List<PosNewProductModel> posNewProductModelList;

}
