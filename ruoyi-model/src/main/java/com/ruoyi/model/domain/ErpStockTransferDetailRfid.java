package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 调拨单详细商品RFID erp_stock_transfer_detail_rfid
 *
 * @author ruoyi
 * @date 2021-09-10
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_transfer_detail_rfid")
@KeySequence(value = "seq_erp_stock_transfer_detail_rfid")
public class ErpStockTransferDetailRfid implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 调拨详情id
     */
    private Long stockTransferDetailId;

    /**
     * RFID编码
     */
    @Excel(name = "RFID编码")
    private String rfid;
}
