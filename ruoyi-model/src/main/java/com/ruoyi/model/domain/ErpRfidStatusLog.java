package com.ruoyi.model.domain;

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
 * erpRfidStatusLog对象 erp_rfid_status_log
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_rfid_status_log")
@KeySequence(value = "seq_erp_rfid_status_log")
public class ErpRfidStatusLog implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 父ID
     */
    @Excel(name = "父ID")
    private Long parentId;

    /**
     * 仓库商品ID
     */
    @Excel(name = "仓库商品ID")
    private Long warehouseProductId;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String productName;

    /**
     * RFID
     */
    @Excel(name = "RFID")
    private String rfid;

    /**
     * 仓库名称
     */
    @Excel(name = "仓库名称")
    private String warehouseName;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 商品编码
     */
    @Excel(name = "商品编码")
    private String productCode;

    /**
     * 供应商名称
     */
    @Excel(name = "供应商名称")
    private String supplierName;

    /**
     * 商品进货价格
     */
    @Excel(name = "商品进货价格")
    private BigDecimal inPrice;

    /**
     * 状态
     */
    @Excel(name = "状态")
    private Integer status;

    /**
     * 清算状态
     */
    @Excel(name = "清算状态")
    private Integer liquidationStatus;

    /**
     * 商品类型：0:普通商品 1:精选活动商品 2:秒杀商品 3:套装拆装单品商品
     */
    @Excel(name = "商品类型：0:普通商品 1:精选活动商品 2:秒杀商品 3:套装拆装单品商品")
    private Integer warehouseProductType;

    /**
     * 操作
     */
    @Excel(name = "操作")
    private String operate;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 操作类型
     */
    @Excel(name = "操作类型")
    private Integer operateType;

    /**
     * 原始单号
     */
    @Excel(name = "原始单号")
    private String originalOrderId;
}
