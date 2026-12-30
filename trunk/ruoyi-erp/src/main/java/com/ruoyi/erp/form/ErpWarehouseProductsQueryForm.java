package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

/**
 * RFID查询form
 *
 * @author zhengyu
 * @date 2021-09-08
 */
@Data
@ToString
public class ErpWarehouseProductsQueryForm {

    private Integer pageSize;

    private Integer currentPage;

    private Long warehouseId;

    private Long warehouseSubId;

    private String updateTime;

    private Integer offset;

}
