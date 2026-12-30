package com.ruoyi.shop.model.api.response.body;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetBrandCategoryDetailModel {

    @ApiModelProperty(value = "品牌的ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "品牌logo",example = "/profile/2021/03/29/70235d74-0cc2-415d-b70e-1a0d19d476af.png")
    private String logo;

    @ApiModelProperty(value = "品牌名称",example = "茅台")
    private String name;
}
