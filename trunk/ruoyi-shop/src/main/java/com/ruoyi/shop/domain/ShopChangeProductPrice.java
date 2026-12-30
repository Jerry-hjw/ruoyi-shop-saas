package com.ruoyi.shop.domain;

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
 * 改价单对象 shop_change_product_price
 *
 * @author ruoyi
 * @date 2022-02-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_change_product_price")
@KeySequence(value = "seq_shop_change_product_price")
public class ShopChangeProductPrice implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 标题
     */
    @Excel(name = "标题")
    private String title;

    /**
     * 状态：0待审批；1已拒绝；2已完成
     */
    @Excel(name = "状态：0待审批；1已拒绝；2已完成")
    private Integer status;

    /**
     * 拒绝理由（由审核人填写）
     */
    @Excel(name = "拒绝理由", readConverterExp = "由=审核人填写")
    private String rejectReason;

    /**
     * 附言（由操作人填写）
     */
    @Excel(name = "附言", readConverterExp = "由=操作人填写")
    private String remark;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 操作人（sys_user）
     */
    @Excel(name = "操作人", readConverterExp = "s=ys_user")
    private Long creator;

    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 审核人（sys_user）
     */
    @Excel(name = "审核人", readConverterExp = "s=ys_user")
    private Long approver;

    /**
     * 调价单类型(0:普通调价单；1：自动调价单)
     */
    private Integer type;

}
