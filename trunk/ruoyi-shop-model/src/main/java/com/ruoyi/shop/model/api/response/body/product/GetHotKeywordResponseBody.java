package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetHotKeywordResponseBody extends ResponseBody {

    @ApiModelProperty(value = "关键字列表")
    private List<String> keywords;

    @ApiModelProperty(value = "当前用户ID")
    private Long memberId;

}
