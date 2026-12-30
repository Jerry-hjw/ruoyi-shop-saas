import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

/* Layout */
import Layout from '@/layout'
import ParentView from '@/components/ParentView';

/**
 * Note: 路由配置项
 *
 * hidden: true                   // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 * alwaysShow: true               // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 *                                // 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 *                                // 若你想不管路由下面的 children 声明的个数都显示你的根路由
 *                                // 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 * redirect: noRedirect           // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'             // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * meta : {
    noCache: true                // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
    roles: ['admin','editor']    // 设置该路由进入的权限，支持多个权限叠加
    title: 'title'               // 设置该路由在侧边栏和面包屑中展示的名字
    icon: 'svg-name'             // 设置该路由的图标，对应路径src/assets/icons/svg
    breadcrumb: false            // 如果设置为false，则不会在breadcrumb面包屑中显示
  }
 */

// 公共路由
export const constantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: (resolve) => require(['@/views/redirect'], resolve)
      }
    ]
  },
  {
    path: '/login',
    component: (resolve) => require(['@/views/login'], resolve),
    hidden: true
  },
  {
    path: '/404',
    component: (resolve) => require(['@/views/error/404'], resolve),
    hidden: true
  },
  {
    path: '/401',
    component: (resolve) => require(['@/views/error/401'], resolve),
    hidden: true
  },
  {
    path: '/refresh',
    component: (resolve) => require(['@/views/refresh'], resolve),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    redirect: 'index',
    children: [
      {
        path: 'index',
        component: (resolve) => require(['@/views/index'], resolve),
        name: '首页',
        meta: {title: '首页', icon: 'dashboard', noCache: true, affix: true}
      }
    ]
  },
  {
    path: '/user',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'profile',
        component: (resolve) => require(['@/views/system/user/profile/index'], resolve),
        name: 'Profile',
        meta: {title: '个人中心', icon: 'user'}
      }
    ]
  },
  {
    path: '/dict',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'type/data/:id(\\d+)',
        component: (resolve) => require(['@/views/system/dict/data'], resolve),
        name: 'Data',
        meta: {title: '字典数据', icon: ''}
      }
    ]
  },
  {
    path: '/job',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'log',
        component: (resolve) => require(['@/views/monitor/job/log'], resolve),
        name: 'JobLog',
        meta: {title: '调度日志'}
      }
    ]
  },
  {
    path: '/gen',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'edit/:tableId(\\d+)',
        component: (resolve) => require(['@/views/tool/gen/editTable'], resolve),
        name: 'GenEdit',
        meta: {title: '修改生成配置'}
      }
    ]
  },
  {
    path: '/news/details',
    component: Layout,
    children: [
      {
        path: `/news/details/:id`,
        component: (resolve) => require(['@/views/cms/news/details'], resolve),
        name: 'newDetails',
        meta: {title: '街市消息詳情', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/product/update',
    component: Layout,
    children: [
      {
        path: `/shop/product/update`,
        component: (resolve) => require(['@/views/shop/product/update'], resolve),
        name: 'updateProduct',
        meta: {title: '编辑商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/product/combin/update',
    component: Layout,
    children: [
      {
        path: `/shop/product/combin/update`,
        component: (resolve) => require(['@/views/shop/product/combin/update'], resolve),
        name: 'updateProductCombin',
        meta: {title: '编辑商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/product/addProductCombin',
    component: Layout,
    children: [
      {
        path: `/shop/product/addProductCombin`,
        component: (resolve) => require(['@/views/shop/product/combin/ProductDetail'], resolve),
        name: 'addProductCombin',
        meta: {title: '添加套装', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/product/combinRemovable/update',
    component: Layout,
    children: [
      {
        path: `/shop/product/combinRemovable/update`,
        component: (resolve) => require(['@/views/shop/product/combinRemovable/update'], resolve),
        name: 'updateProductCombinRemovable',
        meta: {title: '编辑商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/product/addProductCombinRemovable',
    component: Layout,
    children: [
      {
        path: `/shop/product/addProductCombinRemovable`,
        component: (resolve) => require(['@/views/shop/product/combinRemovable/ProductDetail'], resolve),
        name: 'addProductCombinRemovable',
        meta: {title: '添加复合商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },

  {
    path: '/cms/cms/morePageMaintain/contentCommon',
    component: Layout,
    children: [
      {
        path: `/cms/cms/morePageMaintain/contentCommon`,
        component: (resolve) => require(['@/views/cms/morePageMaintain/contentCommon'], resolve),
        name: 'ContentCommon',
        meta: {title: '', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/cms/cms/morePageMaintain/contentCommonDetail',
    component: Layout,
    children: [
      {
        path: `/cms/cms/morePageMaintain/contentCommonDetail`,
        component: (resolve) => require(['@/views/cms/morePageMaintain/contentCommonDetail'], resolve),
        name: 'ContentCommonDetail',
        meta: {title: '', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/order/orderDetail',
    component: Layout,
    children: [
      {
        path: `/shop/order/orderDetail`,
        component: (resolve) => require(['@/views/shop/order/orderDetail'], resolve),
        name: 'OrderDetail',
        meta: {
          title: '查看订单',
          icon: 'dashboard'
        },
        hidden: true
      }
    ]
  },
  {
    path: '/shop/brand/details',
    component: Layout,
    children: [
      {
        path: `/shop/brand/details/:id`,
        component: (resolve) => require(['@/views/shop/brand/details'], resolve),
        name: 'brandDetails',
        meta: {title: '品牌详情', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/attribute/details',
    component: Layout,
    children: [
      {
        path: `/shop/attribute/details`,
        component: (resolve) => require(['@/views/shop/attribute/index'], resolve),
        name: 'attributeDetails',
        meta: {title: '属性列表', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/parameter/details',
    component: Layout,
    children: [
      {
        path: `/shop/attribute/details`,
        component: (resolve) => require(['@/views/shop/attribute/index'], resolve),
        name: 'parameterDetails',
        meta: {title: '参数列表', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/system/config/details',
    component: Layout,
    children: [
      {
        path: `/system/config/details/:id`,
        component: (resolve => require(['@/views/system/config/details'], resolve)),
        name: 'configDetails',
        meta: {title: '参数详情', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/order/deliver/deliveryDetail',
    component: Layout,
    children: [
      {
        path: `/shop/order/deliver/orderDetail`,
        component: (resolve) => require(['@/views/shop/order/deliver/orderDetail'], resolve),
        name: 'DomesticWarehouseDeliveryOrderDetail',
        meta: {title: '查看订单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/order/deliverOrderList',
    component: Layout,
    children: [
      {
        path: `/shop/order/deliverOrderList`,
        component: (resolve) => require(['@/views/shop/order/deliverOrderList'], resolve),
        name: 'shop/order/deliverOrderList',
        meta: {title: '订单发货', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/order/apply/applyOrderDetail',
    component: Layout,
    children: [
      {
        path: `/shop/order/apply/applyOrderDetail`,
        component: (resolve) => require(['@/views/shop/order/apply/applyOrderDetail'], resolve),
        name: 'RefundApplyOrderDetail',
        meta: {title: '退货申请详情', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/coupon/details',
    component: Layout,
    children: [
      {
        path: `/shop/coupon/details/:id`,
        component: (resolve) => require(['@/views/shop/coupon/details'], resolve),
        name: 'shop/coupon/details',
        meta: {title: '优惠券详情', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/secondkillActivity/secondkillActivityTime',
    component: Layout,
    children: [
      {
        path: `/secondkillActivity/secondkillActivityTime/:id`,
        component: (resolve) => require(['@/views/shop/secondkillActivity/secondkillActivityTime'], resolve),
        name: 'secondkillActivityTime',
        meta: {title: '时间列表', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/secondkillActivity/secondkillActivityTimeProduct',
    component: Layout,
    children: [
      {
        path: `/secondkillActivity/secondkillActivityTimeProduct/:id`,
        component: (resolve) => require(['@/views/shop/secondkillActivity/secondkillActivityTimeProduct'], resolve),
        name: 'secondkillActivityTimeProduct',
        meta: {title: '商品列表', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/secondkillActivity/secondkillActivityTimeAddProduct',
    component: Layout,
    children: [
      {
        path: `/secondkillActivity/secondkillActivityTimeAddProduct/:id`,
        component: (resolve) => require(['@/views/shop/secondkillActivity/secondkillActivityTimeAddProduct'], resolve),
        name: 'secondkillActivityTimeAddProduct',
        meta: {title: '添加商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/secondkillActivity/secondkillActivityTimeSearchProduct',
    component: Layout,
    children: [
      {
        path: `/secondkillActivity/secondkillActivityTimeSearchProduct/:id`,
        component: (resolve) => require(['@/views/shop/secondkillActivity/secondkillActivityTimeSearchProduct'], resolve),
        name: 'secondkillActivityTimeSearchProduct',
        meta: {title: '查看商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/secondkillActivity/secondkillActivityTimeEditProduct',
    component: Layout,
    children: [
      {
        path: `/secondkillActivity/secondkillActivityTimeEditProduct/:id`,
        component: (resolve) => require(['@/views/shop/secondkillActivity/secondkillActivityTimeEditProduct'], resolve),
        name: 'secondkillActivityTimeEditProduct',
        meta: {title: '编辑商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/activity/activityProduct',
    component: Layout,
    children: [
      {
        path: `/activity/activityProduct/:id`,
        component: (resolve) => require(['@/views/shop/activity/activityProduct'], resolve),
        name: 'activityProduct',
        meta: {title: '商品列表', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/activity/activityAddProduct',
    component: Layout,
    children: [
      {
        path: `/activity/activityAddProduct/:id`,
        component: (resolve) => require(['@/views/shop/activity/activityAddProduct'], resolve),
        name: 'activityTimeAddProduct',
        meta: {title: '添加商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/activity/activitySearchProduct',
    component: Layout,
    children: [
      {
        path: `/activity/activitySearchProduct/:id`,
        component: (resolve) => require(['@/views/shop/activity/activitySearchProduct'], resolve),
        name: 'activitySearchProduct',
        meta: {title: '查看商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/activity/activityEditProduct',
    component: Layout,
    children: [
      {
        path: `/activity/activityEditProduct/:id`,
        component: (resolve) => require(['@/views/shop/activity/activityEditProduct'], resolve),
        name: 'activityEditProduct',
        meta: {title: '编辑商品', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/member/details',
    component: Layout,
    children: [
      {
        path: `/member/details/:id`,
        component: (resolve) => require(['@/views/shop/member/details'], resolve),
        name: 'memberDetails',
        meta: {title: '会员详细', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/member/order',
    component: Layout,
    children: [
      {
        path: `/member/order/:id`,
        component: (resolve) => require(['@/views/shop/member/order'], resolve),
        name: 'MemberOrder',
        meta: {title: '会员订单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/transport/template',
    component: Layout,
    children: [
      {
        path: '/transport/template/:id',
        component: (resolve) => require(['@/views/shop/template/transport-add-or-update'], resolve),
        name: 'TransportTemplate',
        meta: {title: '运费模板', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/order/rateTemplate/rate',
    component: Layout,
    children: [
      {
        path: '/order/rateTemplate/rate/:id',
        component: (resolve) => require(['@/views/shop/rateTemplate/rate'], resolve),
        name: 'rate',
        meta: {title: '税率模板', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/integration/history',
    component: Layout,
    children: [
      {
        path: '/shop/integration/history/:id',
        component: (resolve) => require(['../views/shop/integration/history/index'], resolve),
        name: 'integrationHistory',
        meta: {title: '会员积分明细', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/searchCategory/attribute/index',
    component: Layout,
    children: [
      {
        path: '/shop/searchCategory/attribute/index/:id',
        component: (resolve) => require(['../views/shop/searchCategory/attribute/index'], resolve),
        name: 'searchCategoryAttribute',
        meta: {title: '查询分类属性', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/distributor/member/:distributorCode',
    component: Layout,
    children: [
      {
        path: '/shop/distributor/member/:distributorCode',
        component: (resolve) => require(['../views/shop/distributor/member'], resolve),
        name: 'distributorMember',
        meta: {title: '推荐会员', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/distributor/order/:id',
    component: Layout,
    children: [
      {
        path: '/shop/distributor/order/:id',
        component: (resolve) => require(['../views/shop/distributor/order'], resolve),
        name: 'distributorOrder',
        meta: {title: '分销商订单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  //盘点跳转
  {
    path: '/erp/check/details',
    component: Layout,
    children: [
      {
        path: '/erp/check/details/',
        component: (resolve) => require(['../views/erp/check/details'], resolve),
        name: 'checkDetails',
        meta: {title: '盘点单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  //盘点跳转
  {
    path: '/erp/check/index',
    component: Layout,
    children: [
      {
        path: '/erp/check/index/',
        component: (resolve) => require(['../views/erp/check/index'], resolve),
        name: 'CheckIndex',
        meta: {title: '盘点单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  /**
   * 供应商月结报表【详情】跳转
   */
  {
    path: '/erp/supplierMonthlySettle/details',
    component: Layout,
    children: [
      {
        path: '/erp/supplierMonthlySettle/details/',
        component: (resolve) => require(['@/views/erp/supplierMonthlySettle/details'], resolve),
        name: 'SupplierMonthlySettleDetails',
        meta: {title: '清算详情', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  /**
   * 供应商月结报表【index】
   */
  {
    path: '/supplier/supplierMonthlySettle',
    component: Layout,
    children: [
      {
        path: '/supplier/supplierMonthlySettle',
        component: (resolve) => require(['@/views/erp/supplierMonthlySettle/index'], resolve),
        name: 'SupplierMonthlySettle',
        meta: {
          title: '供应商月结报表',
          icon: 'dashboard',
          isUseCache: false,
        },
        hidden: true
      }
    ]
  },
  //组装单
  {
    path: '/erp/constitute/details',
    component: Layout,
    children: [
      {
        path: '/erp/constitute/details/',
        component: (resolve) => require(['../views/erp/constitute/details'], resolve),
        name: 'constituteDetails',
        meta: {title: '组装单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  //返回组装单
  {
    path: '/erp/constitute/index',
    component: Layout,
    children: [
      {
        path: '/erp/constitute/index',
        component: (resolve) => require(['../views/erp/constitute/index'], resolve),
        name: 'constituteIndex',
        meta: {title: '组装单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  //拆装单
  {
    path: '/erp/dismounting/details',
    component: Layout,
    children: [
      {
        path: '/erp/dismounting/details/',
        component: (resolve) => require(['../views/erp/dismounting/details'], resolve),
        name: 'dismountingDetails',
        meta: {title: '拆装单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  //返回组装单
  {
    path: '/erp/dismounting/index',
    component: Layout,
    children: [
      {
        path: '/erp/dismounting/index',
        component: (resolve) => require(['../views/erp/dismounting/index'], resolve),
        name: 'dismounting',
        meta: {title: '拆装单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  {
    path: '/shop/order/takeDelivery/recordDetail',
    component: Layout,
    children: [
      {
        path: `/shop/order/takeDelivery/recordDetail`,
        component: (resolve) => require(['@/views/shop/order/takeDelivery/recordDetail'], resolve),
        name: '/shop/order/takeDelivery/recordDetail',
        meta: {title: '查看提货单', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  // 会员管理 index
  {
    path: '/member/member',
    component: Layout,
    children: [
      {
        path: `/member/member`,
        component: (resolve) => require(['@/views/shop/member/index'], resolve),
        name: 'MemberIndex',
        meta: {
          title: '会员管理',
          icon: 'dashboard',
          isUseCache: false,
          keepAlive: true
        },
        hidden: true
      }
    ]
  },
  // 会员积分 index
  {
    path: '/member/integration/member',
    component: Layout,
    children: [
      {
        path: `/member/integration/member`,
        component: (resolve) => require(['@/views/shop/integration/member/index'], resolve),
        name: 'MemberIntegrationIndex',
        meta: {
          title: '会员积分',
          icon: 'dashboard',
          isUseCache: false,
          keepAlive: true
        },
        hidden: true
      }
    ]
  },
  // 参数设置 index
  {
    path: '/system/config',
    component: Layout,
    children: [
      {
        path: `/system/config`,
        component: (resolve) => require(['@/views/system/config/index'], resolve),
        name: 'Config',
        meta: {
          title: '参数设置',
          icon: 'dashboard',
          isUseCache: false,
          keepAlive: true
        },
        hidden: true
      }
    ]
  },
  // 字典管理 index
  {
    path: '/system/dict',
    component: Layout,
    children: [
      {
        path: `/system/dict`,
        component: (resolve) => require(['@/views/system/dict/index'], resolve),
        name: 'Dict',
        meta: {
          title: '字典管理',
          icon: 'dashboard',
          isUseCache: false,
          keepAlive: true
        },
        hidden: true
      }
    ]
  },
  // 商戶配置 index
  {
    path: '/system/merchantConfig',
    component: Layout,
    children: [
      {
        path: `/system/merchantConfig`,
        component: (resolve) => require(['@/views/system/merchantConfig/index'], resolve),
        name: 'MerchantConfig',
        meta: {
          title: '商户配置',
          icon: 'dashboard',
          isUseCache: false,
          keepAlive: true
        },
        hidden: true
      }
    ]
  },
  // 操作日誌 index
  {
    path: '/system/log/operlog',
    component: Layout,
    children: [
      {
        path: `/system/log/operlog`,
        component: (resolve) => require(['@/views/monitor/operlog/index'], resolve),
        name: 'Operlog',
        meta: {
          title: '操作日誌',
          icon: 'dashboard',
          isUseCache: false
        },
        hidden: true
      }
    ]
  },
  // 登录日志 index
  {
    path: '/system/log/logininfor',
    component: Layout,
    children: [
      {
        path: `/system/log/logininfor`,
        component: (resolve) => require(['@/views/monitor/logininfor/index'], resolve),
        name: 'Logininfor',
        meta: {
          title: '登录日志',
          icon: 'dashboard',
          isUseCache: false
        },
        hidden: true
      }
    ]
  },
  //调价单
  {
    path: '/changeProductPrice',
    component: Layout,
    children: [
      {
        path: '/changeProductPrice',
        component: (resolve) => require(['@/views/shop/changeProductPrice/index'], resolve),
        name: 'ChangeProductPrice',
        meta: {title: '商品调价管理', icon: 'dashboard'},
        hidden: true
      }
    ]
  },
  //汇率管理
  {
    path: '/changeExchange',
    component: Layout,
    children: [
      {
        path: '/changeExchange',
        component: (resolve) => require(['@/views/shop/changeExchange/index'], resolve),
        name: 'ChangeExchange',
        meta: {title: '汇率管理', icon: 'dashboard',dynamic:true},
        hidden: true
      }
    ]
  },

  //基础汇率查询
  {
    path: '/baseExchangeRate',
    component: Layout,
    children: [
      {
        path: '',
        component: (resolve) => require(['@/views/shop/baseExchangeRate/index'], resolve),
        name: 'BaseExchangeRate',
        meta: {title: '基础汇率', icon: 'dashboard',dynamic:true},
        hidden: true
      }
    ]
  },

  // 商户登录
  {
    path: '/login/:domainName',
    component: (resolve) => require(['@/views/login'], resolve),
    name: 'MerchantLogin',
    hidden: true
  },
   {
    path: '/:domainName/login',
    component: (resolve) => require(['@/views/login'], resolve),
    name: 'MerchantLogin2',
    hidden: true
  },

];


export default new Router({
  mode: 'hash', // 去掉url中的#
  base: process.env.VUE_APP_BASE_API + '/',
  scrollBehavior: () => ({y: 0}),
  routes: constantRoutes
})
