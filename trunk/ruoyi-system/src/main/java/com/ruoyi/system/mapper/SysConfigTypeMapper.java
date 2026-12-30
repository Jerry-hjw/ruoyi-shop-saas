package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysConfigType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 参数配置Mapper接口
 *
 * @author ruoyi
 * @date 2020-08-03
 */
public interface SysConfigTypeMapper extends BaseMapper<SysConfigType> {

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数键名
     * @return 参数配置信息
     */
    public SysConfigType checkConfigKeyUnique(String configKey);

}
