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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商城运费模板对象 shop_transport_templete
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_transport_template")
@KeySequence(value = "seq_shop_transport_template")
public class ShopTransportTemplate implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 名称 */
    @Excel(name = "名称")
    private String name;

    /** 收费方式（0=&gt;按件数、1=&gt;按重量、2=&gt;按体积、3=&gt;按金额） */
    @Excel(name = "收费方式" , readConverterExp = "0==&gt;按件数、1=&gt;按重量、2=&gt;按体积、3=&gt;按金额")
    private Integer chargeWay;

    /** 创建时间 */
    private Date createTime;

    private BigDecimal defaultFee;
}
