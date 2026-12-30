package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
public class ErpStockOutQueryForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageSize;

    private Integer currentPage;

    private Long id;

    private Integer status;

    private List<Integer> statusList;

    private Integer stockOutType;

    private List<Integer> stockOutTypeList;

    private String approveTimeBegin;

    private Long warehouseId;

    private Long warehouseSubId;

    private String completeTimeBegin;

    private String completeTimeEnd;

}

