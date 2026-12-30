package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockInDetail;
import com.ruoyi.model.domain.ErpStockOutDetailRfid;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class StockInDetailModel extends ErpStockInDetail implements Serializable {

    private String productName;

    private String unitName;

    private String spData;

    private String productSn;

    private Integer productCount;

    private List<ErpStockOutDetailRfid> rfidList;

    private Integer printCount;

    private Integer notPrintCount;

    private Integer specType;

    private Integer productDelFlag;

}
