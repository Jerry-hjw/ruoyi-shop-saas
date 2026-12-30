package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpAccount;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SmcErpAccountMapper extends BaseMapper<ErpAccount> {

    ErpAccount getByMemberId(@Param("memberId") Long memberId);

}
