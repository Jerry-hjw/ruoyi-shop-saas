export const WarehouseProductsStatusEnum = [
  {
    code: -1,
    name: '未入库'
  },
  {
    code: 0,
    name: '待销售'
  },
  {
    code: 1,
    name: '已冻结'
  },
  {
    code: 2,
    name: '待出货'
  },
  {
    code: 3,
    name: '已出货'
  },
  {
    code: 4,
    name: '已报损'
  },
  {
    code: 5,
    name: '已被组装'
  },
]

export const ErpStockCheckDetailRfidCheckStatusEnum = [
  {
    code: 0,
    name: '未盘点'
  },
  {
    code: 1,
    name: '已盘点'
  }
]

export const LabelTypeEnum = [
  {
    code: 0,
    name: '医疗PET U9(树脂) 55*30mm'
  },
  {
    code: 1,
    name: '不干胶 U9(树脂) 73*20mm'
  },
  {
    code: 2,
    name: '不干胶 R6p(树脂) 73x21mm'
  },
  {
    code: 3,
    name: '铜版纸 U9(蜡基) 54x34mm'
  },
  {code: 4,
   name: 'U8 (树脂) 100x30mm'}
]

export const RfidPrintStatusEnum = [
  {
    code: -1,
    name: '未打印'
  },
  {
    code: 0,
    name: '打印中'
  },
  {
    code: 1,
    name: '打印成功'
  },
  {
    code: 2,
    name: '打印失败'
  }
]
