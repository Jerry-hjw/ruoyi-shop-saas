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
 * 计量单位对象 erp_unit
 *
 * @author ruoyi
 * @date 2021-04-08
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_unit")
@KeySequence(value = "seq_erp_unit")
public class ErpUnit implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 单位名称（支持多单位，例：个,箱(1:12)）
     */
    @Excel(name = "单位名称", readConverterExp = "支=持多单位，例：个,箱(1:12)")
    private String name;

    /**
     * 基础单位（例：个）
     */
    @Excel(name = "基础单位", readConverterExp = "例=：个")
    private String basicUnit;

    /**
     * 副单位（例：箱）
     */
    @Excel(name = "副单位", readConverterExp = "例=：箱")
    private String otherUnit;

    /**
     * 比例（例：12，即1:12）
     */
    @Excel(name = "比例", readConverterExp = "例=：12，即1:12")
    private Long ratio;

    /**
     * 删除状态：0->未删除；1->已删除
     */
    @Excel(name = "删除状态：0->未删除；1->已删除")
    private Integer deleteStatus;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
