package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.SysEmailRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-06-23
 */
public interface SysEmailRecordMapper extends BaseMapper<SysEmailRecord> {

    void updateStatusById(@Param("id") Long id, @Param("status") int status);
}
