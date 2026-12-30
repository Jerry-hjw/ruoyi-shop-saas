package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetArticleContentResponseBody extends ResponseBody {

    @ApiModelProperty(value = "文章類型")
    private Integer type;

    @ApiModelProperty(value = "文章標題")
    private String title;

    @ApiModelProperty(value = "文章內容")
    private String content;

}
