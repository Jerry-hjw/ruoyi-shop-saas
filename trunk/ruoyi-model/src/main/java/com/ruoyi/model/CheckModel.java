package com.ruoyi.model;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 盘点Model
 */
@Data
public class CheckModel {
    private Long id;

    private String productName;

    private String remark;

    private String error;

    private Long productId;

    private Long productSkuId;

    private String checkDatailJson;

    private Integer pageNum;

    private Integer pageSize;

    List<CheckDetailModel> stockInDetailModelList;

    private String queryType;

    private Integer warehouseType;

    private String warehouseName;

    private String warehouseSubName;

    private Date checkTime;

    private Date checkCompletedTime;

    private Integer checkStatus;

    private Boolean onlyShowDifferent;

}
