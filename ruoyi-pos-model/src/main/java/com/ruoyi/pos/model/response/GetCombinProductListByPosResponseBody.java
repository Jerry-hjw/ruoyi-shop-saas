package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosCombinProductModel;
import com.ruoyi.pos.model.PosNewProductModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetWarehouseResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetCombinProductListByPosResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总条数")
    private Long total;

    @ApiModelProperty(value = "套装商品列表")
    private List<PosCombinProductModel> posCombinProductModelList;

}
