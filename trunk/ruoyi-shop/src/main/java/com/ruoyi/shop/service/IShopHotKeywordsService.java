package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopHotKeywords;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品搜索关键字Service接口
 *
 * @author ruoyi
 * @date 2021-05-08
 */
public interface IShopHotKeywordsService extends IService<ShopHotKeywords> {

    @Transactional
    void handleHotKeywords(String keyword);

    ShopHotKeywords getByKeyword(String keyword);

    /**
     * 获取关键字列表
     * @param num 最多显示数量
     * @param orderByName 排序字段名称
     * @return
     */
    List<String> getKeywords(Integer num, String orderByName);

}
