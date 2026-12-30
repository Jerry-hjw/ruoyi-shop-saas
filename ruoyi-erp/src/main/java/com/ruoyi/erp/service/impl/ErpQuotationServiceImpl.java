package com.ruoyi.erp.service.impl;

import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderStatusEnum;
import com.ruoyi.erp.common.enums.ErpQuotationStatusEnum;
import com.ruoyi.model.domain.ErpQuotation;
import com.ruoyi.model.domain.ErpQuotationProduct;
import com.ruoyi.erp.mapper.ErpQuotationMapper;
import com.ruoyi.model.ErpQuotationDetailModel;
import com.ruoyi.model.ErpQuotationModel;
import com.ruoyi.erp.service.IErpQuotationProductService;
import com.ruoyi.erp.service.IErpQuotationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author ligenlin
 * @create 2022-05:14-13:03
 */
@Service
public class ErpQuotationServiceImpl extends ServiceImpl<ErpQuotationMapper, ErpQuotation> implements IErpQuotationService {

    @Autowired
    private IErpQuotationProductService quotationProductService;

//    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    public ErpQuotationModel detail(Long id) {
        ErpQuotation erpQuotation = baseMapper.selectById(id);
        ErpQuotationModel erpQuotationModel = new ErpQuotationModel();
        BeanUtils.copyProperties(erpQuotation, erpQuotationModel);
        List<ErpQuotationDetailModel> models = baseMapper.getDetail(id);
        erpQuotationModel.setShopProductList(models);
        return erpQuotationModel;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveErpQuotation(ErpQuotationModel erpQuotationModel) {
        if (StringUtils.isBlank(erpQuotationModel.getShopProductListJson())) {
            throw new RuntimeException("该市场调查单商品信息为空");
        }
        List<ErpQuotationDetailModel> erpQuotationDetailList = JSONObject.parseArray(erpQuotationModel.getShopProductListJson(), ErpQuotationDetailModel.class);
        if (erpQuotationDetailList == null || erpQuotationDetailList.size() == 0) {
            throw new RuntimeException("该市场调查商品信息为空");
        }
        Integer count = this.ifExist(erpQuotationModel.getQuotationMonth(), erpQuotationModel.getSupplierId());
        if (count > 0) {
            throw new RuntimeException("该供应商已在当前月份创建过报价单并且审批通过，请勿重复报价");
        }
        ErpQuotation erpQuotation;
        if (erpQuotationModel.getId() == null) {
            erpQuotation = new ErpQuotation();
            erpQuotation.setSupplierId(erpQuotationModel.getSupplierId());
            erpQuotation.setCurrency(erpQuotationModel.getCurrency());
            erpQuotation.setAccessory(erpQuotationModel.getAccessory());
            erpQuotation.setCreator(erpQuotationModel.getCreator());
            erpQuotation.setCreateTime(new DateTime());
            erpQuotation.setRate(erpQuotationModel.getRate());
            erpQuotation.setRemark(erpQuotationModel.getRemark());
            erpQuotation.setStatus(ErpQuotationStatusEnum.CREATED.getCode());
            erpQuotation.setQuotationMonth(erpQuotationModel.getQuotationMonth());
            erpQuotation.setDays(erpQuotationModel.getDays());
            erpQuotation.setWarehouseType(erpQuotationModel.getWarehouseType());
            super.save(erpQuotation);
        } else {
            erpQuotation = this.getById(erpQuotationModel.getId());
            if (!erpQuotation.getStatus().equals(ErpQuotationStatusEnum.CREATED.getCode())) {
                throw new RuntimeException("该市场调查单不处于可修改状态");
            }
            erpQuotation.setSupplierId(erpQuotationModel.getSupplierId());
            erpQuotation.setCurrency(erpQuotationModel.getCurrency());
            erpQuotation.setAccessory(erpQuotationModel.getAccessory());
            erpQuotation.setRate(erpQuotationModel.getRate());
            erpQuotation.setRemark(erpQuotationModel.getRemark());
            erpQuotation.setWarehouseType(erpQuotationModel.getWarehouseType());
            erpQuotation.setQuotationMonth(erpQuotationModel.getQuotationMonth());
            erpQuotation.setDays(erpQuotationModel.getDays());
            super.updateById(erpQuotation);
            quotationProductService.remove(new LambdaQueryWrapper<ErpQuotationProduct>().eq(ErpQuotationProduct::getQuotationId, erpQuotation.getId()));
        }
        saveErpQuotationProduct(erpQuotation, erpQuotationDetailList);
    }

    @Override
    public List<ErpQuotationModel> queryQuotation(ErpQuotationModel erpQuotation) {
        List<ErpQuotationModel> modelList = quotationProductService.findList(erpQuotation);
        Date createBeginTime = erpQuotation.getCreateBeginTime();
        Date createEndTime = erpQuotation.getCreateEndTime();
        List<String> dateList = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        int i = 0;
        Calendar cal = Calendar.getInstance();
        while (true) {
            cal.setTime(createBeginTime);
            cal.add(Calendar.DAY_OF_YEAR, i);
            dateList.add(sdf.format(cal.getTime()));
            if (sdf.format(cal.getTime()).equals(sdf.format(createEndTime))) {
                break;
            }
            i++;
        }

        for (String s : dateList) {
            System.out.println("day " + s);
        }
        List<Long> supplierIdList = new ArrayList<>();
        for (ErpQuotationModel model : modelList) {
            if (!supplierIdList.contains(model.getSupplierId())) {
                supplierIdList.add(model.getSupplierId());
            }
        }

//        Map<Long, List<BigDecimal>> lineMap = new HashMap<>();
        List<BigDecimal> tempPriceList;
        BigDecimal datePrice = null;
        for (Long supplierId : supplierIdList) {
            tempPriceList = new ArrayList<>();
//            lineMap.put(supplierId, tempPriceList);

            for (String date : dateList) {

                for (ErpQuotationModel model : modelList) {
                    if (supplierId.compareTo(model.getSupplierId()) == 0
                            && date.equals(sdf.format(model.getCreateTime()))) {
                        datePrice = model.getPrice();

                    }
                }
                if (datePrice != null) {
                    tempPriceList.add(datePrice);
                } else {
                    if (tempPriceList.size() > 1) {
                        tempPriceList.add(tempPriceList.get(tempPriceList.size() - 1));
                    }
                }
            }
        }


        return modelList;
    }


    @Override
    public List<ErpQuotationModel> queryQuotationNew(ErpQuotationModel erpQuotation) {
        List<Long> queryProductList = new ArrayList<>();
        queryProductList.add(erpQuotation.getProductId());

        /*
         * 复合商品则要查出单品的相关数据
         */
        if (erpQuotation.getIsRemovable() != null && erpQuotation.getIsRemovable() == 1) {
            //复合商品
            ErpQuotationModel removableSearch = new ErpQuotationModel();
            BeanUtils.copyProperties(erpQuotation, removableSearch);

            Long productCombinId = quotationProductService.getProductCombinIdByProductMainId(erpQuotation.getProductId());


            queryProductList.add(productCombinId);


        } else {
            //单品
            List<Long> mainProdouctIds = quotationProductService.getProductMainIdByProductCombinId(erpQuotation.getProductId());
            if (!CollectionUtils.isEmpty(mainProdouctIds)) {
                queryProductList.addAll(mainProdouctIds);
            }
        }
        if (queryProductList.size() > 1) {
            erpQuotation.setProductId(null);
            erpQuotation.setQueryProductIdList(queryProductList);
        } else {
            erpQuotation.setQueryProductIdList(null);
        }
        return quotationProductService.findList(erpQuotation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer approveErpQuotation(ErpQuotationModel erpQuotation) {
        ErpQuotation quotation = this.getById(erpQuotation.getId());
        if (quotation == null) {
            throw new RuntimeException("该采购单不存在");
        }
        if (!ErpPurchaseOrderStatusEnum.CREATED.getCode().equals(quotation.getStatus())) {
            throw new RuntimeException("该采购单不处于待审批状态");
        }

        Integer count = this.ifExist(quotation.getQuotationMonth(), quotation.getSupplierId());
        if (count > 0) {
            throw new RuntimeException("该供应商已在当前月份创建过报价单并且审批通过，请勿重复审批");
        }
        quotation.setApprover(erpQuotation.getApprover());
        quotation.setApproveTime(new Date());
        if (ErpQuotationStatusEnum.APPROVED.getCode().equals(erpQuotation.getApproveStatus())) {
            quotation.setStatus(ErpQuotationStatusEnum.APPROVED.getCode());
        } else {
            quotation.setRejectReason(erpQuotation.getRejectReason());
            quotation.setStatus(ErpQuotationStatusEnum.REFUSE.getCode());
        }

        return this.updateById(quotation) ? 1 : 0;
    }


    public void saveErpQuotationProduct(ErpQuotation erpQuotation, List<ErpQuotationDetailModel> erpQuotationDetailList) {
        List<ErpQuotationProduct> erpQuotationProductList = new ArrayList<>();
        for (ErpQuotationDetailModel model : erpQuotationDetailList) {
            ErpQuotationProduct erpQuotationProduct = new ErpQuotationProduct();
            erpQuotationProduct.setQuotationId(erpQuotation.getId());
            erpQuotationProduct.setProductId(model.getProductId());
            erpQuotationProduct.setSkuStockId(model.getSkuStockId());
            erpQuotationProduct.setBeforePrice(model.getBeforePrice());
            erpQuotationProduct.setPrice(model.getPrice());
            erpQuotationProductList.add(erpQuotationProduct);
        }
        if (erpQuotationProductList.size() > 0) {
            quotationProductService.saveBatch(erpQuotationProductList);
        }


    }

    //判断供应商是否存在已审批的市场调查单
    private Integer ifExist(String quotationMonth, Long supplierId) {
        LambdaQueryWrapper<ErpQuotation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpQuotation::getQuotationMonth, quotationMonth);
        lqw.eq(ErpQuotation::getSupplierId, supplierId);
        lqw.eq(ErpQuotation::getStatus, ErpQuotationStatusEnum.APPROVED.getCode());
        return this.count(lqw);
    }

}
