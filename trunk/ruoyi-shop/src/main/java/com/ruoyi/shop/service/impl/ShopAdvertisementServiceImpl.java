package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.mapper.ShopAdvertisementMapper;
import com.ruoyi.shop.mapper.ShopProductCategoryMapper;
import com.ruoyi.shop.model.ShopProductCategoryWithChildrenItem;
import com.ruoyi.shop.service.IShopAdvertisementService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 商城广告Service业务层处理
 *
 * @author ruoyi
 * @date 2021-02-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopAdvertisementServiceImpl extends ServiceImpl<ShopAdvertisementMapper, ShopAdvertisement> implements IShopAdvertisementService {

    private final ShopProductCategoryMapper shopProductCategoryMapper;

    private final ShopAdvertisementMapper shopAdvertisementMapper;

    @Override
    public List<Map<String, Object>> getShopAdvertisement() {
        List<Map<String, Object>> options = new ArrayList<>();
        List<ShopProductCategoryWithChildrenItem> shopProductCategoryWithChildrenItems = shopProductCategoryMapper.listWithChildren();
        for (ShopProductCategoryWithChildrenItem item : shopProductCategoryWithChildrenItems) {
            Map<String, Object> map = new LinkedHashMap<>();
            Long value = item.getId();
            String label = item.getName();
            map.put("value", value.toString());
            map.put("label", label);
            List<ShopProductCategory> children = item.getChildren();
            if (StringUtils.isNotNull(children) && children.size() != 0) {
                List<Map<String, Object>> child = new LinkedList<>();
                for (ShopProductCategory shopProductCategory : children) {
                    Map<String, Object> childMap = new LinkedHashMap<>();
                    Long childValue = shopProductCategory.getId();
                    String childLabel = shopProductCategory.getName();
                    childMap.put("value", childValue.toString());
                    childMap.put("label", childLabel);
                    child.add(childMap);
                }
                map.put("children", child);
            }
            options.add(map);
        }
        return options;
    }

    @Override
    public List<ShopAdvertisement> getAdList() {
        return shopAdvertisementMapper.getAdList();
    }

    @Override
    public boolean updateStatus(Long id, String status) {
        ShopAdvertisement shopAdvertisement = getById(id);
        shopAdvertisement.setStatus(status);
        return this.updateById(shopAdvertisement);
    }
}
