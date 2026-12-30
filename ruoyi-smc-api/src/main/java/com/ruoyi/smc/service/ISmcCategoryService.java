package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.smc.model.SmcCategoryListModel;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ISmcCategoryService extends IService<ShopProductCategory> {

    List<SmcCategoryListModel> getCategoryList(Long parentId);

}
