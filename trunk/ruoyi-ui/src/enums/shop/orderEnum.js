export const RefundStatus = [
  {
    code: 0,
    name: '审核中'
  },
  {
    code: 1,
    name: '审核通过'
  },
  {
    code: 2,
    name: '商品寄回'
  },
  {
    code: 3,
    name: '审核拒绝'
  },
  {
    code: 4,
    name: '退款失败'
  },
  {
    code: 5,
    name: '退款成功'
  },
  {
    code: 6,
    name: '待退款'
  }
];

export const TakeDeliveryStatusEnum = [
  {
    code: 0,
    name: '待核销'
  },
  {
    code: 1,
    name: '已核销'
  },
  {
    code: 2,
    name: '已取消'
  }
];

export const DeliveryStatusEnum = [
  {
    code: 7,
    name: '待发货'
  },
  {
    code: 8,
    name: '已发货'
  },
  {
    code: 9,
    name: '已收货'
  },
  {
    code: 10,
    name: '已取消'
  },
  {
    code: 21,
    name: '已捡货'
  },
  {
    code: 22,
    name: '已打包'
  },
  {
    code: 23,
    name: '已发运'
  }
]

export const OrderStatusEnum = [
  {
    code: 0,
    name: '待付款'
  },
  {
    code: 1,
    name: '待发货'
  },
  {
    code: 2,
    name: '已发货'
  },
  {
    code: 3,
    name: '已收货'
  },
  {
    code: 4,
    name: '已取消'
  },
  {
    code: 5,
    name: '已完成'
  },
  {
    code: 6,
    name: '已退款'
  },
]

export const OrderStatusOverseasEnum = [
  {
    code: 0,
    name: '待付款'
  },
  {
    code: 1,
    name: '已存仓'
  },
  {
    code: 2,
    name: '待提货'
  },
  {
    code: 3,
    name: '已收货'
  },
  {
    code: 4,
    name: '已取消'
  },
  {
    code: 5,
    name: '已完成'
  },
  {
    code: 6,
    name: '已退款'
  },
]

export const PayTypeEnum = [
  {
    code: 0,
    name: '未支付'
  },
  {
    code: 1,
    name: '支付宝'
  },
  {
    code: 2,
    name: '微信'
  },
  {
    code: 3,
    name: '银行汇款'
  },
  {
    code: 4,
    name: '联动支付-收银台'
  },
  {
    code: 5,
    name: '微信支付(跨境)'
  },
  {
    code: 6,
    name: '联动支付-银行卡支付'
  },
  {
    code: 7,
    name: '银联UPOP'
  },
  {
    code: 8,
    name: '现金'
  },
  {
    code: 9,
    name: '银行卡'
  },
  {
    code: 10,
    name: '支票'
  },
  {
    code: 11,
    name: 'ICBCepay'
  },
  {
    code: 12,
    name: 'Mpay'
  },
  {
    code: 13,
    name: 'VISA'
  },
  {
    code: 14,
    name: 'MASTER'
  },
  {
    code: 15,
    name: 'Uepay'
  },
  {
    code: 16,
    name: 'BOCpay'
  },
  {
    code: 17,
    name: '澳门通咭'
  },
  {
    code: 18,
    name: '月结'
  },
  {
    code: 19,
    name: '银联'
  },
  {
    code: 20,
    name: '微信支付(国内)'
  },
  {
    code: 21,
    name: '银联商务-微信支付'
  },
  {
    code: 22,
    name: '银联商务-云闪付支付'
  }
]

export const SourceType = [
  {
    code: 0,
    name: 'PC'
  },
  {
    code: 1,
    name: 'H5'
  },
  {
    code: 2,
    name: '线下销售'
  }
]

export const OrderTypeEnum = [
  {
    code: 0,
    name: '正常订单'
  },
  {
    code: 1,
    name: '秒杀订单'
  }
]

export const OperateOptions = [
  {
    name: "批量发货",
    code: 1
  },
  {
    name: "关闭订单",
    code: 2
  },
  {
    name: "删除订单",
    code: 3
  }
]

export const WarehouseType = [
  {
    name: "保税仓",
    code: 0
  },
  {
    name: "国内仓",
    code: 1
  },
  {
    name: "海外仓",
    code: 2
  }
]

export const OrderSettlementStatusEnum = [
  {
    code: 0,
    name: "待结算"
  },
  {
    code: 1,
    name: "已结算"
  },
  {
    code: 2,
    name: "无需结算"
  },
  {
    code: 3,
    name: "已退回"
  }
]

export const RefundStatusEnum = [
  {
    code: 0,
    name: "审核中"
  },
  {
    code: 1,
    name: "审核通过"
  },
  {
    code: 2,
    name: "商品寄回"
  },
  {
    code: 3,
    name: "审核拒绝"
  },
  {
    code: 4,
    name: "退款失败"
  },
  {
    code: 5,
    name: "退款成功"
  },
  {
    code: 6,
    name: "待退款"
  }
]

//订单报关状态
export const ApplyToCustomsEnum = [
  {
    code: 0,
    name: '支付未报关'
  },
  {
    code: 1,
    name: '支付报关中'
  },
  {
    code: 2,
    name: '支付报关成功'
  },
  {
    code: 3,
    name: '支付报关失败'
  },
]
