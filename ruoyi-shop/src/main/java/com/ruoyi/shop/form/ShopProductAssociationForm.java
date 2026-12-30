package com.ruoyi.shop.form;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ShopProductAssociationForm {

	private Long id;

	private Long productId;

	private String warehouseTypes;

	private String name;

	private String productSn;

}
