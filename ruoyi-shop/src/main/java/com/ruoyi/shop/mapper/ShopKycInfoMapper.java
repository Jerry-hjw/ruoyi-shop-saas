package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopKycInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 实名注册Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-16
 */
public interface ShopKycInfoMapper extends BaseMapper<ShopKycInfo> {
    void updateByDefaultSelected(@Param("selected") Integer selected,@Param("memberId") String memberId);

    List<ShopKycInfo> getKYCInfoList(@Param("memberId") String memberId,@Param("pageSize") Integer pageSize, @Param("currentPage") Integer currentPage);

    Integer getKYCInfoByDefaultSelectedList(@Param("memberId") String memberId);

    void updateAll(ShopKycInfo shopKycInfo);

    Integer modifyKYCInfoDefaultSetting(@Param("id") Long id,@Param("defaultSelected") Integer defaultSelected);

    void updateRealNameByMemberId(@Param("memberId") Long memberId,@Param("realName") String realName,@Param("cardNumber") String cardNumber);
}
