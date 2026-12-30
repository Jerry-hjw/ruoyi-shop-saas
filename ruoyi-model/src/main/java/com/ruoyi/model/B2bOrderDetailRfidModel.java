package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockOutDetailRfid;
import lombok.Data;

import java.util.List;

@Data
public class B2bOrderDetailRfidModel {

    /**
     * 商品信息
     */
    private String productSn;

    /**
     * 规格
     */
    private String spData;

    private List<ErpStockOutDetailRfid> rfidList;
}
