package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpAccount;
import org.apache.ibatis.annotations.Param;

/**
 * 账户管理Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-15
 */
public interface ErpAccountMapper extends BaseMapper<ErpAccount> {

    ErpAccount getByMemberId(@Param("memberId") Long memberId);

}
