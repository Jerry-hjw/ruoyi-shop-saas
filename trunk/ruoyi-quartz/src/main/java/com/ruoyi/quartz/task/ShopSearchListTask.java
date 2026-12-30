package com.ruoyi.quartz.task;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.service.IShopProductAttributeService;
import com.ruoyi.shop.service.IShopProductAttributeValueService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("ShopSearchListTask")
public class ShopSearchListTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(ShopSearchListTask.class);

    private final IShopProductAttributeService productAttributeService;
    private final IShopProductAttributeValueService productAttributeValueService;

    public void inputSearchList() {
        LOGGER.info("====================ShopSearchListTask begin==========================");
        try {
            List<ShopProductAttribute> attributeList = this.productAttributeService.list();
            for (ShopProductAttribute attribute : attributeList) {
                // 1、获取valueList
//                List<ShopProductAttributeValue> attributeValueObjectList = this.getProductAttributeValueList(attribute.getId());
                List<String> valueList = productAttributeValueService.getValueListByProductAttributeId(attribute.getId());

                // 2、排序
                List<String> searchList = this.getSortedList(valueList);

                // 3、更新
                attribute.setSearchList(JSON.toJSONString(searchList));
                this.productAttributeService.updateById(attribute);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("====================ShopSearchListTask begin==========================");
    }

//    private List<String> getValueList(List<ShopProductAttributeValue> objList) {
//        List<String> valueList = new ArrayList<>();
//        if (objList != null && objList.size() > 0) {
//            for (ShopProductAttributeValue o : objList) {
//                if (StringUtils.isNotBlank(o.getValue()) && !valueList.contains(o.getValue())) {
//                    valueList.add(o.getValue());
//                }
//            }
//        }
//        return valueList;
//    }
//
//    private List<ShopProductAttributeValue> getProductAttributeValueList(Long attributeId) {
//        LambdaQueryWrapper<ShopProductAttributeValue> lqw = new LambdaQueryWrapper<>();
//        lqw.eq(ShopProductAttributeValue::getProductAttributeId, attributeId);
//        return this.productAttributeValueService.list(lqw);
//    }

    private List<String> getSortedList(List<String> valueList) {

        List<String> resultList = new ArrayList<>();
        List<String> numberStringList = new ArrayList<>();
        List<String> stringList = new ArrayList<>();

        // 将valueList拆成 numberString 和 string 两个list
        for (String v : valueList) {
            if (isNumeric(v)) {
                numberStringList.add(v);
            } else {
                stringList.add(v);
            }
        }

        // numberString List小到大排序
        if (numberStringList.size() > 0) {
            numberStringList.sort((s1, s2) -> {
                Integer v1 = Integer.parseInt(s1);
                Integer v2 = Integer.parseInt(s2);
                return v2.compareTo(v1);
            });
        }

        Collections.sort(stringList);

        resultList.addAll(numberStringList);
        resultList.addAll(stringList);
        return resultList;
    }

    public boolean isNumeric(String str) {
        for (int i = str.length(); --i >= 0; ) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

}
