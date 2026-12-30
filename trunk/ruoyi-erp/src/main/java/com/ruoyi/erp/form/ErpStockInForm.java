package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 调节单对象 erp_stock_in
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
public class ErpStockInForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageSize;

    private Integer currentPage;

    private Long stockInId;

    private Integer status;

    private Integer inType;

    private Long warehouseId;

    private Long warehouseSubId;

    private List<Integer> inTypeList;
    /**
     * 进仓日期
     */
    private String stockInDateBegin;
    /**
     * 进仓日期
     */
    private String stockInDateEnd;
}
