package com.ruoyi.model.api.v1.response.body.foreign;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

@Data
public class ForeignErpStockOutDetailRfid {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 出仓单明细id
     */
    @Excel(name = "出仓单明细id")
    private Long stockOutDetailId;

    /**
     * RFID
     */
    @Excel(name = "RFID")
    private String rfid;

    public ForeignErpStockOutDetailRfid(Long stockOutDetailId, String rfid) {
        this.stockOutDetailId = stockOutDetailId;
        this.rfid = rfid;
    }

}
