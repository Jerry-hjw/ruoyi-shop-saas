package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 仓库对象 erp_warehouse
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_warehouse")
@KeySequence(value = "seq_erp_warehouse")
public class ErpWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 仓库名称
     */
    @Excel(name = "仓库名称")
    private String name;

    /**
     * 地区ID
     */
    @Excel(name = "地区ID")
    private Integer areaId;

    /**
     * 仓库描述
     */
    @Excel(name = "仓库描述")
    private String remark;

    /**
     * 仓库类型：0->保税仓；1->国内仓；2->海外仓
     */
    @Excel(name = "仓库类型：0->保税仓；1->国内仓；2->海外仓")
    private Integer type;

    /**
     * 状态：0->停用；1->有效
     */
    @Excel(name = "状态：0->停用；1->有效")
    private Integer status;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 仓库描述
     */
    @Excel(name = "仓库地址")
    private String address;

    /**
     * 仓库描述
     */
    @Excel(name = "联系人")
    private String contactsName;

    /**
     * 联系电话
     */
    @Excel(name = "联系电话")
    private String contactsTel;

    @Excel(name = "Email")
    private String email;

    /**
     * 仓库编码
     */
    @Excel(name = "仓库编码")
    private String code;
}
