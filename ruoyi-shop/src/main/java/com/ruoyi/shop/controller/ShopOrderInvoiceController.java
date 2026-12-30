package com.ruoyi.shop.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.JsonFormatUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderInvoiceModel;
import com.ruoyi.shop.model.KeyValueModel;
import com.ruoyi.shop.model.ShopOrderFormModel;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 订单发票Controller
 *
 * @author ruoyi
 * @date 2021-04-28
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/invoice" )
public class ShopOrderInvoiceController extends BaseController {

    private final IShopOrderService iShopOrderService;

    /**
     * 查询订单发票列表
     */
    @PreAuthorize("@ss.hasPermi('shop:invoice:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrder shopOrder)
    {
        startPage();
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        if (shopOrder.getStatus() != null){
            lqw.eq(ShopOrder::getStatus ,shopOrder.getStatus());
        }
        if (shopOrder.getOrderType() != null){
            lqw.eq(ShopOrder::getOrderType ,shopOrder.getOrderType());
        }
        if (shopOrder.getOrderSn() != null){
            lqw.like(ShopOrder::getOrderSn,shopOrder.getOrderSn());
        }
        if (StringUtils.isNotEmpty(shopOrder.getBeginTime()) && StringUtils.isNotEmpty(shopOrder.getEndTime())){
            lqw.ge(ShopOrder::getCreateTime,shopOrder.getBeginTime());
            String timeStr = shopOrder.getEndTime().replaceAll("00:00:00", "");
            lqw.le(ShopOrder::getCreateTime,timeStr + "23:59:59");
        }
        if (StringUtils.isNotNull(shopOrder.getBillStatus())){
            lqw.eq(ShopOrder::getBillStatus,shopOrder.getBillStatus());
        }
        lqw.eq(ShopOrder::getBillType,1);
        lqw.orderByDesc(ShopOrder::getBillTime);
        List<ShopOrder> list = iShopOrderService.list(lqw);
        for (ShopOrder order : list){
            String billHeader = order.getBillHeader();
            if (billHeader != null){
                List<KeyValueModel> keyValueModelList = JSON.parseArray(billHeader,KeyValueModel.class);
                for (KeyValueModel keyValueModel : keyValueModelList){
                    String key = keyValueModel.getKey();
                    if ("发票抬头".equals(key)){
                        order.setBillHeaderType(keyValueModel.getValue());
                    }
                    if ("抬头类型".equals(key)){
                        order.setBillHeaderContent(keyValueModel.getValue());
                    }
                }
            }
        }
        return getDataTable(list);
    }

    /**
     * 导出订单发票列表
     */
    @PreAuthorize("@ss.hasPermi('shop:invoice:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopOrder shopOrder) {
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>(shopOrder);
        List<ShopOrder> list = iShopOrderService.list(lqw);
        List<ShopOrderInvoiceModel> shopOrderInvoiceModelList = new ArrayList<>();
        for (ShopOrder order : list){
            ShopOrderInvoiceModel shopOrderInvoiceModel = new ShopOrderInvoiceModel();
            shopOrderInvoiceModel.setBillHeader(JsonFormatUtil.jsonFormat(order.getBillHeader()));
            shopOrderInvoiceModel.setBillType(order.getBillType());
            shopOrderInvoiceModel.setCreateTime(order.getCreateTime());
            shopOrderInvoiceModel.setOrderSn(order.getOrderSn());
            shopOrderInvoiceModel.setBillStatus(order.getBillStatus());
            shopOrderInvoiceModel.setTotalAmount(order.getTotalAmount());
            shopOrderInvoiceModelList.add(shopOrderInvoiceModel);
        }
        ExcelUtil<ShopOrderInvoiceModel> util = new ExcelUtil<>(ShopOrderInvoiceModel.class);
        return util.exportExcel(shopOrderInvoiceModelList, "invoice" );
    }

    /**
     * 获取订单发票详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:invoice:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        ShopOrder shopOrder = iShopOrderService.getById(id);
        ShopOrderFormModel shopOrderFormModel = new ShopOrderFormModel();
        shopOrderFormModel.setBillReceiverEmail(shopOrder.getBillReceiverEmail());
        shopOrderFormModel.setBillReceiverPhone(shopOrder.getBillReceiverPhone());
        shopOrderFormModel.setBillRemark(shopOrder.getBillRemark());
        shopOrderFormModel.setReceiverName(shopOrder.getReceiverName());
        shopOrderFormModel.setBillStatus(shopOrder.getBillStatus());
        shopOrderFormModel.setId(shopOrder.getId());
        shopOrderFormModel.setBillTax(shopOrder.getBillTax());
        shopOrderFormModel.setBillDepositAccount(shopOrder.getBillDepositAccount());
        shopOrderFormModel.setBillDepositBank(shopOrder.getBillDepositBank());
        shopOrderFormModel.setBillEnterpriseAddress(shopOrder.getBillEnterpriseAddress());
        shopOrderFormModel.setBillEnterpriseTelephone(shopOrder.getBillEnterpriseTelephone());
        String billHeaderJson = shopOrder.getBillHeader();
        if (shopOrder.getBillType() == 0){
            shopOrderFormModel.setBillType("不开发票");
        }else if (shopOrder.getBillType() == 1){
            shopOrderFormModel.setBillType("电子发票");
        }else {
            shopOrderFormModel.setBillType("纸质发票");
        }
        if (StringUtils.isNotNull(billHeaderJson)){
            List<Map<String,Object>> list = (List<Map<String, Object>>)JSON.parse(billHeaderJson);
            for (Map<String,Object> map : list){
                String key = (String) map.get("key");
                if ("发票抬头".equals(key)){
                    shopOrderFormModel.setBillHeader((String) map.get("value"));
                }
                if ("抬头类型".equals(key)){
                    shopOrderFormModel.setBillHeaderType((String) map.get("value"));
                }
            }
        }
        return AjaxResult.success(shopOrderFormModel);
    }

    /**
     * 新增订单发票
     */
    @PreAuthorize("@ss.hasPermi('shop:invoice:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopOrder shopOrder) {
        return toAjax(iShopOrderService.save(shopOrder) ? 1 : 0);
    }

    /**
     * 修改订单发票
     */
    @PreAuthorize("@ss.hasPermi('shop:invoice:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOrderFormModel shopOrderFormModel) {
        ShopOrder shopOrder = iShopOrderService.getById(shopOrderFormModel.getId());
        shopOrder.setBillStatus(shopOrderFormModel.getBillStatus());
        if (shopOrderFormModel.getBillStatus() == 1){
            shopOrder.setBillRemark(shopOrderFormModel.getBillRemark());
        }
        return toAjax(iShopOrderService.updateById(shopOrder) ? 1 : 0);
    }

    /**
     * 删除订单发票
     */
    @PreAuthorize("@ss.hasPermi('shop:invoice:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopOrderService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 订单发票详细
     */
    @PreAuthorize("@ss.hasPermi('shop:invoice:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderService.getById(id));
    }

}
