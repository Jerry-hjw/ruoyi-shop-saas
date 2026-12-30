package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.shop.domain.ShopChangeProductPrice;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetail;
import com.ruoyi.shop.form.ShopChangeProductPriceForm;
import com.ruoyi.shop.model.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * 改价单Service接口
 *
 * @author ruoyi
 * @date 2022-02-14
 */
public interface IShopChangeProductPriceService extends IService<ShopChangeProductPrice> {

    List<ShopChangeProductPriceIndexModel> getModelListByForm(ShopChangeProductPriceForm queryForm);

    boolean createChangeProductPrice(ShopChangeProductPriceForm form, Long creatorId);

    boolean updateChangeProductPrice(ShopChangeProductPriceForm form);


    /**
     * 审批调价单
     * @param form
     * @param loginUser
     * @return
     */
    boolean checkChangeProductPrice(ShopChangeProductPriceForm form, LoginUser loginUser);

//    ShopAloneProductChangePriceDetailModel getDetailModelByQuery(ShopChangeProductPriceForm query);

    ShopProductChangePriceReturnModel importProductPriceExcel(MultipartFile file, Integer warehouseType);

    List<ShopAloneProductChangePriceDetailModel> getDataByQuery(ShopChangeProductPriceForm queryForm);

//
    BigDecimal getUnitCost(Integer warehouseType,Long productId,Long skuStockId);

    ShopProductChangePriceModel getChangePriceFormData(ShopChangeProductPriceForm queryForm);

    BigDecimal getPriceByQuery(Long productId, Integer warehouseType,Long skuStockId);

    void recordOldPrice(ShopChangeProductPriceDetail shopChangeProductPriceDetail);

    List<ShopProductChangePriceDetailExport> getExportChangeProductPrice(Long changePriceId);
}
