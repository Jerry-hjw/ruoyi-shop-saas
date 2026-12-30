package com.ruoyi.model;

import com.ruoyi.model.domain.ErpConstitute;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class ShopCombinModel extends ErpConstitute {

    /**
     * 套装商品ID
     */
    private Long productMainId;

    /**
     * 套装单品商品ID
     */
    private Long productCombinId;

    /**
     * 套装单品规格ID
     */
    private Long productCombinSkuId;

    /**
     * 套装单品数量
     */
    private Integer productCombinStock;

}
