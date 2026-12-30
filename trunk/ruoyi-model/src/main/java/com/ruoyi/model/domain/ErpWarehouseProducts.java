package com.ruoyi.model.domain;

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
import java.util.Date;

/**
 * 【请填写功能名称】对象 erp_warehouse_products
 *
 * @author ruoyi
 * @date 2021-09-02
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_warehouse_products")
@KeySequence(value = "seq_erp_warehouse_products")
public class ErpWarehouseProducts implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 仓库ID
     */
    @Excel(name = "仓库ID")
    private Long warehouseId;

    /**
     * 入仓单完成时间
     */
    @Excel(name = "入仓单完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date stockInTime;

    /**
     * 进仓单id
     */
    @Excel(name = "进仓单id")
    private Long stockInId;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 规格id
     */
    @Excel(name = "规格id")
    private Long skuStockId;

    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;

    /**
     * RFID
     */
    @Excel(name = "RFID")
    private String rfid;

    private String memberId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;


    /**
     * 规格描述 例如： 容量：500ml
     */
    private String skuDesc;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 供应商状态
     */
    private Integer supplierType;

    /**
     * 进货价币种
     */
    private String inCurrency;

    /**
     * 进货价
     */
    private BigDecimal inPrice;

    /**
     * 成本价币种
     */
    private String costPriceCurrency;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 清算状态
     */
    private Integer liquidationStatus;

    /**
     * 商品类型：0:普通商品 1:精选活动商品 2:秒杀商品 3:套装拆装商品 4:套装商品
     */
    private Integer warehouseProductType;

    /**
     * 销售时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date salesTime;

    /**
     * 月结单号
     */
    private String monthlyInvoiceNo;

    /**
     * 重打标签时间
     */
    private Date retypeTime;

    /**
     * 重打标记: 0：否, 1：是
     */
    private Integer retypeStatus;

    /**
     * 打印状态：-1:未打印 0：打印中, 1：打印成功, 2：打印失败
     */
    private Integer printStatus;

    /**
     * 单品商品是否已被组合到套装里标识，0-未被组装，1-已被组装
     */
    private Integer isAssembled;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 组装或者拆装时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date assemblyOrDisassemblyTime;

    @TableField(exist = false)
    private boolean isReplaced = false;

    @TableField(exist = false)
    private Long replaceId;

    /**
     * 打印批次号
     */
    private String printBatchNumber;

    /**
     * 标签类型
     */
    private Integer printLabelType;

    /**
     * 子仓库id
     */
    private Long warehouseSubId;

    /**
     * 货位号
     */
    private String itemNo;

    /**
     * 商品类型 0：单品 1：套装
     */
    @TableField(exist = false)
    private Integer productType;

    @TableField(exist = false)
    private String productName;

    /**
     * 例如 进仓单DETAIL ID
     */
    @TableField(exist = false)
    private Long detailId;

    //是否可被替换，拆装单中的复合商品不可被替换
    private Integer isReplace;

    public String getSubwarehouseKey() {
        return warehouseId.toString() + "_" + (warehouseSubId == null ? "" : warehouseSubId.toString()) + productId.toString() + "_" + (skuStockId == null ? "" : skuStockId.toString());
    }
}