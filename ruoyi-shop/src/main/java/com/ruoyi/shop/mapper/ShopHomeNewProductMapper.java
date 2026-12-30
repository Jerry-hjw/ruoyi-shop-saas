package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopHomeNewProduct;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.model.GetRecommendModel;
import com.ruoyi.shop.model.ShopHomeNewProductExample;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 新鲜好物Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-02
 */
public interface ShopHomeNewProductMapper extends BaseMapper<ShopHomeNewProduct> {

    int updateByExampleSelective(@Param("record") ShopHomeNewProduct record, @Param("example") ShopHomeNewProductExample example);

    List<ShopHomeNewProduct> getRecommendNewProduct();

    void deleteByProductId(@Param("productId") Long id);

    List<ShopHomeNewProduct> getNewProductByProductId(@Param("productId") Long id);

    List<GetRecommendModel> getRecommendList(H5ProductQueryForm queryForm);

}
