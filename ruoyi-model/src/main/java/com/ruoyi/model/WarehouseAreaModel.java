package com.ruoyi.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 进货单model
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WarehouseAreaModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Long> areaIdList;
    private Long warehouseId;

}
