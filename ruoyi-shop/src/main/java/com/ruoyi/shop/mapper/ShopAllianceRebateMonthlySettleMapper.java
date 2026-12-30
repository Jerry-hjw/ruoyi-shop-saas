package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.shop.form.ShopAllianceRebateMonthlySettleForm;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleModel;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleShowModel;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 加盟商月结Mapper接口
 *
 * @author ruoyi
 * @date 2022-01-04
 */
public interface ShopAllianceRebateMonthlySettleMapper extends BaseMapper<ShopAllianceRebateMonthlySettle> {

    List<ShopAllianceRebateMonthlySettleModel> selectMonthlySettleModelList(@Param("parentId") Long parentId,
                                                                            @Param("franchiseeId") Long franchiseeId,
                                                                            @Param("franchiseeType") Integer franchiseeType,
                                                                            @Param("urbanDistrictId") Long urbanDistrictId,
                                                                            @Param("beginTime") Date beginTime,
                                                                            @Param("endTime") Date endTime);

    List<ShopAllianceRebateMonthlySettleShowModel> selectModelListByQueryForm(ShopAllianceRebateMonthlySettleForm queryForm);

}
