package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.model.ShopProductAttributeAndValueModel;
import com.ruoyi.shop.model.ShopProductAttributeModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品属性参数Service接口
 *
 * @author ruoyi
 * @date 2020-12-21
 */
public interface IShopProductAttributeService extends IService<ShopProductAttribute> {

    List<ShopProductAttributeModel> getList(ShopProductAttributeModel shopProductAttribute);

    /**
     * 根据分类分页获取商品属性
     *
     * @param cid  分类id
     * @param type 0->属性；2->参数
     */
    List<ShopProductAttribute> getList(Long cid, Integer type, Integer pageSize, Integer pageNum);

    List<ShopProductAttribute> getList(Long cid, Integer type);

    @Transactional
    boolean saveAndCate(ShopProductAttribute shopProductAttribute);

    @Transactional
    boolean delete(Long[] ids);

    List<ShopProductAttribute> getList(Long[] ids);

    List<ShopProductAttributeAndValueModel> getShopProductAttributeAndValueList(Long productId, Integer warehouseType);

    List<ShopProductAttribute> getListByCategoryId(Long categoryId);

    ShopProductAttribute getByNameAndType(Long pacId, String name, Integer type);

}
