package com.ruoyi.pos.tools;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockInForm;
import com.ruoyi.model.ShopOrderWarehouseProductsModel;
import com.ruoyi.model.StockInDetailModel;
import com.ruoyi.model.StockInModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.InvalidRfidModel;
import com.ruoyi.pos.model.PosCombinRfidModel;
import com.ruoyi.pos.model.PosRfidModel;
import com.ruoyi.pos.model.PosStockInDetailModel;
import com.ruoyi.pos.model.request.StockInDoStockInRequestBody;
import com.ruoyi.pos.model.request.StockInGetListRequestBody;
import com.ruoyi.pos.model.response.StockInDoStockInResponseBody;
import com.ruoyi.pos.model.response.StockInGetDetailResponseBody;
import com.ruoyi.pos.utils.PosCommonUtil;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopTakeDeliverySalespoint;
import com.ruoyi.shop.handler.StockInHandler;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.shop.service.IShopSkuStockService;
import com.ruoyi.shop.service.IShopTakeDeliveryOperatorService;
import com.ruoyi.shop.service.IShopTakeDeliverySalespointService;
import com.ruoyi.shop.tools.ErpStockInApiTools;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author zhengyu
 */
@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PosStockInTools extends PosBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${common.platformType:HK}")
	private String platformType;

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private final IErpStockInService erpStockInService;
    private final IErpStockInDetailService erpStockInDetailService;
    private final IShopProductService shopProductService;
    private final IShopSkuStockService shopSkuStockService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IShopTakeDeliveryOperatorService takeDeliveryOperatorService;
    private final PosSalesTools posSalesTools;
	private final IShopTakeDeliveryRecordService takeDeliveryRecordService;
	private final StockInHandler stockInHandler;
	private final IErpWarehouseSubService erpWarehouseSubService;
	private final IShopTakeDeliverySalespointService salespointService;
	private final IErpPlatformService erpPlatformService;
	private final ForeignPostTools foreignPostTools;
	private final ErpStockInApiTools erpStockInApiTools;
	private final IErpB2bPurchaseOrderService erpB2bPurchaseOrderService;

    public TableDataInfo query(StockInGetListRequestBody requestBody) throws ApiException {
		//检查登录信息
		HttpServletRequest request = ServletUtils.getRequest();
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);

        ErpStockInForm queryForm = new ErpStockInForm();
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        queryForm.setStatus(requestBody.getStatus());

        queryForm.setWarehouseId(operatorModel.getWarehouseId());

		if (operatorModel.getPosType().equals(ShopTakeDeliveryPosTypeEnum.SALES_POINT.getCode())){
			ShopTakeDeliverySalespoint salesPoint = salespointService.getById(operatorModel.getSalespointId());
			if (salesPoint != null) {
				queryForm.setWarehouseSubId(salesPoint.getSubWarehouseId());
			}

		}

        if (StringUtils.isNotBlank(requestBody.getType())) {
        	String[] typeArr = requestBody.getType().split(",");
        	List<Integer> typeList = new ArrayList<>();
        	for (String type : typeArr) {
        		typeList.add(Integer.valueOf(type));
        	}
        	queryForm.setInTypeList(typeList);
        }

        queryForm.setStockInId(requestBody.getStockInId());
        if (StringUtils.isNotBlank(requestBody.getStockInDay())) {
        	queryForm.setStockInDateBegin(requestBody.getStockInDay() + " 00:00:00");
        	queryForm.setStockInDateEnd(requestBody.getStockInDay() + " 23:59:59");
        }

        return this.erpStockInService.selectList(queryForm);
    }

	@Transactional(rollbackFor = Exception.class)
	public synchronized void doStockIn(StockInDoStockInResponseBody responseBody, StockInDoStockInRequestBody requestBody, HttpServletRequest request) throws ApiException {
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
		long stockInId;
		if (requestBody == null || requestBody.getStockInId() == null ) {
			throw new ApiException(PosApiErrorCode.CODE_4001.getCode(), "请求参数错误或缺少参数");
		}
		stockInId=requestBody.getStockInId();
		responseBody.setStockInId(stockInId);

		//校验该仓库是否存在盘点中状态的单
		super.isHaveChecking(request);

		ErpStockIn stockIn = this.erpStockInService.getById(stockInId);
		if (stockIn == null) {
			throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "找不到进仓单： " + stockInId);
		}

		//获取进仓单详情
		StockInGetDetailResponseBody stockDetail = getDetail(stockInId);
		if (stockDetail == null) {
			throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "找不到对应的进仓单信息： " + stockInId);
		}

		List<InvalidRfidModel> invalidRfidList = new ArrayList<>();

		//检查上送的RFID
		List<ErpWarehouseProducts> rfidRecordList = new ArrayList<>();
		Map<Long,Object> mapCombin = new HashMap<>();
		List<ErpWarehouseProducts> warehouseProductsList ;
		if (stockDetail.getType() == StockInTypeEnum.OTHER.getCode()
				|| stockDetail.getType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode()
				|| stockDetail.getType() == StockInTypeEnum.RETURN.getCode()
				|| stockDetail.getType() == StockInTypeEnum.OFFLINE_SALES_REFUND.getCode()) {

			if (requestBody.getRfidList() == null || requestBody.getRfidList().length == 0) {
				throw new ApiException(PosApiErrorCode.CODE_4001.getCode(), "线下销售退货进仓，内部退仓，自提退仓和退货进仓和其他类型的进仓，RFID列表不能为空： " + requestBody.getStockInId());
			}

			List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getListByRfidList(Arrays.asList(requestBody.getRfidList().clone()));
			for (ErpWarehouseProducts rfidRecord : erpWarehouseProductsList) {
				if (rfidRecord == null) {
					throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "找不到对应的RFID信息： " + rfidRecord.getRfid());
				}

				if (!WarehouseProductsStatusEnum.OUT.getCode().equals(rfidRecord.getStatus())) {
					throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "此RFID信息不是已出货状态，不能进行线下销售退货进仓，自提退仓和退货进仓和其他类型的进仓： " + rfidRecord.getRfid());
				}

				if(WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(rfidRecord.getStatus())){
					if(stockDetail.getType() != StockInTypeEnum.SELF_WITHDRAWAL.getCode()){
						invalidRfidList.add(new InvalidRfidModel(rfidRecord.getRfid(), rfidRecord.getStatus().intValue(),rfidRecord.getProductCode()));
					}else{
						ErpWarehouseProducts erpWarehouseProductsCombin = erpWarehouseProductsService.getSetRfidBySingelRfid(rfidRecord.getRfid());
//						if(!erpWarehouseProductsCombin.getStatus().equals(WarehouseProductsStatusEnum.TO_OUT.getCode())){
//							invalidRfidList.add(new InvalidRfidModel(rfidRecord.getRfid(), rfidRecord.getStatus().intValue()));
//						}
						Object objCombin = mapCombin.get(erpWarehouseProductsCombin.getId());
						if(objCombin == null){
							warehouseProductsList = new ArrayList<>();
							warehouseProductsList.add(rfidRecord);
							mapCombin.put(erpWarehouseProductsCombin.getId(),warehouseProductsList);
						}else{
							warehouseProductsList = (List<ErpWarehouseProducts>) objCombin;
							warehouseProductsList.add(rfidRecord);
							mapCombin.put(erpWarehouseProductsCombin.getId(),warehouseProductsList);
						}
					}
				}else{
					if(stockDetail.getType() == StockInTypeEnum.OTHER.getCode()){
						if(!rfidRecord.getLiquidationStatus().equals(WarehouseProductsLiquidationStatusEnum.NON.getCode())){
							invalidRfidList.add(new InvalidRfidModel(rfidRecord.getRfid(), -96,rfidRecord.getProductCode()));
						}
					}
					rfidRecordList.add(rfidRecord);
				}

			}

			if(!mapCombin.isEmpty()){
				for (Map.Entry<Long, Object> entry : mapCombin.entrySet()) {
					warehouseProductsList = (List<ErpWarehouseProducts>) entry.getValue();
					Integer size = erpWarehouseProductsService.getCountBySetId(entry.getKey());
					if(size.equals(warehouseProductsList.size())){
						ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(entry.getKey());
						rfidRecordList.add(erpWarehouseProducts);
					}else{
						for(ErpWarehouseProducts erpWarehouseProducts:warehouseProductsList){
							invalidRfidList.add(new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),erpWarehouseProducts.getProductCode()));
						}
					}
				}
			}

		} else if(stockDetail.getType() == StockInTypeEnum.PURCHASE.getCode())  {
			//检查的RFID 数据
//			List<String> stockRfidList = new ArrayList<>();
			List<PosRfidModel> rfidList ;
			ErpWarehouseProducts erpWarehouseProducts;
			for (PosStockInDetailModel product : stockDetail.getProductList()) {
				rfidList = product.getRfidList();
				for (PosRfidModel rfidModel : rfidList) {
//					stockRfidList.add(rfidModel.getRfid());

					erpWarehouseProducts = erpWarehouseProductsService.getByRfid(rfidModel.getRfid());
					if (erpWarehouseProducts == null) {
						throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "找不到对应的RFID信息： " + rfidModel.getRfid());
					}
					/**
					 * 采购进仓，要检查此RFID信息是不是待销售状态
					 */
					if (!WarehouseProductsStatusEnum.NOT_IN.getCode().equals(erpWarehouseProducts.getStatus())) {
						throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "此RFID信息不是未入库状态，不能进行采购进仓： " + rfidModel.getRfid());
					}
				}
			}
		}

		if (!CollectionUtils.isEmpty(invalidRfidList)) {
			responseBody.setInvalidRfidModelList(invalidRfidList);
			throw new ApiException(PosApiErrorCode.CODE_0010.getCode(),PosApiErrorCode.CODE_0010.getMessage());
		}

		//更新 进仓单状态为完成。
		try {
			StockInModel model = new StockInModel();
			model.setTerminalNumber(operatorModel.getTerminalNumber());
			model.setPosOperator(operatorModel.getId());
			model.setStockInId(requestBody.getStockInId());
			model.setStatus(StockInStatusEnum.COMPETED.getCode());
			model.setCompleteTime(new Date());

			Integer takeDeliveryRecordStatus = null;
			if (stockIn.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode()) {
				ErpTakeDeliveryRecord takeDeliveryRecord = this.takeDeliveryRecordService.getById(Long.parseLong(stockIn.getDeliveryInBillNumber()));
				if (takeDeliveryRecord == null || takeDeliveryRecord.getStatus() == null) {
					throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "找不到提货单，进仓单ID： " + stockIn.getId());
				}
				takeDeliveryRecordStatus = takeDeliveryRecord.getStatus();
			}

			this.stockInHandler.handleStockIn(model, rfidRecordList, takeDeliveryRecordStatus);

		} catch (Exception e) {
			logger.info(e.getMessage(), e);
			throw new ApiException(PosApiErrorCode.CODE_6001.getCode(), e.getMessage());
		}

		//如果是内部销售，更新对应平台的内部销售单状态
		if (stockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
			ErpB2bPurchaseOrder b2bPurchaseOrder = erpB2bPurchaseOrderService.getById(stockIn.getDeliveryInBillNumber());
			if (b2bPurchaseOrder != null) {
				erpStockInApiTools.handleUpdateB2bStockInStatus(b2bPurchaseOrder.getFromPlatformId(), Long.valueOf(b2bPurchaseOrder.getPurchaseOrderSn()), ErpB2BOrderStockInStatusEnum.STOCK_IN_COMPLETE.getCode());
			}
		}
	}


    public StockInGetDetailResponseBody getDetail(Long stockInId)throws ApiException{
    	StockInGetDetailResponseBody model = new StockInGetDetailResponseBody();
        try {
			if (stockInId == null) {
			    return null;
			}

			ErpStockIn stockIn = erpStockInService.getById(stockInId);

			if (stockIn == null) {
			    return null;
			}

			model.setTitle(stockIn.getTitle());
			model.setRemark(stockIn.getRemark());
			model.setStockInId(stockIn.getId());
			model.setType(stockIn.getInType());
			model.setStatus(stockIn.getStatus());
			model.setBillNumber(stockIn.getDeliveryInBillNumber());
			model.setTerminnalNo(stockIn.getTerminalNumber());
			model.setOperator(stockIn.getPosOperator() != null ? takeDeliveryOperatorService.getById(stockIn.getPosOperator()).getOperatorName() : "");
			if(stockIn.getCompleteTime() != null){
				model.setInTime(sdf.format(stockIn.getCompleteTime()));
			}else{
				model.setInTime(sdf.format(stockIn.getApproveTime()));
			}
			if(stockIn.getWarehouseSubId() != null){
				model.setWarehouseSubName(erpWarehouseSubService.getById(stockIn.getWarehouseSubId()).getName());
			}

			List<StockInDetailModel> detailList = erpStockInDetailService.getDetailInfoByStockInId(stockInId);

			List<ShopOrderWarehouseProductsModel> listShopOrderWarehouseProductsModel =  erpWarehouseProductsService.getStockInSelWithdrawal(stockInId);

			ErpRfidForm queryRfidForm = new ErpRfidForm();
			queryRfidForm.setId(stockIn.getId());
			queryRfidForm.setSkuStockId(0L);
			List<ErpWarehouseProducts> rfidRecordList = erpWarehouseProductsService.selectListForStockInNew(queryRfidForm);

			int orderRfidCount = erpWarehouseProductsService.getOrderRfidCountByTakeDeliveryId(stockIn.getId());

			if (StockInStatusEnum.COMPETED.getCode() != stockIn.getStatus()) {
				if (StockInTypeEnum.RETURN.getCode() == stockIn.getInType()
						|| StockInTypeEnum.OFFLINE_SALES_REFUND.getCode() == stockIn.getInType()) {
					model.setIsAllReturn(1);
				} else if (StockInTypeEnum.SELF_WITHDRAWAL.getCode() == stockIn.getInType()) {
					model.setIsAllReturn(1);
					List<ErpWarehouseProducts> neww = new ArrayList<>();
					for(ErpWarehouseProducts erpWarehouseProducts:rfidRecordList){
						if(WarehouseProductsStatusEnum.OUT.getCode().equals(erpWarehouseProducts.getStatus())){
							neww.add(erpWarehouseProducts);
						}
					}
					rfidRecordList = neww;
					if (rfidRecordList != null && rfidRecordList.size() < orderRfidCount) {
						//有未退货的RFID
						model.setIsAllReturn(0);
					}
				}
			}

			List<PosStockInDetailModel> detailModelList = new ArrayList<>();



			PosStockInDetailModel detailModel;
			ShopProduct product;
			int totalQty = 0;
			for (StockInDetailModel detail : detailList) {
				detailModel = new PosStockInDetailModel();
				product = shopProductService.getById(detail.getProductId());
				detailModel.setStockInDetailId(detail.getId());
				detailModel.setProductId(detail.getProductId());
				detailModel.setSkuStockId(detail.getSkuStockId());
				detailModel.setLogo(CommonUtils.getFullPath(product.getPic()));
				if (detail.getSkuStockId() != null) {
					detailModel.setSkuDesc(PosCommonUtil.getSpecStringBySpData(
							shopSkuStockService.getById(detail.getSkuStockId()).getSpData()));
				}
				detailModel.setProductName(product.getName());
				detailModel.setProductQty(detail.getInNumber());
				detailModel.setProductType(product.getProductType());

				if(ProductType.COMBINPRODUCT.getCode().equals(product.getProductType())){
					List<PosCombinRfidModel> combinRfidModelList = new ArrayList<>();
					for (ErpWarehouseProducts wp : rfidRecordList) {
						if (wp.getProductId().equals(product.getId())) {
							PosCombinRfidModel posCombinRfidModel = new PosCombinRfidModel();
							posCombinRfidModel.setWarehouseProductId(wp.getId());
							posCombinRfidModel.setSingleItemList(posSalesTools.setSingleItem(wp));
							combinRfidModelList.add(posCombinRfidModel);
						}
					}
					detailModel.setPosCombinRfidModelList(combinRfidModelList);

				}else{
					detailModel.setRfidList(generateRfidList( rfidRecordList, detail.getProductId(), detail.getSkuStockId(), detail.getId()));

					if (StockInTypeEnum.SELF_WITHDRAWAL.getCode() == stockIn.getInType()) {
						detailModel.setUnReturnRfidList(generateUnreturnRfidList(listShopOrderWarehouseProductsModel, detail.getProductId(), detail.getSkuStockId()));
					}
				}

				totalQty += detail.getInNumber();


				detailModelList.add(detailModel);
			}


			ErpRfidForm rfidForm = new ErpRfidForm();
			rfidForm.setId(stockIn.getId());
			rfidForm.setSkuStockId(0L);
			List<ErpWarehouseProducts> allPrintRfidList = erpWarehouseProductsService.selectListForStockInNew(rfidForm);
			rfidForm.setPrintStatus(RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode());//打印成功的
			List<ErpWarehouseProducts> successPrintRfidList = erpWarehouseProductsService.selectListForStockInNew(rfidForm);
			if (successPrintRfidList.size() == allPrintRfidList.size()) {
				model.setIsAllPrinted(1);
			} else {
				model.setIsAllPrinted(0);
			}

			model.setProductQty(totalQty);
			model.setProductList(detailModelList);

		} catch (ApiException e) {
			logger.info(e.getMessage(), e);
			throw new ApiException(e.getCode(), e.getMessage());
		} catch (Exception e) {
			logger.info(e.getMessage(), e);
			throw new ApiException(PosApiErrorCode.CODE_4007.getCode(), e.getMessage());
		}

        return model;
    }

    private List<PosRfidModel> generateRfidList(List<ErpWarehouseProducts> WarehouseProductsList, Long productId, Long skuStockId, Long detailId) {
    	List<PosRfidModel> list = new ArrayList<>();
    	if (CollectionUtils.isEmpty(WarehouseProductsList)) {
    		return list;
    	}

    	PosRfidModel rfidModel;
    	for (ErpWarehouseProducts wp : WarehouseProductsList) {
			if (detailId.compareTo(wp.getDetailId()) != 0) {
				continue;
			}
    		if (wp.getProductId().compareTo(productId) == 0
    				&& ((wp.getSkuStockId() == null && skuStockId == null)
    						|| (wp.getSkuStockId() != null && skuStockId != null
    						&& wp.getSkuStockId().compareTo(skuStockId) == 0))) {
    			rfidModel = new PosRfidModel();
        		rfidModel.setRfid(wp.getRfid());
        		rfidModel.setProductSn(wp.getProductCode());
        		rfidModel.setInTime(wp.getStockInTime() != null ? sdf.format(wp.getStockInTime()) : "");
        		list.add(rfidModel);
    		}

    	}
    	return list;
    }

    private String[] generateUnreturnRfidList(List<ShopOrderWarehouseProductsModel> listShopOrderWarehouseProductsModel, Long productId, Long skuStockId) {
    	List<String> list = new ArrayList<>();
    	if (CollectionUtils.isEmpty(listShopOrderWarehouseProductsModel)) {
    		return new String[] {};
    	}

    	for (ShopOrderWarehouseProductsModel wp : listShopOrderWarehouseProductsModel) {
    		if (!list.contains(wp.getRfid())
    				&& wp.getProductId().compareTo(productId) == 0
    				&& ((wp.getSkuStockId() == null && skuStockId == null)
    						|| wp.getSkuStockId().compareTo(skuStockId) == 0)
    				&& (wp.getIsRefund() == null || wp.getIsRefund() == 0)) {
        		list.add(wp.getRfid());
    		}

    	}
    	return (String[])list.toArray(new String[list.size()]);
    }

}
