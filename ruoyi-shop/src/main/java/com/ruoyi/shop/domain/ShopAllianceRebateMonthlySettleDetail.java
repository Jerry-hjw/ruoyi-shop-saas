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
 * 加盟商月结清算详情对象 shop_alliance_rebate_monthly_settle_detail
 *
 * @author ruoyi
 * @date 2022-01-04
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_alliance_rebate_monthly_settle_detail")
@KeySequence(value = "seq_shop_alliance_rebate_monthly_settle_detail")
public class ShopAllianceRebateMonthlySettleDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    private Long allianceRebateMonthlySettleTotalId;

    /**
     * 加盟商ID
     */
    @Excel(name = "加盟商ID")
    private Long franchiseeId;

    /**
     * 加盟商月清算ID
     */
    @Excel(name = "加盟商月清算ID")
    private Long allianceRebateMonthlySettleId;

    /**
     * 订单ID
     */
    @Excel(name = "订单ID")
    private Long orderId;

    /**
     * 创建时间
     */
    private Date createTime;

}
