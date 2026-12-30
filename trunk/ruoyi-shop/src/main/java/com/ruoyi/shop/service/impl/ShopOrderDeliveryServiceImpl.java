package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopExpressCompany;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import com.ruoyi.shop.domain.ShopOrderDeliveryItem;
import com.ruoyi.shop.mapper.ShopOrderDeliveryMapper;
import com.ruoyi.shop.model.ShopDeliveryMessageMapping;
import com.ruoyi.shop.model.ShopOrderDeliveryDetail;
import com.ruoyi.shop.model.SkuSpdataModel;
import com.ruoyi.shop.model.WarehouseDeliveryReportModel;
import com.ruoyi.shop.model.ex.ShopOrderDeliveryExModel;
import com.ruoyi.shop.service.IShopExpressCompanyService;
import com.ruoyi.shop.service.IShopOrderDeliveryService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 发货Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-06
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopOrderDeliveryServiceImpl extends ServiceImpl<ShopOrderDeliveryMapper, ShopOrderDelivery> implements IShopOrderDeliveryService {

    private final ShopOrderDeliveryMapper shopOrderDeliveryMapper;
    private final IShopExpressCompanyService shopExpressCompanyService;
    private final IShopOrderService orderService;
    private final IShopExpressCompanyService expressCompanyService;

    @Override
    public List<ShopOrderDelivery> getByOrderId(Long orderId) {
        return shopOrderDeliveryMapper.getByOrderId(orderId);
    }

    @Override
    public Long getByOrderIdForInt(Long orderId) {
        return shopOrderDeliveryMapper.getByOrderIdForInt(orderId);
    }

    @Override
    public List<ShopOrderDelivery> getByRefunId(Long id) {
        return shopOrderDeliveryMapper.getByRefunId(id);
    }

    @Override
    public ShopOrderDeliveryDetail detail(Long id) {
        return this.finalFormatHandle(shopOrderDeliveryMapper.getDetail(id));
    }

    private ShopOrderDeliveryDetail finalFormatHandle(ShopOrderDeliveryDetail detail) {

        // 设置：快递公司、快递单号
        StringBuilder deliveryCompany = new StringBuilder();
        StringBuilder deliverySerialNumber = new StringBuilder();
        List<ShopExpressCompany> expressCompanyList = this.expressCompanyService.list();
        if (StringUtils.isNotBlank(detail.getWaybillNumber())) {
            List<ShopDeliveryMessageMapping> deliveryMessageMappingList = JSON.parseArray(detail.getWaybillNumber(), ShopDeliveryMessageMapping.class);
            for (ShopDeliveryMessageMapping m : deliveryMessageMappingList) {
                if (m.getId() != null && StringUtils.isNotEmpty(m.getDeliverySn())) {
                    deliveryCompany.append(CommonUtils.getCompanyNameById(expressCompanyList, m.getId())).append("、");
                    deliverySerialNumber.append(m.getDeliverySn()).append("、");
                }
            }
            if (StringUtils.isNotEmpty(deliveryCompany) && StringUtils.isNotEmpty(deliverySerialNumber)) {
                detail.setDeliveryCompany(deliveryCompany.substring(0, deliveryCompany.length() - 1));
                detail.setDeliverySerialNumber(deliverySerialNumber.substring(0, deliverySerialNumber.length() - 1));
            }
        }

        // 设置：订单
        ShopOrder shopOrder = this.orderService.getById(detail.getOrderId());
        detail.setShopOrder(shopOrder);

        return detail;
    }

    @Override
    public List<ShopOrderDeliveryExModel> getShopOrderDeliveryExModel(WarehouseDeliveryReportModel warehouseDeliveryReportModel) {
        List<ShopOrderDeliveryExModel> shopOrderDeliveryExModelList = shopOrderDeliveryMapper.getShopOrderDeliveryExModel(warehouseDeliveryReportModel);
        StringBuilder productDetail;
        StringBuilder deliveryCompany;
        StringBuffer waybillNumbers;
        for (ShopOrderDeliveryExModel shopOrderDeliveryExModel : shopOrderDeliveryExModelList) {
            //地址
            shopOrderDeliveryExModel.setReceiverDetailAddress(shopOrderDeliveryExModel.getReceiverProvince() + " "
                    + shopOrderDeliveryExModel.getReceiverCity() + " "
                    + shopOrderDeliveryExModel.getReceiverRegion() + " "
                    + shopOrderDeliveryExModel.getReceiverDetailAddress());

            productDetail = new StringBuilder();
            deliveryCompany = new StringBuilder();
            waybillNumbers = new StringBuffer();
            if (shopOrderDeliveryExModel.getShopOrderDeliveryItemList() != null) {
                for (ShopOrderDeliveryItem shopOrderDeliveryItem : shopOrderDeliveryExModel.getShopOrderDeliveryItemList()) {
                    productDetail.append(this.getProductDetail(shopOrderDeliveryItem));
                    productDetail.append("\n");
                }
            }
            shopOrderDeliveryExModel.setProductDetail(String.valueOf(productDetail));
            if (StringUtils.isNotEmpty(shopOrderDeliveryExModel.getWaybillNumber())) {
                JSONArray array = JSONArray.parseArray(shopOrderDeliveryExModel.getWaybillNumber());
                for (Object o : array) {
                    JSONObject obj = (JSONObject) o;
                    if (obj.size() > 0) {
                        waybillNumbers.append(obj.get("deliverySn"));
                        waybillNumbers.append(",");
                        ShopExpressCompany shopExpressCompany = shopExpressCompanyService.getById(Long.parseLong(String.valueOf(obj.get("id"))));
                        if (shopExpressCompany != null) {
                            deliveryCompany.append(shopExpressCompany.getCompanyName());
                            deliveryCompany.append(",");
                        }
                    }
                }
                if (StringUtils.isNotEmpty(waybillNumbers)) {
                    shopOrderDeliveryExModel.setWaybillNumbers(waybillNumbers.substring(0, waybillNumbers.length() - 1));
                    shopOrderDeliveryExModel.setDeliveryCompany(deliveryCompany.substring(0, deliveryCompany.length() - 1));
                }
            }
        }
        return shopOrderDeliveryExModelList;
    }

    @Override
    public List<ShopOrderDeliveryDetail> getByDeliVeryStatus(Integer status) {
        return shopOrderDeliveryMapper.getByDeliVeryStatus(status);
    }

    @Override
    public List<String> getWayBillInfoByOrderId(Long id) {
        List<ShopOrderDelivery> deliveryList = this.getByOrderId(id);
        List<String> list = null;
        for (ShopOrderDelivery shopOrderDelivery : deliveryList) {
            list = new ArrayList<>();
            list.add(shopOrderDelivery.getWaybillNumber());
        }
        return list;
    }

    public StringBuffer getProductDetail(ShopOrderDeliveryItem shopOrderDeliveryItem) {
        StringBuffer productDetail = new StringBuffer(shopOrderDeliveryItem.getProductName());
        if (shopOrderDeliveryItem.getProductSkuId() != null) {
            List<SkuSpdataModel> skuSpdataModelList = JSONArray.parseArray(shopOrderDeliveryItem.getProductAttr(), SkuSpdataModel.class);
            for (SkuSpdataModel skuSpdataModel : skuSpdataModelList) {
                productDetail.append("  ");
                productDetail.append(skuSpdataModel.getKey() + ":" + skuSpdataModel.getValue());
            }
        }
        productDetail.append("  ");
        productDetail.append("数量:");
        productDetail.append(shopOrderDeliveryItem.getProductQuantity().toString());
        return productDetail;
    }
}
