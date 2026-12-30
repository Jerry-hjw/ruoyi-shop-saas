package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 组装详情
 */
@Data
public class CombinQuery {
    private Long id;
    private Integer type;
    private Long warehouseId;
    private Long warehouseSubId;

    private Long productId;

    private Integer stock;//组装数量

    private Integer status;

    private Integer erpUnitId;//单位id

    private Double unitCost;//单位成本

    private String productCombinDatailModel;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date inBeginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date inEndTime;

    private List<ProductCombinDatailModel> detailList;
}
