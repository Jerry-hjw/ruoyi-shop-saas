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
 * 会员登录记录对象 shop_member_login_log
 * 
 * @author ruoyi
 * @date 2021-03-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_login_log")
@KeySequence(value = "seq_shop_member_login_log")
public class ShopMemberLoginLog implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long memberId;

    /** $column.columnComment */
    private Date createTime;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private String ip;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private String city;

    /** 登录类型：0-&gt;PC；1-&gt;android;2-&gt;ios;3-&gt;小程序 */
    @Excel(name = "登录类型：0-&gt;PC；1-&gt;android;2-&gt;ios;3-&gt;小程序")
    private Integer loginType;

    /** $column.columnComment */
    @Excel(name = "登录类型：0-&gt;PC；1-&gt;android;2-&gt;ios;3-&gt;小程序")
    private String province;
}
