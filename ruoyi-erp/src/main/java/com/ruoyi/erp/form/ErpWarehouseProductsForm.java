package com.ruoyi.erp.form;

import com.baomidou.mybatisplus.annotation.TableId;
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
public class ErpWarehouseProductsForm implements Serializable {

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

    private Long warehouseSubId;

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

    /**
     * RFID
     */
    @Excel(name = "RFID")
    private String memberId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 单品商品是否已被组装，0-未被组装，1-已被组装
     */
    private Integer isAssembled;

    /**
     * 商品类型：0:普通商品 1:精选活动商品 2:秒杀商品 3:套装拆装商品 4:套装商品
     */
    private Integer warehouseProductType;

    private Integer status;

    private Integer printStatus;

    private String orderField;

    private String productName;

    private String productCode;

}
