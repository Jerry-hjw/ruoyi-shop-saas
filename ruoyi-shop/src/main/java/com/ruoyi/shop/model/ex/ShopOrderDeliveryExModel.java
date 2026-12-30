package com.ruoyi.shop.model.ex;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.domain.ShopOrderDeliveryItem;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ShopOrderDeliveryExModel {

    @Excel(name = "订单编号")
    private String orderSn;

    @Excel(name = "收货人名称")
    private String receiverName;

    @Excel(name = "收货人手机号")
    private String receiverPhone;

    @Excel(name = "收货地址")
    private String receiverDetailAddress;

    @Excel(name = "商品内容",width=60)
    private String productDetail;

    @Excel(name = "发货单状态",readConverterExp = "7=待发货,8=已发货,9=已收货,10=已取消,11=发货中,21=已捡货,22=已打包,23=已发运")
    private Integer status;

    /** 提交时间 */
    @Excel(name = "下单时间",dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "快递公司")
    private String deliveryCompany;

    @Excel(name = "快递单号")
    private String waybillNumbers;

    private String waybillNumber;

    private List<ShopOrderDeliveryItem> shopOrderDeliveryItemList;

    /** 省份/直辖市 */
//    @Excel(name = "省份/直辖市")
    private String receiverProvince;

    /** 城市 */
//    @Excel(name = "城市")
    private String receiverCity;

    /** 区 */
//    @Excel(name = "区")
    private String receiverRegion;
}
