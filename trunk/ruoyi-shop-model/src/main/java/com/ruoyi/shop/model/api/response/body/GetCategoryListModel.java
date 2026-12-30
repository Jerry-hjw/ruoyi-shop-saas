package com.ruoyi.shop.model.api.response.body;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;

public class GetCategoryListModel {

    /** 商品类别ID */
    @ApiModelProperty(value = "id",example = "1")
    private Long id;

    /** 商品类别名称 */
    @ApiModelProperty(value = "商品类别名称",example = "保健")
    private String name;

    /** 类别图标 */
    @ApiModelProperty(value = "类别图标",example = "baojian.icon")
    private String icon;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
