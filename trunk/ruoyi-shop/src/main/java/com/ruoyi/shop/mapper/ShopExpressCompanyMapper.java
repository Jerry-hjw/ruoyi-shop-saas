package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopExpressCompany;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 快递公司Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-30
 */
public interface ShopExpressCompanyMapper extends BaseMapper<ShopExpressCompany> {
    List<ShopExpressCompany> getByCompanyName(@Param("companyName") String companyName);

    List<ShopExpressCompany> getByCompanyShortName(@Param("companyShortName") String companyShortName);
}
