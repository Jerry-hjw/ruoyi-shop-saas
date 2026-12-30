package com.ruoyi.smc.api.tools;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.SmcApiErrorCode;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.service.IShopRateService;
import com.ruoyi.shop.utils.TaxUtil;
import com.ruoyi.smc.model.*;
import com.ruoyi.smc.model.request.ProductDetailRequestBody;
import com.ruoyi.smc.model.response.ProductDetailResponseBody;
import com.ruoyi.smc.service.ISmcHotProductService;
import com.ruoyi.smc.service.ISmcProductService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Component
public class SmcProductApiTools extends SmcBaseTools {

    @Autowired
    private ISmcHotProductService hotProductService;
    @Autowired
    private ISmcProductService productService;
    @Autowired
    private IShopRateService shopRateService;

    public TableDataInfo getHotProductList(Integer pageIndex, Integer pageSize,  SmcRealUserModel realUser){
        List<SmcProductListModel> resultList = new ArrayList<>();
        Integer franchiseeType = realUser!=null? realUser.getFranchiseeType() : null;
        BigDecimal shareRatio = realUser!=null? realUser.getShareRatio() : BigDecimal.ZERO;
        TableDataInfo table = hotProductService.getHotList(franchiseeType, shareRatio, pageIndex,pageSize);
        List<SmcHotProductModel> list = (List<SmcHotProductModel>)table.getRows();
        for (SmcHotProductModel model : list){
            SmcProductListModel hotModel = new SmcProductListModel();
            hotModel.setId(model.getId());
            hotModel.setProductId(model.getProductId());
            hotModel.setPic(model.getPic());
            hotModel.setOriginalPrice(model.getOriginalPrice());
            hotModel.setSubTitle(model.getSubTitle());
            hotModel.setWarehouseType(model.getWarehouseType());
            hotModel.setName(model.getName());
            hotModel.setStockQuantity(model.getStockQuantity() == null ? 0 : model.getStockQuantity());
            hotModel.setPrice(model.getPrice());
            hotModel.setIsCollection(model.getIsCollection());
            hotModel.setCombinStock(model.getCombinStock());
            hotModel.setUnit(model.getUnit());
            if(franchiseeType != null){
                if (franchiseeType.equals(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode())) {
                    hotModel.setFranchiseePrice(model.getSecAgentPrice());
                } else if (franchiseeType.equals(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode())) {
                    hotModel.setFranchiseePrice(model.getAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())) {
                    hotModel.setFranchiseePrice(model.getRegionalAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())) {
                    hotModel.setFranchiseePrice(model.getProvincialAgentPrice());
                }
            }
            if(model.getCommission().compareTo(BigDecimal.ZERO) < 0) model.setCommission(BigDecimal.ZERO);
            hotModel.setCommissionPrice(model.getCommission());
            resultList.add(hotModel);
        }
        table.setRows(resultList);
        return table;
    }


    public TableDataInfo getHighCommissionList(Integer pageIndex, Integer pageSize,  SmcRealUserModel realUser){
        List<SmcProductListModel> resultList = new ArrayList<>();
        TableDataInfo table = hotProductService.getHighCommissionList(realUser.getFranchiseeType(), pageIndex, pageSize);
        Integer franchiseeType = realUser!=null? realUser.getFranchiseeType() : null;
        List<SmcHighCommissionModel> list = (List<SmcHighCommissionModel>)table.getRows();
        for (SmcHighCommissionModel model : list){
            SmcProductListModel highModel = new SmcProductListModel();
            highModel.setId(model.getId());
            highModel.setProductId(model.getProductId());
            highModel.setPic(model.getPic());
            highModel.setOriginalPrice(model.getOriginalPrice());
            highModel.setSubTitle(model.getSubTitle());
            highModel.setWarehouseType(model.getWarehouseType());
            highModel.setName(model.getName());
            highModel.setStockQuantity(model.getStockQuantity() == null ? 0 : model.getStockQuantity());
            highModel.setPrice(model.getPrice());
            highModel.setIsCollection(model.getIsCollection());
            highModel.setUnit(model.getUnit());
            highModel.setCombinStock(model.getCombinStock());
            if(franchiseeType != null){
                if (franchiseeType.equals(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode())) {
                    highModel.setFranchiseePrice(model.getSecAgentPrice());
                } else if (franchiseeType.equals(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode())) {
                    highModel.setFranchiseePrice(model.getAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())) {
                    highModel.setFranchiseePrice(model.getRegionalAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())) {
                    highModel.setFranchiseePrice(model.getProvincialAgentPrice());
                }
            }
            if(model.getCommission().compareTo(BigDecimal.ZERO) < 0) model.setCommission(BigDecimal.ZERO);
            highModel.setCommissionPrice(model.getCommission());
            resultList.add(highModel);
        }
        table.setRows(resultList);
        return table;
    }


    public void setProductDetailResponse(ProductDetailResponseBody responseBody, ProductDetailRequestBody requestBody, SmcRealUserModel realUser) {
        Integer type = requestBody.getDetailType();
//        Integer dataSource = requestBody.getDatasource();
        Long id = requestBody.getId();
        Integer warehouseType = requestBody.getWarehouseType();
        SmcProductDetailModel detail;
        Integer franchiseeType = realUser!=null? realUser.getFranchiseeType() : null;
        BigDecimal shareRatio = realUser!=null? realUser.getShareRatio() : BigDecimal.ZERO;
        if(type.equals(1)){
            detail = productService.getDetailByActivity(franchiseeType, shareRatio, id);
        }else if (type.equals(2)){
            detail = productService.getDetailBySeckill(shareRatio, id);
        }else {
            detail = productService.getDetail(franchiseeType, shareRatio, id, warehouseType);
        }
        if(detail == null){
            throw new ApiException(SmcApiErrorCode.CODE_3001.getCode(), SmcApiErrorCode.CODE_3001.getMessage());
        }else {
            responseBody.setId(detail.getId());
            responseBody.setDetailHtml(detail.getDetailMobileHtml());
            responseBody.setName(detail.getName());
            responseBody.setSubTitle(detail.getSubTitle());
            responseBody.setSpecType(detail.getSpecType());
            //多图
            if (StringUtils.isNotEmpty(detail.getAlbumPics())) {
                responseBody.setAlbum((detail.getPic() + "," + detail.getAlbumPics()).split(","));
            } else {
                responseBody.setAlbum(new String[]{detail.getPic()});
            }
            responseBody.setWarehouseType(detail.getWarehouseType());
            responseBody.setStockQuantity(detail.getStock());
            responseBody.setIsCollection(detail.getIsCollection());
            responseBody.setPrice(detail.getPrice());
            responseBody.setOriginalPrice(detail.getOriginalPrice());
            if(franchiseeType != null){
                if (franchiseeType.equals(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode())) {
                    responseBody.setFranchiseePrice(detail.getSecAgentPrice());
                } else if (franchiseeType.equals(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode())) {
                    responseBody.setFranchiseePrice(detail.getAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())) {
                    responseBody.setFranchiseePrice(detail.getRegionalAgentPrice());
                }else if (franchiseeType.equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())) {
                    responseBody.setFranchiseePrice(detail.getProvincialAgentPrice());
                }
            }
            if(detail.getCommission().compareTo(BigDecimal.ZERO) < 0) detail.setCommission(BigDecimal.ZERO);
            responseBody.setCommissionPrice(detail.getCommission());
            //添加相关品牌信息
            responseBody.setBrandId(detail.getBrandId());
            responseBody.setBrandName(detail.getBrandName());
            responseBody.setBrandPic(detail.getBrandPic());
            responseBody.setUnit(detail.getUnit());
            responseBody.setSale(detail.getSale());
            responseBody.setCombinStock(detail.getCombinStock());

            //添加默认价格的预计税费
            Long rateTemplateId = detail.getRateTemplateId();
            if (rateTemplateId != null){
                TaxUtil.setShopRate(shopRateService.getByRateTemplateId(rateTemplateId));
                responseBody.setTax((TaxUtil.calcSellPrice(responseBody.getPrice(), WarehouseTypeEnum.convert(warehouseType))).subtract(responseBody.getPrice()));
            }
        }
    }


    public TableDataInfo searchProduct(Integer pageIndex, Integer pageSize,
                                       Integer[] warehouseType, Boolean sortByComprehensive,
                                       Boolean isSortBySalesDesc, Boolean isSortByPriceAsc,
                                       Boolean isSortByCreateTimeDesc, String searchValue,BigDecimal minPrice,
                                       BigDecimal maxPrice,Long[] brandId, Long[] categoryId, SmcRealUserModel realUser){

        TableDataInfo table;
        Integer franchiseeType = realUser!=null? realUser.getFranchiseeType() : null;
        BigDecimal shareRatio = realUser!=null? realUser.getShareRatio() : BigDecimal.ZERO;
        return productService.searchProduct(franchiseeType, shareRatio, pageIndex, pageSize, warehouseType, sortByComprehensive, isSortBySalesDesc, isSortByPriceAsc, isSortByCreateTimeDesc, searchValue, minPrice, maxPrice, brandId, categoryId);
    }

}
