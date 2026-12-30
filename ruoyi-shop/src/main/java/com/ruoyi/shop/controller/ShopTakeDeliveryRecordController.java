package com.ruoyi.shop.controller;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpTakeDeliveryItem;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.model.ErpTakeDeliveryRecordModel;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.shop.common.enums.CertificateTypeEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.TakeTypeEnum;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.TakeDeliveryProductModel;
import com.ruoyi.shop.model.TakeDeliveryRecordModel;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.utils.DateUtil;
import com.ruoyi.shop.utils.DocUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 【提货记录】Controller
 *
 * @author ruoyi
 * @date 2021-05-29
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pickUp/record" )
public class ShopTakeDeliveryRecordController extends BaseController {

    private final IShopTakeDeliveryRecordService iShopTakeDeliveryRecordService;

    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;

    private final IShopMemberService shopMemberService;


    /**
     * 查询【提货记录】列表
     */
    @PreAuthorize("@ss.hasPermi('pickUp:record:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpTakeDeliveryRecordModel shopTakeDeliveryRecord)
    {
        startPage();
        List<ErpTakeDeliveryRecord> list;
        if (shopTakeDeliveryRecord.getQueryType() != null) { //筛选进仓/出仓已审核的提货单

            list = iShopTakeDeliveryRecordService.getNewTakeDeliveryList(iShopTakeDeliveryRecordService.getRecordList(shopTakeDeliveryRecord), shopTakeDeliveryRecord.getQueryType());
        } else {
            list = iShopTakeDeliveryRecordService.getRecordList(shopTakeDeliveryRecord);
        }
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('pickUp:record:export')" )
    @RequestMapping(value = "/export" ,method = RequestMethod.GET)
    public AjaxResult export(ErpTakeDeliveryRecordModel shopTakeDeliveryRecord) {
//        LambdaQueryWrapper<ShopTakeDeliveryRecord> lqw = new LambdaQueryWrapper<ShopTakeDeliveryRecord>(shopTakeDeliveryRecord);
//        lqw.orderByDesc(ShopTakeDeliveryRecord::getCreateTime);
        List<ErpTakeDeliveryRecord> list = iShopTakeDeliveryRecordService.getRecordList(shopTakeDeliveryRecord);
        ExcelUtil<ErpTakeDeliveryRecord> util = new ExcelUtil<>(ErpTakeDeliveryRecord.class);
        return util.exportExcel(list, "record" );
    }

    /**
     * 获取【提货单】详细信息
     */
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        ErpTakeDeliveryRecord shopTakeDeliveryRecord = iShopTakeDeliveryRecordService.getBean(id);
        shopTakeDeliveryRecord.setIdTypeName(CertificateTypeEnum.convert(shopTakeDeliveryRecord.getIdType()).getName());
        List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getRecordItemList(shopTakeDeliveryRecord.getId());
        shopTakeDeliveryRecord.setErpTakeDeliveryItems(deliveryItemList);
        return AjaxResult.success(shopTakeDeliveryRecord);
    }

    /**
     * 新增提货单
     */
    @PreAuthorize("@ss.hasPermi('pickUp:record:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ErpTakeDeliveryRecord shopTakeDeliveryRecord) {
        return toAjax(iShopTakeDeliveryRecordService.save(shopTakeDeliveryRecord) ? 1 : 0);
    }

    /**
     * 修改提货单
     */
    @PreAuthorize("@ss.hasPermi('pickUp:record:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ErpTakeDeliveryRecord shopTakeDeliveryRecord) {
        return toAjax(iShopTakeDeliveryRecordService.updateById(shopTakeDeliveryRecord) ? 1 : 0);
    }

    /**
     * 删除提货单
     */
    @PreAuthorize("@ss.hasPermi('pickUp:record:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopTakeDeliveryRecordService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 获取提货单详细
     */
    @PreAuthorize("@ss.hasPermi('pickUp:record:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopTakeDeliveryRecordService.getById(id));
    }

    @RequestMapping(value = "/exportDoc",method = RequestMethod.GET)
    public AjaxResult exportDoc(ErpTakeDeliveryRecord deliveryRecord){
        try{
            ErpTakeDeliveryRecord shopTakeDeliveryRecord = iShopTakeDeliveryRecordService.getBean(deliveryRecord.getId());
            shopTakeDeliveryRecord.setIdTypeName(CertificateTypeEnum.convert(shopTakeDeliveryRecord.getIdType()).getName());
            List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getRecordItemList(shopTakeDeliveryRecord.getId());
            Map<String, Object> data = new HashMap<>();
            TakeDeliveryRecordModel record = new TakeDeliveryRecordModel();
            record.setOrderSn(shopTakeDeliveryRecord.getOrderSn());
            record.setIdName(shopTakeDeliveryRecord.getIdName());
            record.setPickUpSn(shopTakeDeliveryRecord.getPickUpSn());
            record.setId(shopTakeDeliveryRecord.getId());
            if (shopTakeDeliveryRecord.getExpectDeliveryTime() != null){
                record.setExpectDeliveryTime(DateUtil.formatDate(shopTakeDeliveryRecord.getExpectDeliveryTime()));
            }else {
                record.setExpectDeliveryTime("");
            }

            String payType = "";
            if (shopTakeDeliveryRecord.getPayType() != null){
                payType = PayTypeEnum.convert(shopTakeDeliveryRecord.getPayType()).getName();
            }
            record.setPayType(payType);

            String areaCode = shopTakeDeliveryRecord.getPickUpAreaCode() == null ? "" : shopTakeDeliveryRecord.getPickUpAreaCode();
            record.setPickUpPhone(areaCode + shopTakeDeliveryRecord.getPickUpPhone());

            record.setPickUpPoint(shopTakeDeliveryRecord.getPickUpPoint());
            BigDecimal total = new BigDecimal("0");

            List<TakeDeliveryProductModel> products = new ArrayList<>();
            Integer i = 1;
            for (ErpTakeDeliveryItem item : deliveryItemList) {
                TakeDeliveryProductModel product = new TakeDeliveryProductModel();
                product.setSerialNumber(i);
                product.setProductName(item.getProductName());
                product.setProductAmount(item.getProductAmount());
                BigDecimal totalAmount = item.getProductAmount().multiply(new BigDecimal(item.getTakeCount().toString()));
                product.setTotalAmount(totalAmount);
                product.setProductSn(item.getProductSn());
                product.setTakeCount(item.getTakeCount());
                products.add(product);
                i++;
                total = total.add(totalAmount);
            }
            record.setProducts(products);
            record.setTotal(total);
            record.setTotalForMop(total.multiply(new BigDecimal("1.0315")).setScale(2, RoundingMode.HALF_UP));
            data.put("record",record);
            data.put("products",products);
            File file = ResourceUtils.getFile("classpath:templates/销售提货单.docx");
            LoopRowTableRenderPolicy policy = new LoopRowTableRenderPolicy();
            Configure config = Configure.builder().bind("products", policy).build();
            XWPFTemplate template = XWPFTemplate.compile(file,config);
            template.render(data);
            FileOutputStream out;
            String filename = DocUtil.encodingFilename("record");
            out = new FileOutputStream(DocUtil.getAbsoluteFile(filename));
            template.write(out);
            return AjaxResult.success(filename);
        }catch (Exception e){
//            System.err.println(e);
            return AjaxResult.error("导出失败");
        }
    }

    @RequestMapping(value = "/exportPdf",method = RequestMethod.GET)
    public AjaxResult exportPdf(ErpTakeDeliveryRecord deliveryRecord){
        try{
            //数据
            ErpTakeDeliveryRecord shopTakeDeliveryRecord = iShopTakeDeliveryRecordService.getBean(deliveryRecord.getId());
            shopTakeDeliveryRecord.setIdTypeName(CertificateTypeEnum.convert(shopTakeDeliveryRecord.getIdType()).getName());
            List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getRecordItemList(shopTakeDeliveryRecord.getId());
            Map<String, Object> data = new HashMap<>();
            TakeDeliveryRecordModel record = new TakeDeliveryRecordModel();
            record.setOrderSn(shopTakeDeliveryRecord.getOrderSn());
            ShopMember shopMember = shopMemberService.getById(shopTakeDeliveryRecord.getMemberId());
            record.setMemberName(shopMember.getRealName());
            record.setMemberPhone(shopMember.getAreaCode() + shopMember.getPhone());
            record.setIdName(shopTakeDeliveryRecord.getIdName());
            record.setPickUpSn(shopTakeDeliveryRecord.getPickUpSn());
            record.setId(shopTakeDeliveryRecord.getId());
            if (shopTakeDeliveryRecord.getTakeType() != null) {
                record.setTakeTypeName(TakeTypeEnum.convert(shopTakeDeliveryRecord.getTakeType()).getName());
            }
            if (shopTakeDeliveryRecord.getExpectDeliveryTime() != null){
                record.setExpectDeliveryTime(DateUtil.formatDate(shopTakeDeliveryRecord.getExpectDeliveryTime()));
            }else {
                record.setExpectDeliveryTime("");
            }

            String payType = "";
            if (shopTakeDeliveryRecord.getPayType() != null){
                payType = PayTypeEnum.convert(shopTakeDeliveryRecord.getPayType()).getName();
            }
            record.setPayType(payType);

            String areaCode = shopTakeDeliveryRecord.getPickUpAreaCode() == null ? "" : shopTakeDeliveryRecord.getPickUpAreaCode();
            record.setPickUpPhone(areaCode + shopTakeDeliveryRecord.getPickUpPhone());

            record.setPickUpPoint(shopTakeDeliveryRecord.getPickUpPoint());
            BigDecimal total = new BigDecimal("0");
            int i = 1;
            int totalCount = 0;
            List<TakeDeliveryProductModel> products = new ArrayList<>();
            for (ErpTakeDeliveryItem item : deliveryItemList) {
                TakeDeliveryProductModel product = new TakeDeliveryProductModel();
                product.setProductName(item.getProductName());
                product.setProductAmount(item.getProductAmount());
                BigDecimal totalAmount = item.getProductAmount().multiply(new BigDecimal(item.getTakeCount().toString()));
                product.setTotalAmount(totalAmount);
                product.setProductSn(item.getProductSn());
                product.setTakeCount(item.getTakeCount());
                product.setSerialNumber(i);
                i++;
                products.add(product);
                total = total.add(totalAmount);
                totalCount = totalCount + item.getTakeCount();
            }
            record.setProducts(products);
            record.setTotal(total);
            record.setTotalCount(totalCount);
            record.setTotalForMop(total.multiply(new BigDecimal("1.0315")).setScale(2, RoundingMode.HALF_UP));
            data.put("record",record);
            data.put("products",products);

            //生成word文档
            String docx = "classpath:templates/销售提货单2.docx";
            if(TakeTypeEnum.DETTI.getCode().equals(shopTakeDeliveryRecord.getTakeType())){
                docx = "classpath:templates/销售提货单.docx";
            }
            File file = ResourceUtils.getFile(docx);
            LoopRowTableRenderPolicy policy = new LoopRowTableRenderPolicy();
            Configure config = Configure.builder().bind("products", policy).build();
            XWPFTemplate template = XWPFTemplate.compile(file,config);
            template.render(data);
            FileOutputStream out;
            String filename = DocUtil.encodingFilename("record");
            out = new FileOutputStream(DocUtil.getAbsoluteFile(filename));
            template.write(out);

            //word文档转Pdf
            String filenamePath = DocUtil.getAbsoluteFile(filename);
            String filenamePdf = DocUtil.encodingFilenamePdf("record");
            String filenamePdfPath = DocUtil.getAbsoluteFile(filenamePdf);
            DocUtil.doc2pdf(filenamePath,filenamePdfPath);

            return AjaxResult.success(filenamePdf);
        }catch (Exception e){
//            System.err.println(e);
            return AjaxResult.error("导出失败");
        }
    }

    /**
     * 获取【提货单】详细信息
     */
    @GetMapping(value = "/getDetail/{id}" )
    public AjaxResult getDetail(@PathVariable("id" ) Long id) {
        ErpTakeDeliveryRecord shopTakeDeliveryRecord = iShopTakeDeliveryRecordService.getBean(id);
        shopTakeDeliveryRecord.setIdTypeName(CertificateTypeEnum.convert(shopTakeDeliveryRecord.getIdType()).getName());
        List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getRecordItemList(shopTakeDeliveryRecord.getId());
        List<ErpTakeDeliveryItem> newDeliveryItemList = shopTakeDeliveryItemService.getNewRecordItemList(deliveryItemList);
        if (newDeliveryItemList.isEmpty()){
            return AjaxResult.error("本提货单没有适合本仓库出仓的商品！");
        }
        shopTakeDeliveryRecord.setErpTakeDeliveryItems(newDeliveryItemList);
        return AjaxResult.success(shopTakeDeliveryRecord);
    }

    /**
     * 获取【提货单】详细信息
     */
    @GetMapping(value = "/getDetail" )
    public AjaxResult getDetail(ErpTakeDeliveryRecord deliveryRecord) {
        ErpTakeDeliveryRecord shopTakeDeliveryRecord = iShopTakeDeliveryRecordService.getBean(deliveryRecord.getId());
        shopTakeDeliveryRecord.setIdTypeName(CertificateTypeEnum.convert(shopTakeDeliveryRecord.getIdType()).getName());
        List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getRecordItemListSub(shopTakeDeliveryRecord.getId(),deliveryRecord.getWarehouseId().intValue(),deliveryRecord.getWarehouseSubId());
        //处理商品相同合并
        Map<String, List<ErpTakeDeliveryItem>> groupMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(deliveryItemList)){
            for (ErpTakeDeliveryItem item : deliveryItemList){
                String key = ""+item.getProductId()+item.getProductSkuId();
                List<ErpTakeDeliveryItem> value = groupMap.get(key);
                if(value == null){
                    List<ErpTakeDeliveryItem> list = new ArrayList<>();
                    list.add(item);
                    groupMap.put(key, list);
                }else {
                    value.add(item);
                }
            }
            List<ErpTakeDeliveryItem> groupList = new ArrayList<>();
            for (Map.Entry<String, List<ErpTakeDeliveryItem>> obj : groupMap.entrySet()){
                List<ErpTakeDeliveryItem> value = obj.getValue();
                ErpTakeDeliveryItem model = value.get(0);
                for(int i=1; i<value.size(); i++){
                    model.setTakeCount(model.getTakeCount() + value.get(i).getTakeCount());
                    model.setOutQty(model.getOutQty() + value.get(i).getOutQty());
                }
                groupList.add(model);
            }
            deliveryItemList = groupList;
        }
        List<ErpTakeDeliveryItem> newDeliveryItemList = shopTakeDeliveryItemService.getNewRecordItemList(deliveryItemList);
        if (newDeliveryItemList.isEmpty()){
            return AjaxResult.error("本提货单没有适合本仓库出仓的商品！");
        }
        shopTakeDeliveryRecord.setErpTakeDeliveryItems(newDeliveryItemList);
        return AjaxResult.success(shopTakeDeliveryRecord);
    }

    /**
     * 获取【提货单】详细信息
     */
    @GetMapping(value = "/getDetailForStockIn" )
    public AjaxResult getDetailForStockIn(ErpTakeDeliveryRecord deliveryRecord) {
        ErpTakeDeliveryRecord shopTakeDeliveryRecord = iShopTakeDeliveryRecordService.getBean(deliveryRecord.getId());
        shopTakeDeliveryRecord.setIdTypeName(CertificateTypeEnum.convert(shopTakeDeliveryRecord.getIdType()).getName());
        List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getRecordItemList(deliveryRecord.getId());
        //处理商品相同合并
        Map<String, List<ErpTakeDeliveryItem>> groupMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(deliveryItemList)){
            for (ErpTakeDeliveryItem item : deliveryItemList){
                String key = ""+item.getProductId()+item.getProductSkuId();
                List<ErpTakeDeliveryItem> value = groupMap.get(key);
                if(value == null){
                    List<ErpTakeDeliveryItem> list = new ArrayList<>();
                    list.add(item);
                    groupMap.put(key, list);
                }else {
                    value.add(item);
                }
            }
            List<ErpTakeDeliveryItem> groupList = new ArrayList<>();
            for (Map.Entry<String, List<ErpTakeDeliveryItem>> obj : groupMap.entrySet()){
                List<ErpTakeDeliveryItem> value = obj.getValue();
                ErpTakeDeliveryItem model = value.get(0);
                for(int i=1; i<value.size(); i++){
                    model.setTakeCount(model.getTakeCount() + value.get(i).getTakeCount());
                    model.setOutQty(model.getOutQty() + value.get(i).getOutQty());
                }
                groupList.add(model);
            }
            deliveryItemList = groupList;
        }

        List<ErpTakeDeliveryItem> newDeliveryItemList =new ArrayList<>();
        for (ErpTakeDeliveryItem erpTakeDeliveryItem : deliveryItemList) {
            if (erpTakeDeliveryItem.getOutQty()>0){
                newDeliveryItemList.add(erpTakeDeliveryItem);
            }
        }
        if (newDeliveryItemList.isEmpty()){
            return AjaxResult.error("本提货单没有需要进仓的商品！");
        }
        shopTakeDeliveryRecord.setErpTakeDeliveryItems(newDeliveryItemList);
        return AjaxResult.success(shopTakeDeliveryRecord);
    }

}
