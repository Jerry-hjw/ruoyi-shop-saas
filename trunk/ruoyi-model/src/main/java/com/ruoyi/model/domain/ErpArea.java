package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 商城地区对象 erp_area
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_area")
@KeySequence(value = "seq_erp_area")
public class ErpArea implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 区域名称
     */
    @Excel(name = "区域名称")
    private String name;

    /**
     * 上一级名称ID（0=>一级分类）
     */
    @Excel(name = "上一级名称ID", readConverterExp = "0==>一级分类")
    private Long parentId;

    /**
     * 区域等级（0 => 国家 、1=>省份、2=>城市、3=>区县）
     */
    @Excel(name = "区域等级", readConverterExp = "0=,==>,国=家,、=1=>省份、2=>城市、3=>区县")
    private Long level;

    /**
     * 创建时间
     */
    private Date createTime;

    @TableField(exist = false)
    private Boolean disabled;
}
