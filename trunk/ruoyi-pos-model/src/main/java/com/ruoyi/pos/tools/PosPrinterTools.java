package com.ruoyi.pos.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.erp.common.enums.RfidPrintStatusEnum;
import com.ruoyi.erp.common.enums.RfidRetypeStatusEnum;
import com.ruoyi.model.domain.ErpPrintSetting;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.PrintWarehouseRfidModel;
import com.ruoyi.erp.service.IErpPrintSettingService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.pos.model.PosNeedPrintRfidModel;
import com.ruoyi.pos.model.request.PrintRfidCallbackRequestBody;
import com.ruoyi.pos.model.response.GetPrintRfidListResponseBody;
import com.ruoyi.pos.model.response.PrintRfidCallbackResponseBody;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PosPrinterTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IShopProductService shopProductService;
    private final ISysConfigService sysConfigService;
    private final IErpWarehouseService erpWarehouseService;
    private final IErpPrintSettingService erpPrintSettingService;

    /**
     * 需要打印的数据：
     * 批次号不为空，根据批次号分批返回数据
     */
    public void getPrintRfidList(GetPrintRfidListResponseBody responseBody) {
        int printerStatus = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.TOTAL_PRINTING_STATUS));
        if (CommonStatus.OK.getCode() == printerStatus) {
            List<PrintWarehouseRfidModel> warehouseRfidModelList = erpWarehouseProductsService.getWarehouseModel();
            List<PosNeedPrintRfidModel> needPrintRfidModelList = new ArrayList<>();
            if (warehouseRfidModelList != null && warehouseRfidModelList.size() > 0) {
                PrintWarehouseRfidModel warehouseRfidModel = warehouseRfidModelList.get(0);
                List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.getListByPrintBatchNumber(warehouseRfidModel.getPrintBatchNumber());
                logger.info("本批次RFID：" + warehouseRfidModel.getRfidStr());
                if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
                    for (ErpWarehouseProducts warehouseProducts : warehouseProductsList) {
                        try {
                            PosNeedPrintRfidModel needPrintRfidModel = new PosNeedPrintRfidModel();
                            needPrintRfidModel.setContent(warehouseProducts.getProductName());
                            needPrintRfidModel.setProductCode(warehouseProducts.getProductCode());
                            needPrintRfidModel.setRfid(warehouseProducts.getRfid());
                            needPrintRfidModelList.add(needPrintRfidModel);
                            //重打标记为是时，更新重打标记为否
                            if (warehouseProducts.getRetypeTime() != null
                                    && warehouseProducts.getRetypeStatus() != null
                                    && warehouseProducts.getRetypeStatus().equals(RfidRetypeStatusEnum.YES.getCode())) {
                                warehouseProducts.setRetypeStatus(RfidRetypeStatusEnum.NO.getCode());
                                erpWarehouseProductsService.updateById(warehouseProducts);
                            }
                        } catch (Exception e) {
                            logger.info(e.getMessage(), e);
                            //出现重复重新生成
                            updateWarehouseProduct(warehouseProducts.getRfid());
                        }
                    }
                }
                responseBody.setIsHaveNextBatch(warehouseRfidModelList.size() > 1);
                responseBody.setLabelType(warehouseRfidModel.getPrintLabelType());

                //装配标签数据
                getPrintConfig(responseBody, warehouseRfidModel.getPrintLabelType());
            }
            needPrintRfidModelList.sort(Comparator.comparing(PosNeedPrintRfidModel::getProductCode));
            responseBody.setPosPrintRfidModelList(needPrintRfidModelList.stream().distinct().collect(Collectors.toList()));
        }
        responseBody.setPrinterStatus(printerStatus);
    }

    private void updateWarehouseProduct(String rfid) {
        List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.list(new LambdaQueryWrapper<ErpWarehouseProducts>()
                .eq(ErpWarehouseProducts::getRfid, rfid));
        if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
            for (ErpWarehouseProducts warehouseProducts : warehouseProductsList) {
                ShopProduct shopProduct = shopProductService.getById(warehouseProducts.getProductId());
                String newRfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                if (StringUtils.isNotEmpty(shopProduct.getRfId())) {
                    newRfid = erpWarehouseService.buildRfid(shopProduct.getRfId(), warehouseProducts);
                } else {
                    while (erpWarehouseProductsService.getByRfid(rfid) != null) {
                        newRfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                    }
                }
                warehouseProducts.setRfid(newRfid);
                erpWarehouseProductsService.updateById(warehouseProducts);
            }
        }
    }

    public void updatePrintResult(PrintRfidCallbackResponseBody responseBody, PrintRfidCallbackRequestBody requestBody) {
        ErpWarehouseProducts warehouseProducts = erpWarehouseProductsService.getOne(new LambdaQueryWrapper<ErpWarehouseProducts>()
                .eq(ErpWarehouseProducts::getProductCode, requestBody.getProductCode()));
//        warehouseProducts.setRfid(requestBody.getRfid());
        warehouseProducts.setUpdateTime(new Date());
        warehouseProducts.setPrintStatus(requestBody.getPrintStatus());
        boolean result = erpWarehouseProductsService.updateById(warehouseProducts);
        if (requestBody.getPrintStatus().equals(RfidPrintStatusEnum.PRINTING_FAILED.getCode())) {
            SysConfig sysConfig = sysConfigService.selectSysConfigByKey(SystemConfigConstant.TOTAL_PRINTING_STATUS);
            sysConfig.setConfigValue(CommonStatus.DISABLE.getCode().toString());
            sysConfigService.updateConfig(sysConfig);

            SysConfig reasonSysConfig = sysConfigService.selectSysConfigByKey(SystemConfigConstant.REASON_FOR_PRINTING_PAUSE);
            reasonSysConfig.setConfigValue(requestBody.getResponseMessage());
            sysConfigService.updateConfig(reasonSysConfig);
        }
        responseBody.setResult(result);
        if (result) {
            responseBody.setMessage("更新成功");
        } else {
            responseBody.setMessage("更新失败");
        }
    }

    private void getPrintConfig(GetPrintRfidListResponseBody responseBody, Integer printLabelType) {
        List<ErpPrintSetting> printSettingList = erpPrintSettingService.list();
        if (printSettingList != null && printSettingList.size() > 0) {
            for (ErpPrintSetting printSetting : printSettingList) {
                if (printLabelType.equals(printSetting.getPrintLabelType())) {
                    responseBody.setPrintSpeed(printSetting.getPrintSpeed());
                    responseBody.setPrintDarkness(printSetting.getPrintDarkNess());
                    responseBody.setPrintDPI(printSetting.getPrintDpi());
                    responseBody.setLabelHeight(printSetting.getLabelHeight().floatValue());
                    responseBody.setLabelWidth(printSetting.getLabelWidth().floatValue());
                    responseBody.setGapHeight(printSetting.getGapHeight().floatValue());
                    responseBody.setNameX(printSetting.getNameX().floatValue());
                    responseBody.setNameY(printSetting.getNameY().floatValue());
                    responseBody.setCodeX(printSetting.getCodeX().floatValue());
                    responseBody.setCodeY(printSetting.getCodeY().floatValue());
                    responseBody.setNameFontSize(printSetting.getNameFontSize().floatValue());
                    responseBody.setNameIsMultiLine(Boolean.parseBoolean(printSetting.getNameIsMultiLine()));
                    responseBody.setNameMaxLength(printSetting.getNameMaxLength());
                    responseBody.setCodeScale(printSetting.getCodeScale());
                    responseBody.setRfidLockPwd(printSetting.getRfidLockPwd());
                }
            }
        }
    }

}
