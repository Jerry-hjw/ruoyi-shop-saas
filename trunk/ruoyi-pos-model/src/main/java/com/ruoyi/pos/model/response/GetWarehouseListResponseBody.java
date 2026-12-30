package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosWarehouseModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetWarehouseResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetWarehouseListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "仓库列表")
    private List<PosWarehouseModel> warehouseModelList;

}
