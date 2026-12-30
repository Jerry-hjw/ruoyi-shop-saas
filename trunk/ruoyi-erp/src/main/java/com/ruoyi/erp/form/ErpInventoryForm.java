package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * 库存记录查询form
 *
 * @author zhengyu
 * @date 2021-09-08
 */
@Data
@ToString
public class ErpInventoryForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageSize;

    private Integer currentPage;

    private Long warehouseId;

    private Long warehouseSubId;

    private String updateTime;


}
