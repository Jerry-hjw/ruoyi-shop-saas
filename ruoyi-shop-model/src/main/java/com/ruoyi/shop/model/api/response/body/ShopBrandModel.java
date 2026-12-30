package com.ruoyi.shop.model.api.response.body;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel
public class ShopBrandModel {

    /**
     * ID
     */
    @ApiModelProperty(value = "品牌唯一标识", example = "id")
    private Long id;

    /**
     * LOGO
     */
    @ApiModelProperty(value = "品牌logo", example = "logo")
    private String logo;

    /**
     * H5图片
     */
    @ApiModelProperty(value = "H5图片", example = "pic")
    private String pic;

    /**
     * PC图片
     */
    @ApiModelProperty(value = "PC图片", example = "pcPic")
    private String pcPic;

    /**
     * 品牌名称
     */
    @ApiModelProperty(value = "商品名称")
    private String name;

    /**
     * 品牌商品数量
     */
    @ApiModelProperty(name = "商品数量")
    private Long productCount;

}
