package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 【分销商促销】对象 shop_distributor_promotion
 * 
 * @author ruoyi
 * @date 2021-11-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_distributor_promotion")
@KeySequence(value = "seq_shop_distributor_promotion")
public class ShopDistributorPromotion implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 商品id */
    @Excel(name = "商品id")
    private Long productId;

    private Long skuStockId;

    /** 分销方式 */
    @Excel(name = "分销方式" , readConverterExp = "0=固定金额返佣,1按比例分成返佣")
    private Integer promotionType;

    /** 开始时间 */
    @Excel(name = "开始时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /** 结束时间 */
    @Excel(name = "结束时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 分成金额 */
    @Excel(name = "分成金额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal shareAmount;

    /** 分成比例 */
    @Excel(name = "分成比例")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal shareRatio;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 审核时间 */
    @Excel(name = "审核时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 创建人 */
    @Excel(name = "创建人")
    private Long creator;

    /** 审核人 */
    @Excel(name = "审核人")
    private Long approve;

    /** 状态 */
    @Excel(name = "状态" , readConverterExp = "0=未开始,1=已开始,2=已停用")
    private Integer status;

    /** 仓库类型 */
    @Excel(name = "仓库类型", readConverterExp = "0=保税仓,1=国内仓,2=国外仓")
    private Integer warehouseType;

    @Excel(name = "审核状态", readConverterExp = "0=未审核,1=审核通过,2=审核拒绝")
    private Integer approvalStatus;

    /** 拒绝理由 */
    private String rejectReason;

    /**来源类型 0=手工调通 1=系统调整*/
    private Integer sourceType;

    public BigDecimal calDistributePrice(BigDecimal currentPrice){
        BigDecimal DistributePrice;
        if (promotionType==0){
            DistributePrice=currentPrice.subtract(shareAmount);
        }else{
            DistributePrice=currentPrice.multiply(BigDecimal.valueOf(100).subtract(shareRatio).divide(new BigDecimal(100),4, RoundingMode.HALF_UP)).
                            setScale(0,RoundingMode.HALF_UP);
        }
        return DistributePrice;
    }

}
