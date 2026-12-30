package com.ruoyi.model.api.v1.response.body.foreign;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ForeignGetWarehouseDetailResponseBody extends ResponseBody {


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 仓库名称
     */
    @Excel(name = "仓库名称")
    @ApiModelProperty(value = "仓库名称")
    private String name;

    /**
     * 地区ID
     */
    @Excel(name = "地区ID")
    @ApiModelProperty(value = "地区ID")
    private Integer areaId;

    /**
     * 仓库描述
     */
    @Excel(name = "仓库描述")
    @ApiModelProperty(value = "仓库描述")
    private String remark;

    /**
     * 仓库类型：0->保税仓；1->国内仓；2->海外仓
     */
    @Excel(name = "仓库类型：0->保税仓；1->国内仓；2->海外仓")
    @ApiModelProperty(value = "仓库类型：0->保税仓；1->国内仓；2->海外仓")
    private Integer type;

    /**
     * 状态：0->停用；1->有效
     */
    @Excel(name = "状态：0->停用；1->有效")
    @ApiModelProperty(value = "状态：0->停用；1->有效")
    private Integer status;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 仓库描述
     */
    @Excel(name = "仓库地址")
    @ApiModelProperty(value = "仓库地址")
    private String address;

    /**
     * 仓库描述
     */
    @Excel(name = "联系人")
    @ApiModelProperty(value = "联系人")
    private String contactsName;

    /**
     * 联系电话
     */
    @Excel(name = "联系电话")
    @ApiModelProperty(value = "联系电话")
    private String contactsTel;

    @Excel(name = "Email")
    @ApiModelProperty(value = "Email")
    private String email;

    /**
     * 仓库编码
     */
    @Excel(name = "仓库编码")
    @ApiModelProperty(value = "仓库编码")
    private String code;

}
