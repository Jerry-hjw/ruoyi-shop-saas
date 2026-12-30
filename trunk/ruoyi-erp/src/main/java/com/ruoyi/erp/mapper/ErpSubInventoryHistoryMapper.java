package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpSubInventoryHistory;
import com.ruoyi.model.ErpSubInventoryHistoryModel;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2022-06-27
 */
public interface ErpSubInventoryHistoryMapper extends BaseMapper<ErpSubInventoryHistory> {

    List<ErpSubInventoryHistoryModel> selectInventoryHistoryList(ErpSubInventoryHistoryModel erpInventoryHistory);

}
