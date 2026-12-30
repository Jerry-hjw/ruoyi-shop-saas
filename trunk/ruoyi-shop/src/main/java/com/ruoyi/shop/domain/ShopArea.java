package com.ruoyi.shop.domain;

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
 * 商城地区对象 shop_area
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_area")
@KeySequence(value = "seq_shop_area")
public class ShopArea implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 区域名称 */
    @Excel(name = "区域名称")
    private String name;

    /** 上一级名称ID */
    @Excel(name = "上一级名称ID")
    private Long parentId;

    /** 区域等级（0 =&gt; 国家 、1=&gt;省份、2=&gt;城市、3=&gt;区县） */
    @Excel(name = "区域等级" , readConverterExp = "0=,==&gt;,国=家,、=1=&gt;省份、2=&gt;城市、3=&gt;区县")
    private Long level;

    /** 创建时间 */
    private Date createTime;

}
