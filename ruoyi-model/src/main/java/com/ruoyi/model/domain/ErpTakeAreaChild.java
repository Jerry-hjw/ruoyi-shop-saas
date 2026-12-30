package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 【请填写功能名称】对象 erp_take_area_child
 *
 * @author ruoyi
 * @date 2021-06-02
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_take_area_child")
@KeySequence(value = "seq_erp_take_area_child")
public class ErpTakeAreaChild implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 地区名
     */
    @Excel(name = "地区名")
    private String name;

    /**
     * 父级地区id
     */
    @Excel(name = "父级地区id")
    private Long fatherId;

    /**
     * 具体提货地址
     */
    @Excel(name = "具体提货地址")
    private String detailArea;

    /**
     * 地址地图路径
     */
    @Excel(name = "地址地图路径")
    private String mapPath;

    /**
     * 联系电话
     */
    @Excel(name = "联系电话")
    private String phone;
}
