package com.ruoyi.shop.model;

import com.baomidou.mybatisplus.annotation.KeySequence;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 優惠券对象 shop_coupon
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@KeySequence(value = "seq_shop_coupon")
public class ShopCouponAndHistoryModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Integer type;

    private String name;

    private String note;

    private Date startTime;

    private Date endTime;

    private BigDecimal amount;

    private BigDecimal minPoint;

    private Integer useStatus;

    private Integer discountType;

}
