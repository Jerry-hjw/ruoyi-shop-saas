package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.model.ShopProductAttributeValueExample;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 存储产品参数信息的Service接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface IShopProductAttributeValueService extends IService<ShopProductAttributeValue> {

    /**
     * 批量保存
     * @param productId
     * @param productWarehouseId
     * @param warehouseType
     * @param shopProductAttributeValueList
     * @return
     */
    @Transactional
    boolean saveList(Long productId, Long productWarehouseId, Integer warehouseType, List<ShopProductAttributeValue> shopProductAttributeValueList);

    List<ShopProductAttributeValue> getListByProductWarehouseId(Long productWarehoustId,Integer warehouseType);

    List<ShopProductAttributeValue> getListByProductId(Long productId,Integer warehouseType);

    List<String> getValueListByProductAttributeId(Long productAttributeId);

    int deleteByExample(ShopProductAttributeValueExample example);

    ShopProductAttributeValue getOneAttribute(Long productWarehouseId, Integer warehouseType, Long productAttributeId);
}
