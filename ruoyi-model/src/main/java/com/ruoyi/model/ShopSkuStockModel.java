package com.ruoyi.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpStockInDetail;
import com.ruoyi.model.domain.ErpStockOutDetailRfid;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ShopSkuStockModel implements Serializable {


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal price;

    /** 一级代理商价格 */
    private BigDecimal agentPrice;

    /** 二级代理商价格 */
    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;
}
