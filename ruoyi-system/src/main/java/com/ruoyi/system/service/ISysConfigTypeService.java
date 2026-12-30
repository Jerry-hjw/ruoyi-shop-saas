package com.ruoyi.system.service;

import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysConfigType;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 参数配置Service接口
 *
 * @author ruoyi
 * @date 2020-08-03
 */
public interface ISysConfigTypeService extends IService<SysConfigType> {


    /**
     * 校验参数键名是否唯一
     *
     * @param config 参数信息
     * @return 结果
     */
    public String checkConfigKeyUnique(SysConfigType config);

}
