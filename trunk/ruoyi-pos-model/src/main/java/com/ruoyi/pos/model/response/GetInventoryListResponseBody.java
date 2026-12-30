package com.ruoyi.pos.model.response;

import java.util.List;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosInventoryModel;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 同步库存
 *
 * @author zhengyu
 */
@Data
public class GetInventoryListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "库存列表")
    private List<PosInventoryModel> inventoryList;

    @ApiModelProperty(value = "库存记录总条数")
    private Long total;

}
