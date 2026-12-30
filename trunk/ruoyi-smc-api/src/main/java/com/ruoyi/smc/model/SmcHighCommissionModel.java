package com.ruoyi.smc.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcHighCommissionModel extends SmcHotProductModel{

    //分销方式（0：固定金额返佣:，1：按比例分成返佣)
    private Integer promotionType;

    //固定金额
    private BigDecimal shareAmount;

    //比例分成
    private BigDecimal shareRatio;


}
