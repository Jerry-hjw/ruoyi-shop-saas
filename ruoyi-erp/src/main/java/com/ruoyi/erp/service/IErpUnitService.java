package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpUnit;

import java.util.Map;

/**
 * 计量单位Service接口
 *
 * @author ruoyi
 * @date 2021-04-08
 */
public interface IErpUnitService extends IService<ErpUnit> {
    /**
     * 获取所有UNIT 数据
     *
     * @return Map(key : id, value : name)
     */
    Map<Long, String> getAllUnitList();

//    Boolean doOperate();

}
