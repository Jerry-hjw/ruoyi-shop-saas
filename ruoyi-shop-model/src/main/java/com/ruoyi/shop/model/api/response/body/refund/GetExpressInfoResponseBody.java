package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.domain.ShopExpressCompany;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetExpressInfoResponseBody extends ResponseBody {
    @ApiModelProperty(value = "快递公司")
    private String company;

    @ApiModelProperty(value = "快递单号")
    private String number;

    @ApiModelProperty(value = "仓库")
    private String warehouseName;

    @ApiModelProperty(value = "寄回地址")
    private String area;

    @ApiModelProperty(value = "快递公司集合")
    private List<ShopExpressCompany> expressCompanyList;

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public List<ShopExpressCompany> getExpressCompanyList() {
        return expressCompanyList;
    }

    public void setExpressCompanyList(List<ShopExpressCompany> expressCompanyList) {
        this.expressCompanyList = expressCompanyList;
    }
}
