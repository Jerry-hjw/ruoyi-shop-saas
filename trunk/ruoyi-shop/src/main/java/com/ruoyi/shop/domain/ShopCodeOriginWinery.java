package com.ruoyi.shop.domain;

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
import java.util.List;

/**
 * 生產酒莊及系列代碼对象 shop_code_origin_winery
 *
 * @author ruoyi
 * @date 2021-09-27
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_code_origin_winery")
@KeySequence(value = "seq_shop_code_origin_winery")
public class ShopCodeOriginWinery implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品类别id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 代碼
     */
    @Excel(name = "代碼")
    private String code;

    /**
     * UUID
     */
    private String codeUuid;

    /**
     * 商品类别名称
     */
    @Excel(name = "商品类别名称")
    private String name;

    /**
     * 商品类别名称
     */
    @Excel(name = "商品类别名称英文")
    private String englishName;

    /**
     * 上级分类的编号：0表示一级分类
     */
    @Excel(name = "上级分类的编号：0表示一级分类")
    private Long parentId;

    /**
     * 分类级别：0->1级；1->2级
     */
    @Excel(name = "分类级别：0->1级；1->2级")
    private Integer level;

    @Excel(name = "RFID CODE")
    private String rfidCode;

    @TableField(exist = false)
    private List<ShopCodeOriginWinery> children;

}
