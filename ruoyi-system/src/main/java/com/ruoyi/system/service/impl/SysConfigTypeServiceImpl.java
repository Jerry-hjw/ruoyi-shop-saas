package com.ruoyi.system.service.impl;

import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.mapper.SysConfigTypeMapper;
import com.ruoyi.system.domain.SysConfigType;
import com.ruoyi.system.service.ISysConfigTypeService;

/**
 * 参数配置Service业务层处理
 *
 * @author ruoyi
 * @date 2020-08-03
 */
@Service
public class SysConfigTypeServiceImpl extends ServiceImpl<SysConfigTypeMapper, SysConfigType> implements ISysConfigTypeService {

    @Autowired
    private SysConfigTypeMapper configTypeMapper;

    /**
     * 校验参数键名是否唯一
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public String checkConfigKeyUnique(SysConfigType config)
    {
        Long id = StringUtils.isNull(config.getId()) ? -1L : config.getId();
        SysConfigType info = configTypeMapper.checkConfigKeyUnique(config.getConfigKey());
        if (StringUtils.isNotNull(info) && info.getId().longValue() != id.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }
}
