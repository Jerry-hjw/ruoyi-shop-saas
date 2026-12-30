package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopBankAccount;
import org.apache.ibatis.annotations.Param;

/**
 * 银行账户__REDACTED_PASSWORD__接口
 *
 * @author ruoyi
 * @date 2021-05-15
 */
public interface ShopBankAccountMapper extends BaseMapper<ShopBankAccount> {

    ShopBankAccount getOneByMemberId(@Param("memberId") Long memberId);

}
