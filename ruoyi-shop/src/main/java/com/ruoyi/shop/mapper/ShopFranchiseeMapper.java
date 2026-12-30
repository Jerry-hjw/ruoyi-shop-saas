package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopFranchisee;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【加盟商】Mapper接口
 *
 * @author ruoyi
 * @date 2021-12-24
 */
public interface ShopFranchiseeMapper extends BaseMapper<ShopFranchisee> {

    ShopFranchisee getFranchiseeById(@Param("id") Long id);

    List<ShopFranchisee> getList(ShopFranchisee shopFranchisee);
}
