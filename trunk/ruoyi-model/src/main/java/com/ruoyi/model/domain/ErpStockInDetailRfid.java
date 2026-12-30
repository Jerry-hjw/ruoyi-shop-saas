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

/**
 * 对象 erp_stock_in_detail_rfid
 * 进仓单，对应的RFID数据存放在此表
 *
 * @author zhengyu
 * @date 2021-09-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_in_detail_rfid")
@KeySequence(value = "seq_erp_stock_in_detail_rfid")
public class ErpStockInDetailRfid implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 出仓单明细id
     */
    private Long stockInDetailId;

    /**
     * RFID id
     */
    private Long warehouseProductsId;

    /**
     * RFID
     */
    @Excel(name = "RFID")
    private String rfid;

    public ErpStockInDetailRfid(Long stockInDetailId, Long warehouseProductsId) {
        this.stockInDetailId = stockInDetailId;
        this.warehouseProductsId = warehouseProductsId;
    }

    public ErpStockInDetailRfid(Long stockInDetailId, String rfid, Long warehouseProductsId) {
        this.stockInDetailId = stockInDetailId;
        this.rfid = rfid;
        this.warehouseProductsId = warehouseProductsId;
    }

}
