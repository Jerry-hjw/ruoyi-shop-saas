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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 【请填写功能名称】对象 shop_take_delivery_salespoint
 * 
 * @author ruoyi
 * @date 2022-06-27
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_take_delivery_salespoint")
@KeySequence(value = "seq_shop_take_delivery_salespoint")
public class ShopTakeDeliverySalespoint implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 销售点名称 */
    @Excel(name = "销售点名称")
    private String pointName;

    /** 销售点类型：1-直营， 2-加盟店 */
    @Excel(name = "销售点类型：1-直营， 2-加盟店")
    private Integer pointType;

    /** 销售点地址 */
    @Excel(name = "销售点地址")
    private String address;

    /** 经度 */
    @Excel(name = "经度")
    private BigDecimal longitude;

    /** 纬度 */
    @Excel(name = "纬度")
    private BigDecimal latitude;

    /** 联系人 */
    @Excel(name = "联系人")
    private String contacts;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String tel;

    /** 仓库ID */
    @Excel(name = "仓库ID")
    private Long warehouseId;

    /** 子仓库ID */
    @Excel(name = "子仓库ID")
    private Long subWarehouseId;

    /** $column.columnComment */
    @Excel(name = "子仓库ID")
    private String salespointSn;

    /** SecretKey */
    @Excel(name = "SecretKey")
    private String secretkey;

    /** 创建时间 */
    private Date createTime;

    /** 创建人 */
    private Long createBy;
}
