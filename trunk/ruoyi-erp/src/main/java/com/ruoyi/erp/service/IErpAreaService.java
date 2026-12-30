package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.AreaModel;

import java.util.List;
import java.util.Map;

/**
 * 商城地区Service接口
 *
 * @author ruoyi
 * @date 2021-04-13
 */
public interface IErpAreaService extends IService<ErpArea> {

    /**
     * 跟据LEVEL获取AREA
     *
     * @param level
     * @return Map(id, name)
     */
    Map<String, String> getAreaListByLevel(Integer level);

    /**
     * 获取未被仓库绑定的地区
     *
     * @param level
     * @return
     */
    Map<String, String> listUnuseArea(int level, int warehouseType);

    List<AreaModel> getAreaModelList();
}
