package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.smc.model.SmcCategoryListModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SmcCategoryMapper extends BaseMapper<ShopProductCategory> {

    List<SmcCategoryListModel> getCategoryList(@Param("parentId") Long parentId);
}
