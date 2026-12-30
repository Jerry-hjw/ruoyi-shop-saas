package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpRfidStatusLog;
import com.ruoyi.model.ShopProductErpModel;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * erpRfidStatusLogMapper接口
 *
 * @author ruoyi
 * @date 2021-10-28
 */
public interface ErpRfidStatusLogMapper extends BaseMapper<ErpRfidStatusLog> {

    ShopProductErpModel getProductById(@Param("id") Long id);

    Integer updateShopProductTime(@Param("productId") Long productId, @Param("updateTime") Date updateTime);

}
