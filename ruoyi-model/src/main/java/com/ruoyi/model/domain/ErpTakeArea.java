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
import java.util.Date;

/**
 * 【请填写功能名称】对象 erp_take_area
 *
 * @author ruoyi
 * @date 2021-06-02
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_take_area")
@KeySequence(value = "seq_erp_take_area")
public class ErpTakeArea implements Serializable {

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
     * 创建时间
     */
    private Date createTime;

    /**
     * 地区地图路径
     */
    private String mapPath;
}
