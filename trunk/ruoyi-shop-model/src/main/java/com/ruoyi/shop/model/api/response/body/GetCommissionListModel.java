package com.ruoyi.shop.model.api.response.body;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class GetCommissionListModel {

    private Long id;

    private Long distributorId;

    private Integer project;

    private BigDecimal depositedAmount;

    private BigDecimal withdrawAmount;

    private Integer type;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @TableField(exist = false)
    private String originalNo;

    @TableField(exist = false)
    private String remark;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

}
