package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpStockOutStatusEnum;
import com.ruoyi.erp.common.enums.StockInStatusEnum;
import com.ruoyi.erp.common.enums.StockInTypeEnum;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.erp.service.IErpStockInService;
import com.ruoyi.erp.service.IErpStockOutDetailService;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.kuaidi100.model.KuaidiResponse;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.domain.ShopPortionReturnProduct;
import com.ruoyi.shop.handler.KuaidiHandler;
import com.ruoyi.shop.handler.RefundHandler;
import com.ruoyi.shop.handler.RefundQueryHandler;
import com.ruoyi.shop.model.UpdateOrderStatusModel;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.service.IShopPortionReturnProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 订单退货申请Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/orderReturnApply" )
public class ShopOrderReturnApplyController extends BaseController {

    @Qualifier("shopOrderRefundApplyService")
    private final IShopOrderReturnApplyService shopOrderRefundApplyService;
    private final RefundHandler refundHandler;
    private final TokenService tokenService;
    private final KuaidiHandler kuaidiHandler;
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    private final RefundQueryHandler refundQueryHandler;
    private final IErpStockInService erpStockInService;
    private final IErpStockOutService erpStockOutService;
    private final IErpStockOutDetailService erpStockOutDetailService;
    private final IShopOrderItemService shopOrderItemService;

    /**
     * 查询订单退货申请列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnApply:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrderReturnApply shopOrderReturnApply)
    {
        startPage();
        List<ShopOrderReturnApply> list = shopOrderRefundApplyService.getList(shopOrderReturnApply);
        if (shopOrderReturnApply.getQueryType() != null) {
            List<ShopOrderReturnApply> newList = new ArrayList<>();
            list.forEach(orderReturnApply -> {
                ErpStockIn stockIn = erpStockInService.getOne(new LambdaQueryWrapper<ErpStockIn>()
                        .eq(ErpStockIn::getInType, StockInTypeEnum.OFFLINE_SALES_REFUND.getCode())
                        .in(ErpStockIn::getStatus, Arrays.asList(StockInStatusEnum.APPROVED.getCode(), StockInStatusEnum.COMPETED.getCode()))
                        .eq(ErpStockIn::getDeliveryInBillNumber, orderReturnApply.getOrderSn()));
                if (stockIn == null) {
                    newList.add(orderReturnApply);
                }
            });
            return getDataTable(newList);
        }
//        for (ShopOrderReturnApply apply : list){
//            LambdaQueryWrapper<ShopTakeDeliveryRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//            lambdaQueryWrapper.eq(ShopTakeDeliveryRecord::getOrderId,apply.getOrderId());
//            LisShopTakeDeliveryRecord shopTakeDeliveryRecord = iShopTakeDeliveryRecordService.getById()
//        }
        return getDataTable(list);
    }

    /**
     * 导出订单退货申请列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnApply:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopOrderReturnApply shopOrderReturnApply) {
//        LambdaQueryWrapper<ShopOrderReturnApply> lqw = new LambdaQueryWrapper<ShopOrderReturnApply>(shopOrderReturnApply);
        List<ShopOrderReturnApply> list = shopOrderRefundApplyService.getList(shopOrderReturnApply);
        ExcelUtil<ShopOrderReturnApply> util = new ExcelUtil<>(ShopOrderReturnApply.class);
        return util.exportExcel(list, "orderReturnApply" );
    }

    /**
     * 获取订单退货申请详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnApply:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(shopOrderRefundApplyService.getById(id));
    }

    /**
     * 新增订单退货申请
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnApply:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopOrderReturnApply shopOrderReturnApply) {
        return toAjax(shopOrderRefundApplyService.save(shopOrderReturnApply) ? 1 : 0);
    }

    /**
     * 修改订单退货申请
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnApply:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOrderReturnApply shopOrderReturnApply) {
        return toAjax(shopOrderRefundApplyService.updateById(shopOrderReturnApply) ? 1 : 0);
    }

    /**
     * 删除订单退货申请
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnApply:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(shopOrderRefundApplyService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }



    /**
     * 订单退货申请详细
     */
    @PreAuthorize("@ss.hasPermi('shop:orderReturnApply:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getOrderReturnApplyDetailsData(id);
        List<ShopPortionReturnProduct> shopPortionReturnProductList = shopPortionReturnProductService.getReturnGoodsList(shopOrderReturnApply.getId());
        shopOrderReturnApply.setShopPortionReturnProductList(shopPortionReturnProductList);
        return AjaxResult.success(shopOrderReturnApply);
    }

    /**
     * 订单退货申请详细
     */
    @GetMapping(value = "/detailsForStockIn/{id}" )
    public AjaxResult detailsForStockIn(@PathVariable("id" ) Long id) {
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getOrderReturnApplyDetailsData(id);
        if (shopOrderReturnApply.getIsReturnFreight() != null && shopOrderReturnApply.getIsReturnFreight().equals(1)) {
            shopOrderReturnApply.setReturnAmount(shopOrderReturnApply.getReturnAmount().add(shopOrderReturnApply.getFreight()));
        }

        List<ShopPortionReturnProduct> shopPortionReturnProductList = shopPortionReturnProductService.getReturnGoodsList(shopOrderReturnApply.getId());

        List<ErpStockOut> listOut = erpStockOutService.getListByDeliveryOutBillNumber(shopOrderReturnApply.getOrderSn(), ErpStockOutStatusEnum.COMPLETED.getCode());
        if (shopPortionReturnProductList !=null && !shopPortionReturnProductList.isEmpty()
                && listOut != null && !listOut.isEmpty()) {
            for (ShopPortionReturnProduct returnProduct : shopPortionReturnProductList) {
                returnProduct.setProductCount(0L);
            }
            List<StockOutDetailModel> listOutDetail ;
            ShopOrderItem orderItem ;
            for (ErpStockOut stockOut : listOut) {
                listOutDetail = erpStockOutDetailService.getStockOutDetailByStockOutId(stockOut.getId());
                for (StockOutDetailModel outDetail : listOutDetail) {
                    if (outDetail.getOutQty() == 0) {
                        continue;
                    }
                    outDetail.setSkuStockId(outDetail.getSkuStockId() == null ? 0L : outDetail.getSkuStockId());
                    for (ShopPortionReturnProduct returnProduct : shopPortionReturnProductList)  {
                        orderItem = shopOrderItemService.getById(returnProduct.getShopItemId());
                        orderItem.setProductSkuId(orderItem.getProductSkuId() == null ? 0L : orderItem.getProductSkuId());
                        if (outDetail.getProductId().compareTo(orderItem.getProductId()) == 0
                                && outDetail.getSkuStockId().compareTo(orderItem.getProductSkuId()) == 0) {
                            returnProduct.setProductCount(returnProduct.getProductCount() + outDetail.getOutQty());
                            break;
                        }
                    }
                }
            }
        }

        List<ShopPortionReturnProduct> listReturnProduct = new ArrayList<>();
        if (shopPortionReturnProductList!=null){
            for (ShopPortionReturnProduct returnProduct : shopPortionReturnProductList) {
                if (returnProduct.getProductCount() > 0) {
                    listReturnProduct.add(returnProduct);
                }
            }
        }

        shopOrderReturnApply.setShopPortionReturnProductList(listReturnProduct);
        return AjaxResult.success(shopOrderReturnApply);
    }

    @RequestMapping(value = "/update/status/{id}", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusModel statusParam) {
        /*List<ShopOrderDelivery> shopOrderDelivery = iShopOrderDeliveryService.getByRefunId(id);
        ShopOrderDelivery shopOrderDelivery1=shopOrderDelivery.get(0);
        ShopOrderReturnApply shopOrderReturnApply= iShopOrderReturnApplyService.getById(id);
        //发货单状态在发货中并且没有进行终止发货操作
        logger.info("--------------订单状态在发货中，但没有执行终止发货操作------------"+shopOrderDelivery1.getOperator());
        if (shopOrderReturnApply.getStatus().equals(RefundStatusEnum.REVIEW_PASS.getCode())
                && shopOrderDelivery1.getDeliveryStatus().equals(DeliveryEnums.SHIPPING.getCode())
                && StringUtils.isBlank(shopOrderDelivery1.getOperator())){

            return AjaxResult.error("订单状态在发货中，需要执行终止发货操作");
        }*/
        int count = shopOrderRefundApplyService.updateStatus(id, statusParam);
        if (count > 0) {
            return  toAjax(1);
        }
        return  toAjax(0);
    }

    @RequestMapping(value = "/orderRefund")
    @Transactional(rollbackFor=RuntimeException.class)
    public AjaxResult orderRefund(String id, String orderId, String isRefund, MultipartFile pictureFile, HttpServletRequest request) throws IOException {
        boolean isRefundShipping = isRefund.equals("1");
        ShopOrderReturnApply returnApply = shopOrderRefundApplyService.getById(id);
        if (returnApply != null) {
            if (StringUtils.isNotNull(pictureFile)) {
                String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFile).replace("//", "/");
                returnApply.setCertificate(picture);
                shopOrderRefundApplyService.updateById(returnApply);
            }
        }
        return refundHandler.handler(id, isRefundShipping, tokenService.getLoginUser(request));
    }

    @PostMapping(value = "/queryRefund")
    public AjaxResult queryRefund(String orderId, HttpServletRequest request) {
        return refundQueryHandler.handler(orderId,tokenService.getLoginUser(request));
    }

    @RequestMapping("/getLogisticsInfo")
    public AjaxResult getLogisticsInfo(String expressCompany, String expressNumber){
        List<KuaidiResponse> kuaidiResponseList = kuaidiHandler.getLogisticsInfo(expressCompany, expressNumber);
        return AjaxResult.success(kuaidiResponseList);
    }

    @PostMapping(value = "/saveOfflineSalesRefund")
    @Transactional(rollbackFor = RuntimeException.class)
    @DLock(key = "#orderId", use = CacheKeyConstant.OFFLINE_RETURN_APPLY)
    public AjaxResult saveOfflineSalesRefund(Long orderId) {
        shopOrderRefundApplyService.saveOfflineSalesRefund(orderId);
        return AjaxResult.success();
    }
}
