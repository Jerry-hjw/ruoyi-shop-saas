package com.ruoyi.model.domain;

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
 * 【请填写功能名称】对象 erp_stock_out
 *
 * @author ruoyi
 * @date 2021-04-12
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_out")
@KeySequence(value = "seq_erp_stock_out")
public class ErpStockOut implements Serializable {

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
     * 子仓库ID
     */
    @Excel(name = "子仓库ID")
    private Long warehouseSubId;

    /**
     * 出仓时间
     */
    @Excel(name = "出仓时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date outTime;

    /**
     * 操作人（sys_user）
     */
    @Excel(name = "操作人", readConverterExp = "s=ys_user")
    private Long creator;

    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 审核人（sys_user）
     */
    @Excel(name = "审核人", readConverterExp = "s=ys_user")
    private Long approver;

    /**
     * 状态：0->创建；1->已批准；2->拒绝；
     */
    @Excel(name = "状态：0->创建；1->已批准；2->拒绝；3->已完成 4-已取消")
    private Integer status;

    /**
     * 拒绝理由
     */
    @Excel(name = "拒绝理由")
    private String rejectReason;

    /**
     * 附言
     */
    @Excel(name = "附言")
    private String remark;

    /**
     * 出仓送货单号
     */
    @Excel(name = "出仓送货单号")
    private String deliveryOutBillNumber;

    /**
     * 进仓类型
     */
    @Excel(name = "出仓类型")
    private Integer stockOutType;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 物流公司
     */
    @Excel(name = "物流公司")
    private Long expressCompany;

    /**
     * 物流单号
     */
    @Excel(name = "物流单号")
    private String expressNo;

    /**
     * 发货单编号
     * shop_order_delivery.id
     */
    private Long orderDeliveryId;

    /**
     * 类型为其他的出仓单可上传文件
     */
    private String otherFile;

    /**
     * POS 机出仓完成时间
     */
    private Date completeTime;

    /**
     * POS机终端号
     */
    private String terminalNumber;
    /**
     * POS机操作员
     */
    private Long posOperator;
}
