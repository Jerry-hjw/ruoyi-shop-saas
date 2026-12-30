package com.ruoyi.smc.api.tools;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.SmcApiErrorCode;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.domain.ShopActivity;
import com.ruoyi.smc.model.SmcHotProductModel;
import com.ruoyi.smc.model.SmcProductListModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.service.ISmcActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class SmcActivityApiTools extends SmcBaseTools{

    @Autowired
    private ISmcActivityService activityService;

    public TableDataInfo getActivityList(Integer pageIndex, Integer pageSize){
        TableDataInfo table= activityService.getList(pageIndex, pageSize);
        return table;
    }

    public void checkActivityValid(Long id){
        ShopActivity activity= activityService.getDetail(id);
        if(activity == null){
            throw new ApiException(SmcApiErrorCode.CODE_2001.getCode(), SmcApiErrorCode.CODE_2001.getMessage());
        }else {
            if (activity.getAuditStatus().equals(ActivityAuditStatusEnums.approved.getCode())){
                Date today = new Date();
                if(activity.getBeginTime().compareTo(today) > 0){
                    throw new ApiException(SmcApiErrorCode.CODE_2003.getCode(), SmcApiErrorCode.CODE_2003.getMessage());
                }else if (activity.getEndTime().compareTo(today) <= 0){
                    throw new ApiException(SmcApiErrorCode.CODE_2002.getCode(), SmcApiErrorCode.CODE_2002.getMessage());
                }else if (!activity.getStatus().equals("1")){
                    throw new ApiException(SmcApiErrorCode.CODE_2004.getCode(), SmcApiErrorCode.CODE_2004.getMessage());
                }
            }else {
                throw new ApiException(SmcApiErrorCode.CODE_2005.getCode(), SmcApiErrorCode.CODE_2005.getMessage());
            }
        }
    }

    public TableDataInfo getProductList(Integer pageIndex, Integer pageSize, Long id, SmcRealUserModel realUser){
        List<SmcProductListModel> resultList = new ArrayList<>();
        Integer franchiseeType = realUser!=null? realUser.getFranchiseeType() : null;
        BigDecimal shareRatio = realUser!=null? realUser.getShareRatio() : BigDecimal.ZERO;
        TableDataInfo table= activityService.getProductList(id,franchiseeType, shareRatio, pageIndex, pageSize);
        List<SmcHotProductModel> list = (List<SmcHotProductModel>)table.getRows();
        for (SmcHotProductModel model : list){
            SmcProductListModel pModel = new SmcProductListModel();
            pModel.setId(model.getId());
            pModel.setProductId(model.getProductId());
            pModel.setPic(model.getPic());
            pModel.setOriginalPrice(model.getOriginalPrice());
            pModel.setSubTitle(model.getSubTitle());
            pModel.setWarehouseType(model.getWarehouseType());
            pModel.setName(model.getName());
            pModel.setStockQuantity(model.getStockQuantity() == null ? 0 : model.getStockQuantity());
            pModel.setPrice(model.getPrice());
            pModel.setIsCollection(model.getIsCollection());
            pModel.setCombinStock(model.getCombinStock());
            pModel.setUnit(model.getUnit());
            if(franchiseeType != null){
                if (franchiseeType.equals(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode())) {
                    pModel.setFranchiseePrice(model.getSecAgentPrice());
                } else if (franchiseeType.equals(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode())) {
                    pModel.setFranchiseePrice(model.getAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())) {
                    pModel.setFranchiseePrice(model.getRegionalAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())) {
                    pModel.setFranchiseePrice(model.getProvincialAgentPrice());
                }
            }
            pModel.setCommissionPrice(model.getCommission());
            resultList.add(pModel);
        }
        table.setRows(resultList);
        return  table;
    }

}
