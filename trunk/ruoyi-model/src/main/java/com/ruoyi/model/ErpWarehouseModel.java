package com.ruoyi.model;

import com.ruoyi.model.domain.ErpWarehouse;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 仓库对象 erp_warehouse
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Accessors(chain = true)
public class ErpWarehouseModel extends ErpWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String createTimeBegin;

    private String createTimeEnd;
}
