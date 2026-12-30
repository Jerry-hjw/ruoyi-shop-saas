/**
 * <p>IJPay 让支付触手可及，封装了微信支付、支付宝支付、银联支付常用的支付方式以及各种常用的接口。</p>
 *
 * <p>不依赖任何第三方 mvc 框架，仅仅作为工具使用简单快速完成支付模块的开发，可轻松嵌入到任何系统里。 </p>
 *
 * <p>IJPay 交流群: 723992875</p>
 *
 * <p>Node.js 版: https://gitee.com/javen205/TNWX</p>
 *
 * <p>云闪付-订单查询</p>
 *
 * @author Javen
 */
package com.ruoyi.kuaidi100.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class KuaidiModel extends BaseModel {
    /**
     * 快递编码
     */
    private String com;
    /**
     * 快递单号
     */
    private String num;
    /**
     * 收或寄件人电话号码
     */
    private String phone;
    /**
     * 出发地城市
     */
    private String from;
    /**
     * 目的地城市
     */
    private String to;
    /**
     * 添加此字段表示开通行政区域解析功能。0：关闭（默认），1：开通行政区域解析功能以及物流轨迹增加物流状态值，2：开通行政解析功能以及物流轨迹增加物流状态值并且返回出发、目的及当前城市信息
     */
    private int resultv2;
    /**
     * 返回格式：0：json格式（默认），1：xml，2：html，3：text
     */
    private String show;
    /**
     * 返回结果排序:desc降序（默认）,asc 升序
     */
    private String order;
}
