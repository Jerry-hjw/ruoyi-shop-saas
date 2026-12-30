package com.ruoyi.pos.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpStockOutDetail;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockOutQueryForm;
import com.ruoyi.model.PosRfidModel;
import com.ruoyi.model.StockOutModel;
import com.ruoyi.erp.service.IErpStockOutDetailService;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IErpWarehouseSubService;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.InvalidRfidModel;
import com.ruoyi.pos.model.PosCombinRfidModel;
import com.ruoyi.pos.model.PosStockOutProductModel;
import com.ruoyi.pos.model.StockOutPosModel;
import com.ruoyi.pos.model.request.StockOutDoStockOutRequestBody;
import com.ruoyi.pos.model.request.StockOutGetListRequestBody;
import com.ruoyi.pos.model.response.StockOutDoStockOutResponseBody;
import com.ruoyi.pos.model.response.StockOutGetDetailResponseBody;
import com.ruoyi.pos.utils.PosCommonUtil;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopTakeDeliverySalespoint;
import com.ruoyi.shop.handler.StockOutHandler;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author zhengyu
 */
@Component
public class PosStockOutTools extends PosBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private IErpStockOutService erpStockOutService;
	@Autowired
    private IErpStockOutDetailService erpStockOutDetailService;
	@Autowired
    private IShopProductService shopProductService;
	@Autowired
    private IShopSkuStockService shopSkuStockService;
	@Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;
	@Autowired
    private IShopTakeDeliveryOperatorService takeDeliveryOperatorService;
//	@Autowired
//    private SupplierAccountChangeHandler supplierAccountChangeHandler;
	@Autowired
	private PosSalesTools posSalesTools;
	@Autowired
	private StockOutHandler stockOutHandler;
	@Autowired
	private IShopTakeDeliverySalespointService salespointService;
//	@Autowired
//	private IShopTakeDeliveryPosService shopTakeDeliveryPosService;
	@Autowired
	private IErpWarehouseSubService warehouseSubService;


    public TableDataInfo query(StockOutGetListRequestBody requestBody) {
		HttpServletRequest request = ServletUtils.getRequest();
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);

        ErpStockOutQueryForm queryForm = new ErpStockOutQueryForm();
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        queryForm.setWarehouseId(operatorModel.getWarehouseId());
		if (operatorModel.getPosType().equals(ShopTakeDeliveryPosTypeEnum.SALES_POINT.getCode())){
			ShopTakeDeliverySalespoint salesPoint = salespointService.getById(operatorModel.getSalespointId());
			if (salesPoint != null) {
				queryForm.setWarehouseSubId(salesPoint.getSubWarehouseId());
			}

		}
        queryForm.setId(requestBody.getStockOutId());
        if (StringUtils.isNotBlank(requestBody.getType())) {
        	String[] typeArr = requestBody.getType().split(",");
        	List<Integer> typeList = new ArrayList<>();
        	for (String type : typeArr) {
        		typeList.add(Integer.valueOf(type));
        	}
        	queryForm.setStockOutTypeList(typeList);
        }

        if (StringUtils.isNotBlank(requestBody.getStatus())) {
        	String[] statusArr = requestBody.getStatus().split(",");
        	List<Integer> statusList = new ArrayList<>();
        	for (String status : statusArr) {
        		statusList.add(Integer.valueOf(status));
        	}
        	queryForm.setStatusList(statusList);
        }

        if (StringUtils.isNotBlank(requestBody.getStockOutDate())) {
        	queryForm.setCompleteTimeBegin(requestBody.getStockOutDate());
        }

        if (StringUtils.isNotBlank(requestBody.getStockOutDate())) {
       	 	queryForm.setCompleteTimeEnd(requestBody.getStockOutDate());
        }

        TableDataInfo result = erpStockOutService.selectListForPos(queryForm);

        List<StockOutModel> list = (List<StockOutModel>)result.getRows();

        List<StockOutPosModel> listOutPos = new ArrayList<>();
        StockOutPosModel outPos;
        for (StockOutModel out : list) {
        	outPos = new StockOutPosModel();
        	outPos.setStockOutId(out.getId());
        	outPos.setOrderSn(out.getDeliveryOutBillNumber());
        	outPos.setApproveDatetime(out.getApproveTime() != null ? sdf.format(out.getApproveTime()) : "");
        	outPos.setCompleteTime(out.getCompleteTime() != null ? sdf.format(out.getCompleteTime()) : "");
        	outPos.setType(out.getStockOutType());
        	outPos.setBillNumber(
        			StringUtils.isNotBlank(out.getDeliveryOutBillNumber()) ?
        						out.getDeliveryOutBillNumber() : String.valueOf(out.getOrderDeliveryId()));
        	outPos.setProductCount(out.getOutQtySum());
			outPos.setWarehouseSubName(out.getWarehouseSubName());
        	listOutPos.add(outPos);
        }
        result.setRows(listOutPos);
        return result;
    }
    /**
     * 完成出仓
     * @param requestBody
     * @throws ApiException
     */
	public  StockOutDoStockOutResponseBody doStockOut(StockOutDoStockOutRequestBody requestBody, Integer salePointType) throws Exception {
		//检查参数
		if (requestBody == null || requestBody.getStockOutId() == null
				|| requestBody.getRfidList() == null) {
			throw new ApiException(PosApiErrorCode.CODE_4001.getCode(), "请求参数错误或缺少参数");
		}

		String[] singleRfidList = requestBody.getRfidList();

		StockOutDoStockOutResponseBody response = new StockOutDoStockOutResponseBody();
		List<InvalidRfidModel> invalidRfidList = new ArrayList<>();
		//检查登录信息
		HttpServletRequest request = ServletUtils.getRequest();
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);

		//校验该仓库是否存在盘点中状态的单
		super.isHaveChecking(request);

		//检查出仓单信息
		StockOutGetDetailResponseBody stockDetail = getDetail(requestBody.getStockOutId());
		if (stockDetail == null) {
			throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "找不到对应的出仓单信息： " + requestBody.getStockOutId());
		}

		/**
		 * 检查用户TOKEN中对应的仓库编号是否与出仓单编号一致
		 */
		if (stockDetail.getWarehouseId().compareTo(operatorModel.getWarehouseId()) != 0) {
			throw new ApiException(PosApiErrorCode.CODE_4004.getCode(), "该用户不能对此仓库的出仓单进行操作[仓库编号: " + requestBody.getStockOutId() + "]");
		}

		List<String> posOutRfidList = new ArrayList<>(Arrays.asList(requestBody.getRfidList()));

		//----检查上送的RFID状态----
		checkDoStockOutRfid(stockDetail.getStockOutId(), stockDetail.getType(), requestBody, invalidRfidList, operatorModel);

		if (!CollectionUtils.isEmpty(invalidRfidList)) {
			response.setInvalidRfidModelList(invalidRfidList);
			return response;
		}


		//更新出仓单状态为已完成，并更新RFID 数据
		StockOutModel stockOutModel = new StockOutModel();
		stockOutModel.setId(requestBody.getStockOutId());
		stockOutModel.setStatus(StockOutStatusEnum.COMPLETED.getCode());
		stockOutModel.setCompleteTime(new Date());
		stockOutModel.setPosOperator(operatorModel.getId());
		stockOutModel.setTerminalNumber(operatorModel.getTerminalNumber());

		/**
		 * 进行出仓，如果有不匹配的RFID，则返回
		 */
		List<Map<String, Object>> errMapList = this.stockOutHandler.updateComplete(stockOutModel, requestBody.getRfidList(), posOutRfidList, singleRfidList, salePointType);

		for (Map<String, Object> map : errMapList) {
			invalidRfidList.add(new InvalidRfidModel(String.valueOf(map.get("rfid")), (Integer) map.get("status"), String.valueOf(map.get("productCode"))));
		}
		response.setInvalidRfidModelList(invalidRfidList);

		return response;
	}

	private void checkDoStockOutRfid(Long stockOutId, Integer stockOutType, StockOutDoStockOutRequestBody requestBody,
			List<InvalidRfidModel> invalidRfidList, ShopTakeDeliveryOperatorModel operatorModel) {
		String[] rfidList = requestBody.getRfidList();
		List<String> newRfidList = new ArrayList<>();
		//检查RFID 数据
		List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.list(
				new LambdaQueryWrapper<ErpWarehouseProducts>().in(ErpWarehouseProducts::getRfid, rfidList));

		Map<String,Object> map = new HashMap<>();
		Map<Long,Object> mapCombin = new HashMap<>();
		List<ErpWarehouseProducts> warehouseProductsList;

		for (ErpWarehouseProducts outRfid : erpWarehouseProductsList) {
			if(ShopTakeDeliveryPosTypeEnum.WAREHOUSE.getCode().equals(operatorModel.getPosType())) {
				if (!outRfid.getWarehouseId().equals(operatorModel.getWarehouseId())) {
					throw new ApiException(PosApiErrorCode.CODE_9004.getCode(),PosApiErrorCode.CODE_9004.getMessage());
				}
			} else {
				if (!outRfid.getWarehouseId().equals(operatorModel.getWarehouseId())
						|| !outRfid.getWarehouseSubId().equals(operatorModel.getWarehouseSubId())) {
					throw new ApiException(PosApiErrorCode.CODE_9004.getCode(),PosApiErrorCode.CODE_9004.getMessage());
				}
			}

			//只有这三种状态可以进行RFID 替换:待销售，已冻结，待出货
			if (!outRfid.getStatus().equals(WarehouseProductsStatusEnum.TO_SALE.getCode())
					&& !outRfid.getStatus().equals(WarehouseProductsStatusEnum.LOCKED.getCode())
					&& !outRfid.getStatus().equals(WarehouseProductsStatusEnum.TO_OUT.getCode())) {
				if (WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(outRfid.getStatus())) {
					ErpWarehouseProducts erpWarehouseProductsCombin = erpWarehouseProductsService.getSetRfidBySingelRfid(outRfid.getRfid());
					//上送的如果是已被组装的但不是待出货的不行
					if (!erpWarehouseProductsCombin.getStatus().equals(WarehouseProductsStatusEnum.TO_OUT.getCode())) {
						invalidRfidList.add(new InvalidRfidModel(outRfid.getRfid(), outRfid.getStatus(), outRfid.getProductCode()));
					}
					Object objCombin = mapCombin.get(erpWarehouseProductsCombin.getId());
					if (objCombin == null) {
						warehouseProductsList = new ArrayList<>();
						warehouseProductsList.add(outRfid);
						mapCombin.put(erpWarehouseProductsCombin.getId(), warehouseProductsList);
					} else {
						warehouseProductsList = (List<ErpWarehouseProducts>) objCombin;
						warehouseProductsList.add(outRfid);
						mapCombin.put(erpWarehouseProductsCombin.getId(), warehouseProductsList);
					}
				} else {
					invalidRfidList.add(new InvalidRfidModel(outRfid.getRfid(), outRfid.getStatus(), outRfid.getProductCode()));
				}
			}else if(WarehouseProductReplaceEnum.YES_REPLACE.getCode().equals(outRfid.getIsReplace())){
				Object obj = map.get(outRfid.getProductId().toString() + "," + outRfid.getSkuStockId());
				if (obj == null) {
					warehouseProductsList = new ArrayList<>();
					warehouseProductsList.add(outRfid);
					map.put(outRfid.getProductId().toString() + "," + outRfid.getSkuStockId(), warehouseProductsList);
				} else {
					warehouseProductsList = (List<ErpWarehouseProducts>) obj;
					warehouseProductsList.add(outRfid);
					map.put(outRfid.getProductId().toString() + "," + outRfid.getSkuStockId(), warehouseProductsList);
				}
				newRfidList.add(outRfid.getRfid());
			}else {
				invalidRfidList.add(new InvalidRfidModel(outRfid.getRfid(), outRfid.getStatus(), outRfid.getProductCode()));
			}

		}

		if(!mapCombin.isEmpty()){
			for (Map.Entry<Long, Object> entry : mapCombin.entrySet()) {
//				warehouseProductsList = (List<ErpWarehouseProducts>) entry.getValue();
				ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(entry.getKey());
				Object obj = map.get(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId());
				if(obj == null){
					warehouseProductsList = new ArrayList<>();
					warehouseProductsList.add(erpWarehouseProducts);
					map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(), warehouseProductsList);
				}else{
					warehouseProductsList = (List<ErpWarehouseProducts>) obj;
					warehouseProductsList.add(erpWarehouseProducts);
					map.put(erpWarehouseProducts.getProductId().toString() + "," + erpWarehouseProducts.getSkuStockId(), warehouseProductsList);
				}
				newRfidList.add(erpWarehouseProducts.getRfid());
			}
		}

		if (!CollectionUtils.isEmpty(invalidRfidList)) {
			return;
		}
		//其他出仓，待销售商品才能用来被替换
		Integer count;
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			warehouseProductsList = (List<ErpWarehouseProducts>) entry.getValue();
			ShopProduct shopProduct = shopProductService.getById(warehouseProductsList.get(0).getProductId());
			if ((stockOutType == StockOutTypeEnum.OTHER.getCode()
					) && !ProductType.SINGPRODUCT.getCode().equals(shopProduct.getProductType())) {

				count = erpWarehouseProductsService.getCountByProductInfoStatusAndType(warehouseProductsList.get(0).getWarehouseId(),warehouseProductsList.get(0).getProductId(),
						warehouseProductsList.get(0).getSkuStockId(),
						WarehouseProductsStatusEnum.TO_SALE.getCode(),
						WarehouseProductTypeEnum.COMMON.getCode());

				if(count < warehouseProductsList.size()){
					for (ErpWarehouseProducts erpWarehouseProducts : warehouseProductsList) {
						if(!WarehouseProductsStatusEnum.TO_SALE.getCode().equals(erpWarehouseProducts.getStatus())){
							invalidRfidList.add(new InvalidRfidModel(erpWarehouseProducts.getRfid(),erpWarehouseProducts.getStatus(),count.longValue()));
						}
					}
				}
			}

		}
		requestBody.setRfidList(newRfidList.toArray(new String[0]));

	}

    public StockOutGetDetailResponseBody getDetail(Long stockOutId)throws ApiException {
    	StockOutGetDetailResponseBody model = new StockOutGetDetailResponseBody();
        try {
			if (stockOutId == null) {
			    throw new ApiException(ApiErrorCode.CODE_500.getCode(),"出仓单编号为空");
			}
			ErpStockOut stockOut = erpStockOutService.getById(stockOutId);
			if (stockOut == null) {
				throw new ApiException(ApiErrorCode.CODE_500.getCode(),"找不到对应的出仓单信息： " + stockOutId);
			}
			model.setStockOutId(stockOut.getId());
			model.setOrderSn(stockOut.getDeliveryOutBillNumber());
			model.setType(stockOut.getStockOutType());
			model.setStatus(stockOut.getStatus());
			model.setBillNumber(stockOut.getOrderDeliveryId() != null ? String.valueOf(stockOut.getOrderDeliveryId()) : stockOut.getDeliveryOutBillNumber());
			model.setTerminalNo(stockOut.getTerminalNumber());
			model.setOperator(stockOut.getPosOperator() != null ? takeDeliveryOperatorService.getById(stockOut.getPosOperator()).getOperatorName() : "");
			model.setApproveDatetime(stockOut.getApproveTime() != null ? sdf.format(stockOut.getApproveTime()) : "");
			model.setCompleteTime(stockOut.getCompleteTime() != null ? sdf.format(stockOut.getCompleteTime()) : "");
			model.setWarehouseId(stockOut.getWarehouseId());
			model.setWarehouseSubId(stockOut.getWarehouseSubId());
			ErpWarehouseSub erpWarehouseSub = warehouseSubService.getById(stockOut.getWarehouseSubId());
			if(erpWarehouseSub != null){
				model.setWarehouseSubName(erpWarehouseSub.getName());
			}
			LambdaQueryWrapper<ErpStockOutDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
	        lambdaQueryWrapper.eq(ErpStockOutDetail::getStockOutId, stockOut.getId());
			List<ErpStockOutDetail> detailList = erpStockOutDetailService.list(lambdaQueryWrapper);
			//获取出仓单对应的RFID列表
			List<ErpWarehouseProducts> rfidList = null;
			if (stockOut.getStatus() == StockOutStatusEnum.COMPLETED.getCode()) {
				ErpRfidForm rfidForm = new ErpRfidForm();
				rfidForm.setId(stockOut.getId());
				rfidForm.setSkuStockId(0L);
				rfidList = erpWarehouseProductsService.selectListForStockOutNew(rfidForm);
			} else {
				if (stockOut.getStockOutType() == StockOutTypeEnum.OTHER.getCode()) {
					ErpRfidForm queryForm = new ErpRfidForm();
					queryForm.setSkuStockId(0L);
					queryForm.setId(stockOut.getId());
					rfidList = erpWarehouseProductsService.getListByOtherStockOut(queryForm);
				} else if (stockOut.getStockOutType() == StockOutTypeEnum.SALE.getCode() || stockOut.getStockOutType() == StockOutTypeEnum.OFFLINE_SALES.getCode()) {
					rfidList = erpWarehouseProductsService.getListByStockOutId(stockOutId);
				} else if (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
					rfidList = erpWarehouseProductsService.getListBySelfPickupStockOutId(stockOutId);
				} else if (stockOut.getStockOutType() == StockOutTypeEnum.INNER_SALES.getCode()) {
					rfidList = erpWarehouseProductsService.getListByInnerSaleStockOutId(stockOutId);
				}
			}
			List<PosStockOutProductModel> detailModelList = new ArrayList<>();
			PosStockOutProductModel detailModel;
			ShopProduct product;
//			ErpRfidForm queryRfidForm = null;
//			List<ProductRfidModel> detaliRfidList = null;
			for (ErpStockOutDetail detail : detailList) {
				if (detail.getOutQty() == 0) {
					continue;
				}
				detailModel = new PosStockOutProductModel();
				product = shopProductService.getById(detail.getProductId());
				detailModel.setStockOutDetailId(detail.getId());
				detailModel.setProductId(detail.getProductId());
				detailModel.setSkuStockId(detail.getSkuStockId());
				detailModel.setLogo(CommonUtils.getFullPath(product.getPic()));
				if (detail.getSkuStockId() != null) {
					detailModel.setSkuDesc(PosCommonUtil.getSpecStringBySpData(
							shopSkuStockService.getById(detail.getSkuStockId()).getSpData()));
				}
//				queryRfidForm = new ErpRfidForm();
//				queryRfidForm.setDetailId(detail.getId());
//				detaliRfidList = erpStockOutService.getRfidList(queryRfidForm);

				detailModel.setProductName(product.getName());
				detailModel.setProductQty(detail.getOutQty());
				detailModel.setProductType(product.getProductType());
				int i = 0;

				if(ProductType.COMBINPRODUCT.getCode().equals(product.getProductType())){
					List<PosCombinRfidModel> combinRfidModelList = new ArrayList<>();
					for (ErpWarehouseProducts wp : rfidList) {
						if (wp.getProductId().equals(product.getId())) {
							PosCombinRfidModel posCombinRfidModel = new PosCombinRfidModel();
							posCombinRfidModel.setWarehouseProductId(wp.getId());
							posCombinRfidModel.setSingleItemList(posSalesTools.setSingleItem(wp));
							combinRfidModelList.add(posCombinRfidModel);
							i++;
							if(i >= detail.getOutQty()){
								break;
							}
						}
					}
					detailModel.setPosCombinRfidModelList(combinRfidModelList);

				} else {
					if ((stockOut.getStatus() == StockOutStatusEnum.APPROVED.getCode()
							|| stockOut.getStatus() == StockOutStatusEnum.REFUSE.getCode())
							&& (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()
							|| stockOut.getStockOutType() == StockOutTypeEnum.SALE.getCode())) {
						detailModel.setRfidList(generateProductRfidList(detail, rfidList, stockOut.getStatus()));
					} else if (stockOut.getStatus() == StockOutStatusEnum.COMPLETED.getCode()) {
						detailModel.setRfidList(generateProductRfidList(detail, rfidList, StockOutStatusEnum.COMPLETED.getCode()));
					} else {
						detailModel.setRfidList(null);
					}
				}


				detailModelList.add(detailModel);
			}

			model.setProductList(detailModelList);

		} catch (Exception e) {
			logger.info(ExceptionUtils.getStackTrace(e));
			throw new RuntimeException(e);
		}
        return model;
    }


    private List<PosRfidModel> generateProductRfidList(ErpStockOutDetail detail, List<ErpWarehouseProducts> WarehouseProductsList, Integer stockOutStatus) {
    	List<PosRfidModel> list = new ArrayList<>();
    	if (CollectionUtils.isEmpty(WarehouseProductsList)) {
    		return list;
    	}

    	PosRfidModel rfidModel;
    	for (ErpWarehouseProducts wp : WarehouseProductsList) {
			if (detail.getId() != null && wp.getDetailId() != null
				&& detail.getId().compareTo(wp.getDetailId()) != 0) {
				continue;
			}
			if (list.size() < detail.getOutQty()
					&& detail.getProductId().compareTo(wp.getProductId()) == 0
					&& ((detail.getSkuStockId() == null && wp.getSkuStockId() == null)
					|| (detail.getSkuStockId() != null && wp.getSkuStockId() != null
					&& detail.getSkuStockId().compareTo(wp.getSkuStockId()) == 0))) {

				if (StockOutStatusEnum.COMPLETED.getCode() == stockOutStatus) {
					rfidModel = new PosRfidModel();
					rfidModel.setRfid(wp.getRfid());
					rfidModel.setProductSn(wp.getProductCode());
					rfidModel.setItemNo(wp.getItemNo());
					rfidModel.setInTime(sdf.format(wp.getStockInTime()));
					if (!checkRfidExistInList(list, rfidModel.getRfid())) {
						list.add(rfidModel);
					}
				} else if (!wp.getStatus().equals(WarehouseProductsStatusEnum.OUT.getCode())) {
					rfidModel = new PosRfidModel();
					rfidModel.setRfid(wp.getRfid());
					rfidModel.setInTime(sdf.format(wp.getStockInTime()));
					rfidModel.setItemNo(wp.getItemNo());
					if (!checkRfidExistInList(list, rfidModel.getRfid())) {
						list.add(rfidModel);
					}
				}


			}

    	}
    	return list;
    }

	private boolean checkRfidExistInList(List<PosRfidModel> list, String rfid) {
		for (PosRfidModel model : list) {
			if (model.getRfid().equals(rfid)) {
				return true;
			}
		}
		return false;
	}
}
