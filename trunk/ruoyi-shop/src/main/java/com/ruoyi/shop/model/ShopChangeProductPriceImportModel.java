package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * ErpWarehouseProducts model
 *
 * @author ruoyi
 * @date 2021-04-08
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ShopChangeProductPriceImportModel implements Serializable {

	private static final long serialVersionUID=1L;

	@Excel(name = "id",sort = 1)
	private Long id;

	@Excel(name = "商品编号",sort = 2)
	private Long productId;

	@Excel(name = "商品名称",sort = 3)
	private String name;

	@Excel(name = "会员价",sort = 6)
	private BigDecimal price;

	@Excel(name = "零售价",sort = 5)
	private BigDecimal originalPrice;

	@Excel(name = "初级加盟价格",sort = 7)
	private BigDecimal agentPrice;

	@Excel(name = "高级加盟价格",sort = 8)
	private BigDecimal secAgentPrice;

	@Excel(name = "区域加盟价格",sort = 9)
	private BigDecimal regionalAgentPrice;

	@Excel(name = "省级加盟价格",sort = 10)
	private BigDecimal provincialAgentPrice;

	@Excel(name = "商品货号",sort = 4)
	private String productSn;

	@Excel(name = "仓库类型",readConverterExp = "0=保税仓,1=国内仓,2=海外仓",sort = 2)
	private Integer warehouseType;

	@Excel(name = "上架状态",readConverterExp = "0=下架,1=上架",sort = 12)
	private Integer status;

}
