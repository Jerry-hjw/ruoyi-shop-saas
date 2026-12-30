import Vue from 'vue'
import Index from '@/components/index'
import Router from 'vue-router'
import {getAppEnv} from '../api/api'

Vue.use(Router)

export default new Router({
  mode: "hash",
  base: getAppEnv(),
  routes: [
    {
        path: "/index",
        redirect:"/"
    },
    {
      path: '/',
      name: 'index',
      component: () => import("@/components/index"),
      // meta: {
      //   isUseCache: false,  // 是否使用缓存
      //   keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      // }
    },
    {
      path: '/personal',
      name: 'personal',
      component: () => import("@/components/personal")
    },
    {
      path: '/forget',
      name: 'forget',
      component: () => import("@/components/forget")
    },
    {
      path: '/updateTakeDeliveryPassword',
      name: 'UpdateTakeDeliveryPassword',
      component: () => import("@/components/updateTakeDeliveryPassword")
    },
    {
      path: '/signUp',
      name: 'signUp',
      component: () => import("@/components/signUp")
    },
    {
      path: '/login',
      name: 'login',
      component: () => import("@/components/login")
    },
    {
      path: '/cart',
      name: 'cart',
      component: () => import("@/components/cart")
    },
    {
      path: '/classification',
      name: 'classification',
      component: () => import("@/components/classification"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/brand/:id',
      name: 'brand',
      component: () => import("@/components/brand"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/productDetails/:warehouseType/:id',
      name: 'productDetails',
      component: () => import("@/components/productDetails"),
      // meta: {
      //   isUseCache: false,  // 是否使用缓存
      //   keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      // }
    },
    {
      path: '/productDetailsActivity/:id',
      name: 'productDetailsActivity',
      component: () => import("@/components/productDetailsActivity"),
      // meta: {
      //   isUseCache: false,  // 是否使用缓存
      //   keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      // }
    },
    {
      path: '/productDetailsSeckill/:id',
      name: 'productDetailsSeckill',
      component: () => import("@/components/productDetailsSeckill"),
      // meta: {
      //   isUseCache: false,  // 是否使用缓存
      //   keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      // }
    },
    {
      path: '/placeOrder',
      name: 'placeOrder',
      component: () => import("@/components/placeOrder")
    },
    {
      path: '/orderDetail/:id',
      name: 'orderDetail',
      component: () => import("@/components/orderDetail")
    },
    {
      path: '/refundOrderDetail/:id',
      name: 'refundOrderDetail',
      component: () => import("@/components/refundOrderDetail")
    },
    {
      path: '/orderFollow/:id',
      name: 'orderFollow',
      component: () => import("@/components/orderFollow")
    },
    {
      path: '/pay',
      name: 'pay',
      component: () => import("@/components/pay")
    },
    {
      path: '/paySuccess',
      name: 'paySuccess',
      component: () => import("@/components/paySuccess")
    },
    {
      path: '/applyWait',
      name: 'applyWait',
      component: () => import("@/components/applyWait")
    },
    {
      path: '/distributeManagement',
      name: 'DistributeManagement',
      component: () => import("@/components/distributeManagement")
    },
    {
      path: '/payFail',
      name: 'payFail',
      component: () => import("@/components/payFail")
    },
    {
      path: '/warehouse',
      name: 'warehouse',
      component: () => import("@/components/warehouse"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/snapUp',
      name: 'snapUp',
      component: () => import("@/components/snapUp")
    },
    {
      path: '/address',
      name: 'address',
      component: () => import("@/components/address")
    },
    {
      path: '/addressPay',
      name: 'addressPay',
      component: () => import("@/components/addressPay")
    },
    {
      path: '/addressEdit',
      name: 'addressEdit',
      component: () => import("@/components/addressEdit")
    },
    {
      path: '/addressOrderEdit',
      name: 'addressOrderEdit',
      component: () => import("@/components/addressOrderEdit")
    },
    {
      path: '/setting',
      name: 'setting',
      component: () => import("@/components/setting")
    },
    {
      path: '/accountsAndSecurity',
      name: 'accountsAndSecurity',
      component: () => import("@/components/accountsAndSecurity")
    },
    {
      path: '/verified',
      name: 'verified',
      component: () => import("@/components/verified")
    },
    {
      path: '/verifiedPartEdit',
      name: 'verifiedPartEdit',
      component: () => import("@/components/verifiedPartEdit"),
    },
    {
      path: '/verifiedPay',
      name: 'verifiedPay',
      component: () => import("@/components/verifiedPay")
    },
    {
      path: '/verifiedUmf',
      name: 'verifiedUmf',
      component: () => import("@/components/verifiedUmf")
    },
    {
      path: '/verifiedEdit',
      name: 'verifiedEdit',
      component: () => import("@/components/verifiedEdit"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/verifiedChange',
      name: 'verifiedChange',
      component: () => import("@/components/verifiedChange")
    },
    {
      path: '/search',
      name: 'search',
      component: () => import("@/components/search")
    },
    {
      path: '/searchResult',
      name: 'searchResult',
      component: () => import("@/components/searchResult"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/ranking',
      name: 'ranking',
      component: () => import("@/components/ranking")
    },
    {
      path: '/commission',
      name: 'commission',
      component: () => import("@/components/commission")
    },
    {
      path: '/commissionQr',
      name: 'commissionQr',
      component: () => import("@/components/commissionQr")
    },
    {
      path: '/commissionBill',
      name: 'commissionBill',
      component: () => import("@/components/commissionBill")
    },
    {
      path: '/verifiedEdit',
      name: 'verifiedEdit',
      component: () => import("@/components/verifiedEdit"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/withdrawLists',
      name: 'withdrawLists',
      component: () => import("@/components/withdrawLists")
    },
    {
      path: '/personalInformation',
      name: 'personalInformation',
      component: () => import("@/components/personalInformation")
    },
    {
      path: '/commissionDetail',
      name: 'commissionDetail',
      component: () => import("@/components/commissionDetail")
    },
    {
      path: '/commissionLists',
      name: 'commissionLists',
      component: () => import("@/components/commissionLists")
    },
    {
      path: '/withdrawal',
      name: 'withdrawal',
      component: () => import("@/components/withdrawal")
    },
    {
      path: '/bankLists',
      name: 'bankLists',
      component: () => import("@/components/bankLists")
    },
    {
      path: '/choiceBank',
      name: 'choiceBank',
      component: () => import("@/components/choiceBank")
    },
    {
      path: '/backEdit',
      name: 'backEdit',
      component: () => import("@/components/backEdit")
    },
    {
      path: '/withdrawalBackEdit',
      name: 'withdrawalBackEdit',
      component: () => import("@/components/withdrawalBackEdit")
    },
    {
      path: '/disable',
      name: 'disable',
      component: () => import("@/components/disable")
    },
    {
      path: '/personalEdit',
      name: 'personalEdit',
      component: () => import("@/components/personalEdit")
    },
    {
      path: '/order',
      name: 'order',
      component: () => import("@/components/order")
    },
    {
      path: '/classifyDetail/:name/:id',
      name: 'classifyDetail',
      component: () => import("@/components/classifyDetail"),
      meta: {
        isUseCache: false,
        keepAlive: true
      }
    },
    {
      path: '/informationContent/:id',
      name: 'informationContent',
      component: () => import("@/components/informationContent")
    },
    {
      path: '/comment',
      name: 'comment',
      component: () => import("@/components/comment")
    },
    {
      path: '/coupon',
      name: 'coupon',
      component: () => import("@/components/coupon")
    },
    {
      path: '/integral',
      name: 'integral',
      component: () => import("@/components/integral")
    },
    {
      path: '/information',
      name: 'information',
      component: () => import("@/components/information"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/collection',
      name: 'collection',
      component: () => import("@/components/collection")
    },
    {
      path: '/activityDetails/:id',
      name: 'activityDetails',
      component: () => import("@/components/activityDetails")
    },
    {
      path: '/allBrand',
      name: 'allBrand',
      component: () => import("@/components/allBrand"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/allActivity',
      name: 'allActivity',
      component: () => import("@/components/allActivity")
    },
    {
      path: '/externalLink',
      name: 'externalLink',
      component: () => import("@/components/externalLink")
    },
    {
      path: '/protocol',
      name: 'protocol',
      component: () => import("@/components/protocol")
    },
    {
      path: '/changePassword',
      name: 'changePassword',
      component: () => import("@/components/changePassword")
    },
    {
      path: '/error',
      name: 'error',
      component: () => import("@/components/error")
    },
    {
      path: '/refundList',
      name: 'refundList',
      component: () => import("@/components/refundList")
    },
    {
      path: '/refund/:id',
      name: 'refund',
      component: () => import("@/components/refund")
    },
    {
      path: '/comment/:id',
      name: 'comment',
      component: () => import("@/components/comment")
    },
    {
      path: '/refundDetail/:id',
      name: 'refundDetail',
      component: () => import("@/components/refundDetail")
    },
    {
      path: '/express/:id',
      name: 'express',
      component: () => import("@/components/express")
    },
    {
      path: '/distributor',
      name: 'distributor',
      component: () => import("@/components/distributor"),
      meta: {
        isUseCache: false,  // 是否使用缓存
        keepAlive: true  // 通过此字段判断是否需要缓存当前组件
      }
    },
    {
      path: '/orderFollow',
      name: 'orderFollow',
      component: () => import("@/components/orderFollow")
    },
    {
      path: '/refundOrderDetail/:id/:refundId',
      name: 'refundOrderDetail',
      component: () => import("@/components/refundOrderDetail")
    },
    {
      path: '/UMFPay',
      name: 'UMFPay',
      component: () => import("@/components/UMFPay")
    },
    {
      path: '/UPOPPay',
      name: 'UPOPPay',
      component: () => import("@/components/UPOPPay")
    },
    {
      path: '/takeDelivery/:id',
      name: 'takeDelivery',
      component: () => import("@/components/takeDelivery")
    },
    {
      path: '/takeInvoice/:id',
      name: 'takeInvoice',
      component: () => import("@/components/takeInvoice")
    },
    {
      path: '/searchInvoice/:id',
      name: 'searchInvoice',
      component: () => import("@/components/searchInvoice")
    },
    {
      path: '/uploadRemittanceCertificate/:id',
      name: 'uploadRemittanceCertificate',
      component: () => import("@/components/uploadRemittanceCertificate")
    },
    {
      path: '/uploadRemittanceCertificate',
      name: 'uploadRemittanceCertificateType',
      component: () => import("@/components/uploadRemittanceCertificate")
    },
    {
      path: '/takeRecordList/:id',
      name: 'takeRecordList',
      component: () => import("@/components/takeRecordList")
    },
    {
      path: '/updateTakeRecord/:id',
      name: 'updateTakeRecord',
      component: () => import("@/components/updateTakeRecord")
    },
    {
      path: '/commentAll',
      name: 'commentAll',
      component: () => import("@/components/commentAll")
    },
    {
      path: '/refundFollow/:id',
      name: 'refundFollow',
      component: () => import("@/components/refundFollow")
    },
    {
      path: '/umfWechatPay',
      name: 'umfWechatPay',
      component: () => import("@/components/umfWechatPay")
    },
    {
      path: '/termsOfContent',
      name: 'termsOfContent',
      component: () => import("@/components/termsOfContent")
    },
    {
      path: '/modifyTakePasswordSelect',
      name: 'modifyTakePasswordSelect',
      component: () => import("@/components/modifyTakePasswordSelect")
    },
    {
      path: '/commissionBill',
      name: 'commissionBill',
      component: () => import("@/components/commissionBill")
    },

    {path: '*', component: Index}
  ]
})
