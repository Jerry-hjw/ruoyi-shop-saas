package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpConstitute;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-26
 */
public interface ErpConstituteMapper extends BaseMapper<ErpConstitute> {
    List<ProductCombinModel> getByProductCombin(@Param("warehouseType") Integer warehouseType, @Param("name") String name);

    List<ProductCombinDatailModel> getByProductDatailCombin(@Param("productMainId") Long warehouseId);

    List<ProductCombinModel> getProductCombinByWarehouseId(@Param("warehouseId") Long warehouseId, @Param("warehouseSubId") Long warehouseSubId, @Param("productName") String productName);

    List<CombinModel> getConstitute(CombinQuery combinQuery);

    void deleteByConstituteId(@Param("id") Long id);

    List<ProductRfidModel> selectProductRfidModelList(ErpRfidForm rfidForm);

    List<ProductRfidModel> selectConstituteRfidModelList(ErpRfidForm rfidForm);

    List<ConstituteRfidModel> selectListBySetRfid(@Param("setRfid") String setRfid);

    List<ErpConstitute> selectCombineListBySingleRfid(@Param("warehouseProductsId") Long warehouseProductsId);
}
