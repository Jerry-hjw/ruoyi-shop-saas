package com.ruoyi.model;

import com.ruoyi.model.domain.ErpWarehouseProducts;
import lombok.Data;

import java.util.List;

@Data
public class WarehouseProductModel extends ErpWarehouseProducts {
    private List<ErpWarehouseProducts> constitueDetailRfidLsit;
}
