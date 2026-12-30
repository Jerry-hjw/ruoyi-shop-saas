package com.ruoyi.pos.model;

import java.util.List;

import com.ruoyi.model.PosRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 出货单商品 FOR POS model
 */
@Data
public class PosStockOutProductModel {

	@ApiModelProperty(value = "ID")
	private Long stockOutDetailId;

	@ApiModelProperty(value = "logo pic url")
	private String logo;

	@ApiModelProperty(value = "商品编号")
	private Long productId;

	@ApiModelProperty(value = "商品名称")
	private String productName;


	@ApiModelProperty(value = "规格ID", example = "1")
	private Long skuStockId;

	@ApiModelProperty(value = "规格", example = "容量：800xml")
	private String skuDesc;

	@ApiModelProperty(value = "商品数量", example = "100")
	private Integer productQty;

	@ApiModelProperty(value = "RFID列表")
	private List<PosRfidModel>  rfidList;

	@ApiModelProperty(value = "商品类型")
	private Integer productType;

	@ApiModelProperty(value = "套装商品列表")
	private List<PosCombinRfidModel> posCombinRfidModelList;

}
