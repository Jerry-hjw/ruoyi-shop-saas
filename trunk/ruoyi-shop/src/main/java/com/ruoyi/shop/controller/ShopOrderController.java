package com.ruoyi.shop.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.erp.service.IErpCapitalDWService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.kuaidi100.model.KuaidiResponse;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.*;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.model.ex.ShopOrderExModel;
import com.ruoyi.shop.model.ex.ShopOrderProductExModel;
import com.ruoyi.shop.model.order.MemberOrderModel;
import com.ruoyi.shop.model.order.ShopOrderItemModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.SendEmailTools;
import com.ruoyi.shop.utils.DateUtil;
import com.ruoyi.shop.utils.DocUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 订单Controller
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/order")
public class ShopOrderController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final IShopOrderService iShopOrderService;
    private final IShopOrderItemService iShopOrderItemService;
    private final IShopExpressCompanyService iShopExpressCompanyService;
    private final IShopOrderDeliveryService iShopOrderDeliveryService;
    private final IShopOrderDeliveryItemService iShopOrderDeliveryItemService;
    private final KuaidiHandler kuaidiHandler;
    private final PayBackendHandler payBackendHandler;
    private final IShopMemberService iShopMemberService;
    private final QueryOrderHandle queryOrderHandle;
    private final ApplyToCustomsHandle applyToCustomsHandle;
    private final QueryCustomsHandle queryCustomsHandle;
    private final IShopDistributorService distributorService;
    private final CancelOrderHandler cancelOrderHandler;
    private final OrderHandler orderHandler;
    private final SendEmailTools sendEmailTools;
    private final SysPermissionService sysPermissionService;
    private final IErpCapitalDWService erpCapitalDWService;
    private final TokenService tokenService;

    /**
     * 查询订单列表
     */
    @PreAuthorize("@ss.hasPermi('shop:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrderModel shopOrder) {
        startPage();
        List<ShopOrderModel> list = this.iShopOrderService.getModelList(shopOrder);
        return getDataTable(list);
    }

    /**
     * 销售统计
     */
    @GetMapping("/query")
    public Map<String, Object> list(ShopOrderItemModel queryForm) {
        Map<String, Object> respMap = new HashMap<>();
        startPage();
        TableDataInfo table = getDataTable(iShopOrderItemService.findAll(queryForm));
        respMap.put("list", table.getRows());
        respMap.put("total", table.getTotal());

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Set<String> dateSet = new HashSet<>();
        for (Object model : table.getRows()){
            dateSet.add(sdf.format(((ShopOrderItemModel)model).getCreateTime()));
        }
        List<String> dateList = new ArrayList<>(dateSet);
        Collections.sort(dateList);
        respMap.put("dateList", dateList);

        //返回销售价以及数量数据

        List<Long> numList = new ArrayList<>();
        List<BigDecimal> priceList = new ArrayList<>();
        for (String date : dateList) {
            Long num = null;
            BigDecimal totalPrice = null;
            for (Object obj : table.getRows()) {
                ShopOrderItemModel model = (ShopOrderItemModel)obj;
                if (date.equals(sdf.format(model.getCreateTime()))) {
                    num = model.getProductQuantity();
                    totalPrice = model.getMemberPrice();
                }
                if (num == null) {
                    num = 0L;
                }
                if (totalPrice == null) {
                    totalPrice = BigDecimal.ZERO;
                }

            }
            numList.add(num);
            priceList.add(totalPrice);
            System.out.println("数量" + num + "价格" + totalPrice + "日期" + date);


        }
        respMap.put("numList", numList);

        System.out.println("numList" + numList);
        respMap.put("priceList", priceList);
        System.out.println("priceList" + priceList);
        return respMap;
    }

    /**
     * 导出订单列表
     */
    @GetMapping("/export")
    public AjaxResult export(ShopOrderModel shopOrder) {
        List<ShopOrderProductExModel> list = this.iShopOrderService.getShopOrderProductExModel(shopOrder);
        if (!sysPermissionService.checkPermi("sensitive:information")) {
        for (ShopOrderProductExModel shopOrderProductExModel : list) {
                shopOrderProductExModel.setMemberPhone("");
                shopOrderProductExModel.setReceiverPhone("");
                shopOrderProductExModel.setDistributorProfit(BigDecimal.ZERO);
                shopOrderProductExModel.setDistributorActualProfit(BigDecimal.ZERO);
            }
        }
        ExcelUtil<ShopOrderProductExModel> util = new ExcelUtil<>(ShopOrderProductExModel.class);
        return util.exportExcel(list, "products");
    }

    /**
     * 导出订单列表
     */
    @GetMapping("/exportByOrder")
    public AjaxResult exportByOrder(ShopOrderModel shopOrder) {
        List<ShopOrderExModel> list = this.iShopOrderService.getShopOrderExModel(shopOrder);
        if (!sysPermissionService.checkPermi("sensitive:information")) {
            for (ShopOrderExModel shopOrderExModel : list) {
                    shopOrderExModel.setMemberPhone("");
                    shopOrderExModel.setReceiverPhone("");
                    shopOrderExModel.setDistributorProfit(BigDecimal.ZERO);
                    shopOrderExModel.setDistributorActualProfit(BigDecimal.ZERO);
            }
        }
        ExcelUtil<ShopOrderExModel> util = new ExcelUtil<>(ShopOrderExModel.class);
        return util.exportExcel(list, "orders");
    }

    @PreAuthorize("@ss.hasPermi('shop:order:list')")
    @PostMapping("/getdDliverByOrderId")
    public AjaxResult getShipments(DeliveryInfoModel model,@RequestParam(value = "files",required = false) MultipartFile[] files ) {
        try {
            logger.info("expressCompanyModel:{}",model);
            if (StringUtils.isNotEmpty(model.getOrderId())) {
                JSONArray array;
                List<ShopOrderDeliveryInfoModel> modelList = JSONArray.parseArray(model.getExpressCompanyModel(), ShopOrderDeliveryInfoModel.class);
                if (modelList != null && modelList.size() > 0) {
                    for (ShopOrderDeliveryInfoModel shopOrderDeliveryInfoModel : modelList) {
                        logger.info("shopOrderDeliveryParam:{}", shopOrderDeliveryInfoModel.toString());
                        array = new JSONArray();
                        if (shopOrderDeliveryInfoModel.getPicNameList() != null && shopOrderDeliveryInfoModel.getPicNameList().size() > 0) {
                            if (files.length > 0) {
                                if (shopOrderDeliveryInfoModel.getPic().size() > 3)
                                    throw new RuntimeException("上传图片超过3张");
                                for (MultipartFile picture : files) {

                                    for (Object o : shopOrderDeliveryInfoModel.getPicNameList()) {
                                        if (o.equals(picture.getOriginalFilename())) {
                                            logger.info("picture:{}", picture);
                                            String pic = FileUploadUtils.upload(RuoYiConfig.getProfile(), picture).replace("//", "/");
                                            array.add(pic);
                                        }
                                    }
                                    shopOrderDeliveryInfoModel.setPic(array);
                                }
                            }
                        }
                    }
                }
                iShopOrderService.updateShopOrderDeliveryById(modelList, Long.valueOf(model.getOrderId()));
            }
            return AjaxResult.success();
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));

            return AjaxResult.error();
        }

    }

    /**
     * 国内仓发货管理查询
     */
    @PreAuthorize("@ss.hasPermi('shop:order:list')")
    @GetMapping("/deliverList")
    public TableDataInfo deliverList(WarehouseDeliveryReportModel warehouseDeliveryReportModel) {
        startPage();
        List<ShopOrderDeliveryModel> list = iShopOrderService.getOrderAndDelivery(warehouseDeliveryReportModel);
        return getDataTable(list);
    }

    /**
     * 物流公司查询
     */
    @PreAuthorize("@ss.hasPermi('shop:order:list')")
    @GetMapping("/getByCompanyId/{id}")
    public ShopExpressCompany getByCompanyId(@PathVariable Long id) {
        return iShopExpressCompanyService.getById(id);
    }


    @PreAuthorize("@ss.hasPermi('shop:order:list')")
    @RequestMapping(value = "/batchDelivery", method = RequestMethod.POST)
    public AjaxResult batchDelivery(@RequestParam(value = "receipts", required = false) MultipartFile receipts,
                                    String id, HttpServletRequest request, HttpServletResponse response) {
        if (receipts.isEmpty()) {
            return AjaxResult.error("请上传Execl文件");
        }

        //创建一个用来保存订单ID的集合

        try {
            //所更新的发货集合
            // 1.创建读取文件的流
            InputStream input = receipts.getInputStream();
            // 2.将input给一个excel对象
            Workbook excelObj = WorkbookFactory.create(input);
            // 3.根据excel对象，得到小页对象
            Sheet sheetAt = excelObj.getSheetAt(0);
            sheetAt.createRow(2);
            // 4.从小页对象中取到行对象的迭代器
            Iterator<Row> rows = sheetAt.rowIterator();
            int check = 0;
            //判断是否成功录入
            boolean flag = true;
            StringBuffer error = new StringBuffer();
            Date now = new Date();
            // 6.遍历行迭代器
            while (rows.hasNext()) {
                // 得到行对象
                Row row = rows.next();
                String order_no = getCellValue(row.getCell(0));
                String company_mark = getCellValue(row.getCell(7));
                String courier_number = getCellValue(row.getCell(8));
                check++;
                if (check < 3) {
                    continue;
                }
                String errorString;
                if (StringUtils.isNotEmpty(order_no)) {
                    List<ShopOrder> list = iShopOrderService.getObjByOrderId(order_no);
                    if (list.isEmpty()) {
                        flag = false;
                        errorString="未找到订单号为" + order_no + "的订单\n";
                        error.append(errorString);
                        continue;
                    }
                    //当订单不为空时，将订单加锁
//                    CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + orderForm.getId());
                    ShopOrder shopOrder = list.get(0);
                    //如果该订单不是待发货或者已发货则跳过
                    if (OrderStatusEnum.PAYMENTED.getCode().intValue() != shopOrder.getStatus() && OrderStatusEnum.SHIPPED.getCode().intValue() != shopOrder.getStatus()) {
                        continue;
                    }
//                    //获取对应运单号和快递公司代码
//                    List<DeliveryModel> deliveryModels = new ArrayList<DeliveryModel>();
                    String[] cou_no = courier_number.split(",");
                    String[] company_names = company_mark.split(",");
                    //如果运单号数量和快递编码数量不一致则返回
                    if (cou_no.length != company_names.length) {
                        flag = false;
                        errorString="订单号为" + order_no + "的订单快递公司名称数量与运单号数量不匹配\n";
                        error.append(errorString);
                        continue;
                    }
                    List<ExpressCompanyModel> expressCompanyModelList = new ArrayList<>();
                    for (int z = 0; z < company_names.length; z++) {
                        //判断快递公司代码是否正确
                        List<ShopExpressCompany> shopExpressCompanies = iShopExpressCompanyService.getByCompanyName(company_names[z]);
                        if (shopExpressCompanies.isEmpty()) {
                            flag = false;
                            errorString="订单号为" + order_no + "的订单快递公司名称不正确\n";
                            error.append(errorString);
                            continue;
                        }
                        if (!flag) {
                            continue;
                        }
                        ExpressCompanyModel expressCompanyModel = new ExpressCompanyModel();
                        expressCompanyModel.setId(shopExpressCompanies.get(0).getId());
                        expressCompanyModel.setDeliverySn(cou_no[z]);
                        expressCompanyModelList.add(expressCompanyModel);
                    }
                    //更改订单状态,并且更新对应的运单信息和时间
                    if (OrderStatusEnum.PAYMENTED.getCode().equals(shopOrder.getStatus())) {
                        shopOrder.setStatus(OrderStatusEnum.SHIPPED.getCode());
//                        orderDelivery.setWaybillNumber(JSONArray.toJSONString(deliveryModels
                        shopOrder.setModifyTime(now);
                        shopOrder.setDeliveryTime(now);
                    }

                    //当快递公司不为空的时候修改订单信息
                    if (!expressCompanyModelList.isEmpty()) {
                        String expressCompanyModelListJson = JSON.toJSONString(expressCompanyModelList);
                        shopOrder.setWaybillNumber(expressCompanyModelListJson);
                        //修改发货单状态,待发货 和 发货中 ，修改成已发货
                        List<ShopOrderDelivery> shopOrderDeliveries = iShopOrderDeliveryService.getByOrderId(shopOrder.getId());
                        if (shopOrderDeliveries.isEmpty()) {
                            errorString="订单号为" + order_no + "的发货单为空\n";
                            error.append(errorString);
                        }

                        List<ShopOrderDeliveryItemSendMailDomain> orderDeliveryItemList;
                        boolean isAllOut = true;//发货单中是否所有商口已出完仓
                        for (ShopOrderDelivery shopOrderDelivery : shopOrderDeliveries) {
                            orderDeliveryItemList = iShopOrderDeliveryItemService.getOrderItemByOrderId(shopOrderDelivery.getOrderId());
                            if (!CollectionUtils.isEmpty(orderDeliveryItemList)) {
                                for (ShopOrderDeliveryItemSendMailDomain item : orderDeliveryItemList) {
                                    if (item.getToOutQty() > 0) {
                                        isAllOut = false;
                                        break;
                                    }
                                }
                            }

                            if (isAllOut && shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.PAYMENTED.getCode())
                                    || shopOrderDelivery.getDeliveryStatus().equals(DeliveryEnums.SHIPPING.getCode())) {
                                shopOrderDelivery.setWaybillNumber(expressCompanyModelListJson);
                                shopOrderDelivery.setDeliveryStatus(DeliveryEnums.SHIPPED.getCode());
                                iShopOrderDeliveryService.updateById(shopOrderDelivery);
                            }
                        }
                        if (!isAllOut && OrderStatusEnum.PAYMENTED.getCode().equals(shopOrder.getStatus())) {
                            // 商品未全部出仓，暂时不更新到已发货状态
                            shopOrder.setStatus(OrderStatusEnum.PAYMENTED.getCode());
                            shopOrder.setModifyTime(now);
                            shopOrder.setDeliveryTime(null);
                        }
                        iShopOrderService.updateById(shopOrder);
                    }
                }
            }
            if (StringUtils.isNotBlank(error)) {
                return AjaxResult.error(String.valueOf(error));
            }
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        }
        return AjaxResult.success();
    }

    @GetMapping("/logisticsTracking/{id}")
    public AjaxResult logisticsTracking(@PathVariable("id") String id) {
        List<KuaidiResponse> kuaidiResponseList = kuaidiHandler.doPost(iShopOrderService.getById(id), "asc");
        return AjaxResult.success(kuaidiResponseList);
    }

    /**
     * 根据cellType得到cell的值
     *
     * @param cell
     * @return String
     */
    private String getCellValue(Cell cell) {
        String value = null;
        // 如果 cellType 为空就则这条数据可以是数字也可以是字符串
        if (cell != null) {
            cell.setCellType(CellType.STRING);
            value = cell.getStringCellValue();
        }
        return value;
    }

//    private List<WarehouseDeliveryExportModel> warehouseDeliveryExcel(List<?> list) {
//        List<WarehouseDeliveryExportModel> exportList = new ArrayList<>();
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        DecimalFormat format = new DecimalFormat("0.00");
//        if (list != null) {
//            for (Object o : list) {
//                ShopOrder of = (ShopOrder) o;
//                WarehouseDeliveryExportModel warehouseDeliveryExportModel = new WarehouseDeliveryExportModel();
//                warehouseDeliveryExportModel.setReceiverName(of.getReceiverName());
//                warehouseDeliveryExportModel.setCreateTime(of.getCreateTime());
//                warehouseDeliveryExportModel.setDeliveryCompany(of.getDeliveryCompany());
//                warehouseDeliveryExportModel.setDeliverySn(of.getDeliverySn());
//                warehouseDeliveryExportModel.setOrderSn(of.getOrderSn());
//                warehouseDeliveryExportModel.setReceiver(of.getReceiverProvince() + " " + of.getReceiverCity() + " " + of.getReceiverRegion() + " " + of.getReceiverDetailAddress());
//                warehouseDeliveryExportModel.setReceiverPhone(of.getReceiverPhone());
//                warehouseDeliveryExportModel.setPayAmount(String.valueOf(of.getPayAmount()));
//
////                if (of.getOrderForm().getEc() != null) {
////                    List<DeliveryModel> deliveryModelList = JSONObject.parseArray(of.getWaybillNumber(), DeliveryModel.class);
////                    StringBuilder company = new StringBuilder();
////                    StringBuilder ship = new StringBuilder();
////                    if(deliveryModelList != null && deliveryModelList.size() > 0) {
////                        for (DeliveryModel deliveryModel : deliveryModelList) {
////                            ExpressCompany expressCompany = this.expressCompanyService.getObjById(deliveryModel.getId());
////                            company.append(expressCompany.getCompany_name()).append(',');
////                            ship.append(deliveryModel.getShipCode()).append(',');
////                        }
////                        company.deleteCharAt(company.length() - 1);
////                        ship.deleteCharAt(ship.length() - 1);
////                    }
////                    if (StringUtils.isNotBlank(of.getWaybillNumber()) && of.getDeliveryStatus() != OrderDeliverStatusEnum.CANCEL.getCode()) {
////                        warehouseDeliveryExportModel.setExpressCompany(company.toString());
////                        warehouseDeliveryExportModel.setTrackingNumber(ship.toString());
////                    }
////                }
////                StringBuilder sb = new StringBuilder();
////                List<OrderDeliveryGoodsCart> orderDeliveryGoodsCartList = new ArrayList<OrderDeliveryGoodsCart>();
////                if (of.getOrderDeliveryGoodsCartList().size() > 0) {
////                    orderDeliveryGoodsCartList = of.getOrderDeliveryGoodsCartList();
////                }
////                for (OrderDeliveryGoodsCart orderDeliveryGoodsCart : orderDeliveryGoodsCartList) {
////                    sb.append(orderDeliveryGoodsCart.getGoodsCart().getGoodsWarehouse().getGoods().getGoods_name());
////                    sb.append(" ");
////                    sb.append(orderDeliveryGoodsCart.getGoodsCart().getSpec_info().replace(" ", ""));
////                    sb.append(" 数量：");
////                    sb.append(orderDeliveryGoodsCart.getCount());
////                    sb.append("\r\n");
////                }
////                warehouseDeliveryExportModel.setGood_content(sb.toString());
//                if (of.getPayAmount() != null) {
//                    warehouseDeliveryExportModel.setPayAmount(format.format(of.getPayAmount()));
//                }
////                if (of.getOrderForm().getOrder_status() == OrderStatusEnum.PAYMENTED.getCode()) {
////                    warehouseDeliveryExportModel.setOrder_status("待发货");
////                } else {
////                    warehouseDeliveryExportModel.setOrder_status(OrderStatusEnum.convert(of.getOrderForm().getOrder_status()).getName());
////                }
//                warehouseDeliveryExportModel.setStatus(OrderStatusEnum.convert(of.getStatus()).getName());
//                exportList.add(warehouseDeliveryExportModel);
//            }
//        }
//        return exportList;
//    }

//    //批量发货
//    batchDelivery

    @RequestMapping(value = "/update/delivery", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult delivery(@RequestBody List<ShopOrderDeliveryParam> deliveryParamList) {
        int count = iShopOrderService.delivery(deliveryParamList);
        if (count > 0) {
            return AjaxResult.success(count);
        }
        return AjaxResult.error();
    }

    @RequestMapping(value = "/update/close", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult close(@RequestParam("ids") List<Long> ids, @RequestParam String note) {
        int count = iShopOrderService.close(ids, note);
        if (count > 0) {
            return AjaxResult.success(count);
        }
        return AjaxResult.error();
    }

    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult delete(@RequestParam("ids") List<Long> ids) {
        int count = iShopOrderService.delete(ids);
        if (count > 0) {
            return AjaxResult.success(count);
        }
        return AjaxResult.error();
    }

    @RequestMapping(value = "/orderDetail/{id}", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult detail(@PathVariable Long id) {
        ShopOrderDetail orderDetailResult = iShopOrderService.detail(id);
        return AjaxResult.success(orderDetailResult);
    }

    @RequestMapping(value = "/orderDetail", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult detail(WarehouseDeliveryReportModel warehouseDeliveryReportModel) {

        ShopOrderDetail orderDetailResult = iShopOrderService.detailByIdAndWarehouseSubId(warehouseDeliveryReportModel.getOrderId(), warehouseDeliveryReportModel.getWarehouseSubId());
        return AjaxResult.success(orderDetailResult);
    }


    @RequestMapping(value = "/deliveryDetail/{id}", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult deliveryDetail(@PathVariable Long id) {
        ShopOrderDeliveryDetail orderDeliveryDetail = this.iShopOrderDeliveryService.detail(id);
        return AjaxResult.success(orderDeliveryDetail);
    }

    /**
     * 修改订单收货人信息
     */
    @PreAuthorize("@ss.hasPermi('shop:order:list')")
    @PostMapping("/updateReceiverInfo")
    public AjaxResult updateReceiverInfo(ShopOrder shopOrder) {
        ShopOrder shopOrder1 = iShopOrderService.getById(shopOrder.getId());
        BeanUtils.copyProperties(shopOrder, shopOrder1);
        iShopOrderService.updateById(shopOrder1);
        return AjaxResult.success();
    }

    /**
     * 导出分销商订单列表
     */
    @GetMapping("/distributor/export")
    public AjaxResult distributorExport(ShopOrder shopOrder) {
        List<ShopOrder> distributorOrderList = this.distributorService.getDistributorOrderList(shopOrder);
        return this.orderHandler.handleExportDistributorOrderExcel(distributorOrderList, "order");
    }

    /**
     * 更新订单备注
     */
    @PostMapping("/update/note")
    public AjaxResult updateOrderNote(ShopOrder shopOrder) {
        iShopOrderService.updateById(shopOrder);
        return AjaxResult.success();
    }

    /**
     * 上传收款凭证
     */
    @PostMapping("/upload/receiptVoucher")
    @Transactional(rollbackFor = RuntimeException.class)
    @DLock(key = "#shopOrder.orderSn", use = CacheKeyConstant.RECEIPT_VOUCHER)
    public AjaxResult updateOrderNote(HttpServletRequest request,ShopOrder shopOrder, MultipartFile pictureFiles) throws IOException {
        ShopOrder shopOrderOld = iShopOrderService.getById(shopOrder.getId());
        if (!Objects.equals(OrderStatusEnum.PENDING_PAYMENT.getCode(), shopOrderOld.getStatus())) {
            return AjaxResult.error("订单不是待付款状态，请刷新页面");
        }
        if (shopOrder.getActualReceivedAmount().compareTo(shopOrderOld.getPayAmount())<0){
            return AjaxResult.error("收款金额不能小于应付金额");
        }
        shopOrderOld.setActualReceivedAmount(shopOrder.getActualReceivedAmount());
        if (StringUtils.isNotNull(pictureFiles)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFiles).replace("//", "/");
            shopOrderOld.setReceiptVoucher(picture);
        }
        LoginUser loginUser = tokenService.getLoginUser(request);

        shopOrderOld.setAccountId(shopOrder.getAccountId());
        payBackendHandler.handle(shopOrderOld);
        erpCapitalDWService.autoDeposit(shopOrderOld.getOrderSn(),loginUser.getUser().getId(),shopOrder.getAccountId(),
                shopOrder.getActualReceivedAmount(),shopOrderOld.getReceiptVoucher());
        return AjaxResult.success();
    }

    /**
     * 联动支付查询支付中的订单状态
     */
    @GetMapping("/queryOrder/{id}")
    public AjaxResult queryOrder(@PathVariable("id") Long id) {
        ShopOrder shopOrder = iShopOrderService.getById(id);
        if (!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())) {
            return AjaxResult.success();
        }
        return queryOrderHandle.handle(shopOrder);
    }

    /**
     * 联动支付查询支付中的订单状态
     */
    @GetMapping("/orderApplyToCustoms/{id}")
    public AjaxResult orderApplyToCustoms(@PathVariable("id") Long id) {
        ShopOrder shopOrder = iShopOrderService.getById(id);
        return applyToCustomsHandle.handle(shopOrder);
    }

    /**
     * 联动支付查询支付中的订单状态
     */
    @GetMapping("/queryCustoms/{id}")
    public AjaxResult queryCustoms(@PathVariable("id") Long id) {
        ShopOrder shopOrder = iShopOrderService.getById(id);
        AjaxResult ajaxResult;
        if (PayTypeEnum.UMF_DOMESTIC_WX_PUBLIC.getCode().equals(shopOrder.getPayType())) {
            ajaxResult = queryCustomsHandle.handleUmfDomestic(shopOrder);
        } else {
            ajaxResult = queryCustomsHandle.handle(shopOrder);
        }

        return ajaxResult;
    }

    /**
     * 查询订单列表
     */
    @PreAuthorize("@ss.hasPermi('shop:order:list')")
    @GetMapping("/listDistributor")
    public TableDataInfo listDistributor(ShopOrder shopOrder) {
        startPage();
        List<ShopOrder> list = this.distributorService.getDistributorOrderList(shopOrder);
        return getDataTable(list);
    }

    /**
     * 查询二级分销售
     */
    @GetMapping("/getSecDistributorList")
    public AjaxResult listDistributor() {
        List<ShopDistributor> list = distributorService.getSecDistributorList();
        return AjaxResult.success(list);
    }


    /**
     * 取消订单
     */
    @PreAuthorize("@ss.hasPermi('shop:order:cancelOrder')")
    @GetMapping("/cancelOrder/{id}")
    @Log(title = "取消订单", businessType = BusinessType.OTHER)
    public synchronized AjaxResult cancelOrder(@PathVariable("id") Long id) {
        ShopOrder shopOrder = iShopOrderService.getById(id);
        if (!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())) {
            return AjaxResult.error("该订单不是待付款，无法取消");
        }
        cancelOrderHandler.handle(shopOrder);
        shopOrder.setStatus(OrderStatusEnum.CANCEL.getCode());
        iShopOrderService.updateById(shopOrder);
        return AjaxResult.success();
    }

    /**
     * 导出会员订单列表
     */
    @GetMapping("/member/export")
    public AjaxResult memberOrderExport(ShopOrder shopOrder) {
        List<ShopOrder> memberOrderList = this.distributorService.getMemberOrderList(shopOrder);
        List<MemberOrderModel> excelList = new ArrayList<>();
        for (ShopOrder order : memberOrderList) {
            MemberOrderModel memberOrderModel = new MemberOrderModel();
            memberOrderModel.setCreateTime(order.getCreateTime());
            memberOrderModel.setMemberUsername(order.getMemberUsername());
            memberOrderModel.setOrderSn(order.getOrderSn());
            memberOrderModel.setSettlementStatus(order.getSettlementStatus());
            memberOrderModel.setCurrency(platformCurrency);
            memberOrderModel.setTotalAmount(order.getTotalAmount().toString());
            memberOrderModel.setStatus(order.getStatus());
            excelList.add(memberOrderModel);
        }
        ExcelUtil<MemberOrderModel> util = new ExcelUtil<>(MemberOrderModel.class);
        return util.exportExcel(excelList, "order");
    }

    @RequestMapping(value = "/exportPdf/{id}", method = RequestMethod.GET)
    public AjaxResult exportPdf(@PathVariable("id") Long id) {
        try {
            //数据
            ShopOrder shopOrder = iShopOrderService.getById(id);
            List<ShopOrderItem> shopOrderItemList = iShopOrderItemService.getOrderItemListByOrderId(id);
            Map<String, Object> data = new HashMap<>();
            OfflineSalesModel record = new OfflineSalesModel();
            record.setOrderSn(shopOrder.getOrderSn());
            if (shopOrder.getMemberId() != null) {
                ShopMember shopMember = iShopMemberService.getById(shopOrder.getMemberId());
                record.setMemberName(StringUtils.isNotEmpty(shopMember.getRealName()) ? shopMember.getRealName() : shopOrder.getMemberUsername());
                record.setMemberPhone(shopMember.getAreaCode() + shopMember.getPhone());
            } else {
                record.setMemberName(shopOrder.getMemberUsername());
            }
            record.setCreateTime(DateUtil.formatDate(shopOrder.getCreateTime()));

            String payType = "";
            if (shopOrder.getPayType() != null) {
                payType = Objects.requireNonNull(PayTypeEnum.convert(shopOrder.getPayType())).getName();
                if (IsPayAtTheStoreEnum.Y.getCode().equals(shopOrder.getIsPayAtTheStore())) {
                    payType += "(到店)";
                }
            }
            record.setPayType(payType);

            BigDecimal total = new BigDecimal("0");
            Integer i = 1;
            List<OfflineSalesProductModel> products = new ArrayList<>();
            for (ShopOrderItem item : shopOrderItemList) {
                OfflineSalesProductModel product = new OfflineSalesProductModel();
                product.setProductName(item.getProductName());
                product.setProductAmount(item.getProductPrice());
                product.setTotalAmount(item.getRealAmount());
                BigDecimal couponAmount = item.getCouponAmount() == null ? BigDecimal.ZERO : item.getCouponAmount();
                BigDecimal integrationAmount = item.getIntegrationAmount() == null ? BigDecimal.ZERO : item.getIntegrationAmount();
                BigDecimal promotionAmount = item.getPromotionAmount() == null ? BigDecimal.ZERO : item.getPromotionAmount();
                product.setDiscountAmount(couponAmount.add(integrationAmount).add(promotionAmount));
                product.setTotalAmount(item.getRealAmount());
                product.setProductSn(item.getProductSn());
                product.setProductQuantity(item.getProductQuantity());
                product.setSerialNumber(i);
                i++;
                products.add(product);
                total = total.add(product.getTotalAmount());
            }
            record.setProducts(products);
            record.setTotalAmountForHkd(total);
            record.setTotalAmountForMop(total.multiply(new BigDecimal("1.0315")).setScale(2, RoundingMode.HALF_UP));

            record.setAmountCurrency("金额("+super.platformCurrency+")");
            if (shopOrder.getSourceType() == SourceTypeEnum.OFFLINE.getCode().intValue()) {
                record.setShippingWay("线下销售");
                record.setReceiveAddress("");
                record.setReceiverName("");
                record.setReceiverPhone("");
            } else {
                record.setShippingWay("寄送");
                record.setReceiveAddress(shopOrder.getReceiverProvince() + " " + shopOrder.getReceiverCity() + " " + shopOrder.getReceiverRegion() + " " + shopOrder.getReceiverDetailAddress());
                record.setReceiverName(shopOrder.getReceiverName());
                record.setReceiverPhone(shopOrder.getReceiverPhone());
            }
            record.setRemark(shopOrder.getNote());
            data.put("order", record);
            data.put("products", products);

            //生成word文档
            String docx;
            if(Objects.equals(super.platformType, "SG")){
                docx = "classpath:templates/新加坡销售单.docx";
            }else if(Objects.equals(super.platformType, "PNH")){
                docx = "classpath:templates/金边销售单.docx";
            }  else {
                if (super.shopType.equals(Constants.SHOP_TYPE_DOMESTIC)) {
                    docx = "classpath:templates/国内销售单.docx";
                } else {
                    docx = "classpath:templates/线下销售单.docx";
                }
            }
            File file = ResourceUtils.getFile(docx);
            LoopRowTableRenderPolicy policy = new LoopRowTableRenderPolicy();
            Configure config = Configure.builder().bind("products", policy).build();
            XWPFTemplate template = XWPFTemplate.compile(file, config);
            template.render(data);
            FileOutputStream out;
            String filename = DocUtil.encodingFilename("order");
            out = new FileOutputStream(DocUtil.getAbsoluteFile(filename));
            template.write(out);

            //word文档转Pdf
            String filenamePath = DocUtil.getAbsoluteFile(filename);
            String filenamePdf = DocUtil.encodingFilenamePdf("order");
            String filenamePdfPath = DocUtil.getAbsoluteFile(filenamePdf);
            DocUtil.doc2pdf(filenamePath, filenamePdfPath);

            return AjaxResult.success(filenamePdf);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            return AjaxResult.error("导出失败");
        }
    }

    @Log(title = "导出送货单", businessType = BusinessType.EXPORT)
    @GetMapping("/exportShippingForm/{id}")
    public void exportShippingForm(@PathVariable("id") Long id, HttpServletRequest request, HttpServletResponse response) throws Exception {

        ShopOrderDelivery orderDelivery = this.iShopOrderDeliveryService.getById(id);
        if (orderDelivery == null) {
            throw new RuntimeException("找不到发货单");
        }
        ShopOrder order = this.iShopOrderService.getById(orderDelivery.getOrderId());
        if (order == null) {
            throw new RuntimeException("找不到订单");
        }
        Map<String, Object> formDataMap = this.sendEmailTools.getFormData(order, id);

        String shippingFormFilePath = Objects.requireNonNull(SendEmailTools.class.getResource("/")).getPath() + "templates/shipping_form.docx";
        File shippingFormFile = ResourceUtils.getFile(shippingFormFilePath);
        Configure config = Configure.builder().bind("products", new LoopRowTableRenderPolicy()).build();
        XWPFTemplate template = XWPFTemplate.compile(shippingFormFile, config);
        template.render(formDataMap);

        String renderedDocFilePath = DocUtil.getAbsoluteFile(DocUtil.encodingFilename("shippingForm"));
        String renderedPdfFilePath = DocUtil.getAbsoluteFile(DocUtil.encodingFilenamePdf("shippingForm"));
        template.write(Files.newOutputStream(Paths.get(renderedDocFilePath)));
        DocUtil.doc2pdf(renderedDocFilePath, renderedPdfFilePath);

        String showFileName = "送货单【" + id + "】.pdf";

        response.setCharacterEncoding("utf-8");
        response.setContentType("multipart/form-data");
        response.setHeader("Content-Disposition", "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, showFileName));
        FileUtils.writeBytes(renderedPdfFilePath, response.getOutputStream());
    }

    /**
     * 检查是否有敏感信息查看权限
     */
    @GetMapping(value = "/checkSensitiveInformation")
    public AjaxResult checkSensitiveInformation() {
        int isSensitiveInformation = sysPermissionService.checkPermi("sensitive:information") ? 1 : 0;

        return AjaxResult.success(isSensitiveInformation);
    }

}
