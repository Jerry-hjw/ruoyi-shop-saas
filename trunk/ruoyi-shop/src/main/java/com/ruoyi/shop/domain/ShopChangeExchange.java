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
 * 汇率变动对象 shop_change_exchange
 *
 * @author ruoyi
 * @date 2023-08-30
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_change_exchange")
@KeySequence(value = "seq_shop_change_exchange")
public class ShopChangeExchange implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;


    /** 申请人 */
    @Excel(name = "申请人")
    private Long creator;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 审批人 */
    @Excel(name = "审批人")
    private Long approver;

    /** 审批时间 */
    @Excel(name = "审批时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;


    /** 狀態：0-待审批,1-待处理,2-处理中,3-已完成,4-已拒绝,5-已取消,6-已失效 */
    @Excel(name = "狀態：0-待审批,1-处理中,2-已完成,3-已拒绝,4-已取消")
    private Integer status;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 拒絕原因 */
    @Excel(name = "拒絕原因")
    private String rejectReason;

    /**
     {"manualChange":692,"autoChange":693}
     manualChange:手动调价，待审批的调价单
     autoChange：自动调价，已审批的调价单
     */
    private String changeProductPriceInfo;


}
