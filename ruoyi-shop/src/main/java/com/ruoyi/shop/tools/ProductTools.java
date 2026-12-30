package com.ruoyi.shop.tools;

import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.domain.ShopCodeOriginWinery;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.service.IShopCodeOriginWineryService;
import com.ruoyi.shop.service.IShopProductAttributeService;
import com.ruoyi.shop.service.IShopProductCategoryService;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysDictDataService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author haojun.wu
 */
@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ProductTools {

//    private final Logger logger = LoggerFactory.getLogger(this.getClass());

//    private final IShopProductService productService;
    private final IShopProductCategoryService productCategoryService;
//    private final IShopCodeOriginNationService codeOriginNationService;
    private final IShopCodeOriginWineryService codeOriginWineryService;
    private final ISysDictDataService sysDictDataService;
    private final IShopProductAttributeService shopProductAttributeService;

//    /**
//     * 生成货号
//     */
//    public String assembleProductSn(Long categoryId, String wineryCode, String definitionCode, String year, String capacityName) {
//
//        // ① 酒類代碼
//        String categoryCode = this.productCategoryService.getById(categoryId).getCategoryCode();
//
//        // ② 生產酒莊及系列代碼 wineryCode
//
//        // ③ 自編代號
//
//        // ④ 年份代号
//        String yearCode = this.getYearCode(year);
//
//        // ⑤ 容量 capacityCode
//        String capacityCode = this.sysDictDataService.selectDictLabel("capacity_enum", capacityName);
//
//        // ⑥ 入仓序号（XXXXX 五位數字累計序列）
//        String latestNumber = this.getLatestNumber();
//
//        return categoryCode + wineryCode + definitionCode + yearCode + capacityCode + latestNumber;
//    }

    /**
     * 生成货号
     */
    public String assembleProductSn(Long categoryId, Long codeOriginWineryId, String definitionCode, List<ShopProductAttributeValue> shopProductAttributeValueList) {

        // ① 酒類代碼
        String categoryCode = this.productCategoryService.getById(categoryId).getCategoryCode();

        // ② 生產酒莊及系列代碼 wineryCode
        ShopCodeOriginWinery shopCodeOriginWinery = codeOriginWineryService.getById(codeOriginWineryId);

        String wineryCode = shopCodeOriginWinery.getCode();

        // ③ 自編代號

        String yearCode = "";
        String capacityCode = "";

        for (ShopProductAttributeValue shopProductAttributeValue : shopProductAttributeValueList) {
            ShopProductAttribute shopProductAttribute = shopProductAttributeService.getById(shopProductAttributeValue.getProductAttributeId());
            if ("年份".equals(shopProductAttribute.getName())) {
                // ④ 年份代号
                yearCode = this.getYearCode(shopProductAttributeValue.getValue());
            }
            if ("容量".equals(shopProductAttribute.getName())) {
                // ⑤ 容量 capacityCode
                capacityCode = this.sysDictDataService.selectDictValue("capacity_enum", shopProductAttributeValue.getValue());
            }
        }

        // ⑥ 入仓序号（XXXXX 五位數字累計序列）
//        String latestNumber = this.getLatestNumber();

        return categoryCode + wineryCode + definitionCode + yearCode + capacityCode;
    }

    private String getYearCode(String year) {
        if (StringUtils.isBlank(year)) {
            return "NV";
        }

        if (!CommonUtils.isNumeric(year.trim())) {
            return "NV";
        }

        String result;
        try {
            result = year.trim().substring(year.length() - 2);
        } catch (Exception e) {
            result= "NV";
        }

        return result;
    }

//    private String getLatestNumber() {
//        Integer currentProductQuantity = this.productService.getLatestProductQuantity();
//        if (currentProductQuantity == null) {
//            return "00000";
//        } else {
//            int latestNumber = currentProductQuantity + 1;
//            if (latestNumber < 10) {
//                return "0000" + latestNumber;
//            } else if (latestNumber < 100) {
//                return "000" + latestNumber;
//            } else if (latestNumber < 1000) {
//                return "00" + latestNumber;
//            } else if (latestNumber < 10000) {
//                return "0" + latestNumber;
//            } else {
//                return String.valueOf(latestNumber);
//            }
//        }
//    }
    public String buildAlcoholProductRFID(Long categoryId, Long codeOriginWineryId, String definitionCode,  List<ShopProductAttributeValue> shopProductAttributeValueList){
        // ① 酒類分类rf代碼
        String categoryRfidCode = this.productCategoryService.getById(categoryId).getRfidCode();
        // ② 生產酒莊及系列代碼 rfidCode
        String wineryRfidCode = codeOriginWineryService.getById(codeOriginWineryId).getRfidCode();

        String yearCode = "";
        String capacityCode = "";
        for (ShopProductAttributeValue shopProductAttributeValue : shopProductAttributeValueList) {
            ShopProductAttribute shopProductAttribute = shopProductAttributeService.getById(shopProductAttributeValue.getProductAttributeId());
            if ("年份".equals(shopProductAttribute.getName())) {
                // ③ 年份代号
                yearCode = this.getRfidYearCode(shopProductAttributeValue.getValue());
            }
            if ("容量".equals(shopProductAttribute.getName())) {
                // ④ 容量 capacityCode
                capacityCode = this.sysDictDataService.selectDictValue("capacity_code_enum", shopProductAttributeValue.getValue());
            }
        }
        return categoryRfidCode + wineryRfidCode + definitionCode + yearCode + capacityCode;
    }

//    public String buildAlcoholProductRFID(Long categoryId, Long codeOriginWineryId,  List<ShopProductAttributeValue> shopProductAttributeValueList){
//        // ① 酒類分类rf代碼
//        String categoryRfidCode = this.productCategoryService.getById(categoryId).getRfidCode();
//        // ② 生產酒莊及系列代碼 rfidCode
//        String wineryRfidCode = codeOriginWineryService.getById(codeOriginWineryId).getRfidCode();
//
//        String yearCode = "";
//        String capacityCode = "";
//        for (ShopProductAttributeValue shopProductAttributeValue : shopProductAttributeValueList) {
//            ShopProductAttribute shopProductAttribute = shopProductAttributeService.getById(shopProductAttributeValue.getProductAttributeId());
//            if ("年份".equals(shopProductAttribute.getName())) {
//                // ③ 年份代号
//                yearCode = this.getRfidYearCode(shopProductAttributeValue.getValue());
//            }
//            if ("容量".equals(shopProductAttribute.getName())) {
//                // ④ 容量 capacityCode
//                capacityCode = this.sysDictDataService.selectDictValue("capacity_code_enum", shopProductAttributeValue.getValue());
//            }
//        }
//        return categoryRfidCode + wineryRfidCode + yearCode + capacityCode;
//    }

    private String getRfidYearCode(String year) {
        if (StringUtils.isBlank(year)) {
            return "0000";
        }

        if (!CommonUtils.isNumeric(year.trim())) {
            return "0000";
        }

        String result ;
        try {
            result = year.trim();
        } catch (Exception e) {
            result= "0000";
        }

        return result;
    }

    public BigDecimal setShopPrice(Object obj, Integer franchiseeType) throws Exception {
        if(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().equals(franchiseeType)){
            return (BigDecimal) obj.getClass().getMethod("getAgentPrice").invoke(obj,null);
        }else if(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().equals(franchiseeType)){
            return (BigDecimal) obj.getClass().getMethod("getSecAgentPrice").invoke(obj,null);
        }else if(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().equals(franchiseeType)){
            return (BigDecimal) obj.getClass().getMethod("getRegionalAgentPrice").invoke(obj,null);
        }else if(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().equals(franchiseeType)){
            return (BigDecimal) obj.getClass().getMethod("getProvincialAgentPrice").invoke(obj,null);
        }else{
            return (BigDecimal) obj.getClass().getMethod("getPrice").invoke(obj,null);
        }
    }
}
