package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * PrivacyPolicyResponseBody
 *
 * @author haojun.wu
 */
public class GetMemberCartItemResponseBody extends ResponseBody {

    @ApiModelProperty(value = "保税仓购物车列表")
    private List<GetMemberCartItemModel> getMemberCartItemBondedModels;
    @ApiModelProperty(value = "国内仓购物车列表")
    private List<GetMemberCartItemModel> getMemberCartItemDomesticModels;
    @ApiModelProperty(value = "海外仓购物车列表")
    private List<GetMemberCartItemModel> getMemberCartItemOverseasModels;

    public List<GetMemberCartItemModel> getGetMemberCartItemBondedModels() {
        return getMemberCartItemBondedModels;
    }

    public void setGetMemberCartItemBondedModels(List<GetMemberCartItemModel> getMemberCartItemBondedModels) {
        this.getMemberCartItemBondedModels = getMemberCartItemBondedModels;
    }

    public List<GetMemberCartItemModel> getGetMemberCartItemDomesticModels() {
        return getMemberCartItemDomesticModels;
    }

    public void setGetMemberCartItemDomesticModels(List<GetMemberCartItemModel> getMemberCartItemDomesticModels) {
        this.getMemberCartItemDomesticModels = getMemberCartItemDomesticModels;
    }

    public List<GetMemberCartItemModel> getGetMemberCartItemOverseasModels() {
        return getMemberCartItemOverseasModels;
    }

    public void setGetMemberCartItemOverseasModels(List<GetMemberCartItemModel> getMemberCartItemOverseasModels) {
        this.getMemberCartItemOverseasModels = getMemberCartItemOverseasModels;
    }
}
