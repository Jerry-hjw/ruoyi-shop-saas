package com.ruoyi.smc.model.response;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcProductListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
@Data
public class ActivityProductListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品列表")
    List<SmcProductListModel> productList;

    @ApiModelProperty(value = "列表总数")
    Long total;

}
