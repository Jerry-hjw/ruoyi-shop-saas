import Vue from 'vue'
import Router from 'vue-router'
import RouteView from "@/components/routeView";

Vue.use(Router)
const originalPush = Router.prototype.push
Router.prototype.push = function push(location) {
   return originalPush.call(this, location).catch(err => err)
}
/* Layout */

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
    path: '',
    redirect: '/index',
    hidden: true
  },
  {
    path: '/redirect/:path(.*)',
    component: (resolve) => require(['@/views/redirect'], resolve),
    hidden: true,
  },
  {
    name: "Login",
    path: "/login",
    component: (resolve) => require(['@/views/login'], resolve),
  },
  {
    name: "Register",
    path: "/register",
    component: (resolve) => require(['@/views/register'], resolve),
  },
  {
    name: "Forget",
    path: "/forget",
    component: (resolve) => require(['@/views/forget'], resolve),
  },
  {
    name: "Protocol",
    path: "/protocol",
    component: (resolve) => require(['@/views/protocol'], resolve),
  },
  {
    path: "/",
    component: RouteView,
    redirect: "/index",
    children: [
      {
        name: "Index",
        path: "/index",
        component: (resolve) => require(['@/views/index'], resolve),
      },
      {
        name: "Brand",
        path: "/brand/:id",
        component: (resolve) => require(['@/views/brand'], resolve),
      },
      {
        name: "SnapUp",
        path: "/snapUp",
        component: (resolve) => require(['@/views/snapUp'], resolve),
      },
      {
        name: "ActivityDetails",
        path: "/activityDetails/:id",
        component: (resolve) => require(['@/views/activityDetails'], resolve),
      },
      {
        name: "AllActivity",
        path: "/allActivity",
        component: (resolve) => require(['@/views/allActivity'], resolve),
      },
      {
        name: "Search",
        path: "/search",
        component: (resolve) => require(['@/views/search'], resolve),
      },
      {
        name: "Information",
        path: "/information/:categoryId",
        component: (resolve) => require(['@/views/information'], resolve),
      },
      {
        name: "InformationContent",
        path: "/informationContent/:id",
        component: (resolve) => require(['@/views/information'], resolve),
      },
      {
        name: "ShoppingProcess",
        path: "/shoppingProcess",
        component: (resolve) => require(['@/views/shoppingProcess'], resolve),
      },
      {
        name: "Pay",
        path: "/pay",
        component: (resolve) => require(['@/views/pay'], resolve),
      },
      {
        name: "Cart",
        path: "/cart",
        component: (resolve) => require(['@/views/cart'], resolve),
      },
      {
        name: "PlaceOrder",
        path: "/placeOrder",
        component: (resolve) => require(['@/views/placeOrder'], resolve),
      },
      {
        name: "ProductDetails",
        path: "/productDetails/:warehouseType/:id",
        component: (resolve) => require(['@/views/productDetails'], resolve),
      },
      {
        name: "ProductDetailsActivity",
        path: "/productDetailsActivity/:warehouseType/:id",
        component: (resolve) => require(['@/views/productDetails'], resolve),
      },
      {
        name: "ProductDetailsSeckill",
        path: "/productDetailsSeckill/:warehouseType/:id",
        component: (resolve) => require(['@/views/productDetails'], resolve),
      },
      {
        name: "AllBrand",
        path: "/allBrand",
        component: (resolve) => require(['@/views/allBrand'], resolve),
      },
      {
        name: "ExternalLink",
        path: "/externalLink",
        component: (resolve) => require(['@/views/externalLink'], resolve),
      },
      {
        name: "UPOPPay",
        path: "/UPOPPay",
        component: (resolve) => require(['@/views/UPOPPay'], resolve),
      },
      {
        name: "UMFPay",
        path: "/UMFPay",
        component: (resolve) => require(['@/views/UMFPay'], resolve),
      },
      {
        name: "PaySuccess",
        path: "/paySuccess",
        component: (resolve) => require(['@/views/paySuccess'], resolve),
      },
      {
        name: "PayFail",
        path: "/payFail",
        component: (resolve) => require(['@/views/payFail'], resolve),
      },
      {
        name: "UserOrder",
        path: "/user/order",
        component: (resolve) => require(['@/views/userOrder'], resolve),
      },
      {
        name: "UserOrderDetail",
        path: "/user/order/detail",
        component: (resolve) => require(['@/views/userOrderDetail'], resolve),
      },
      {
        name: "userRefundOrderDetail",
        path: "/user/order/refund/detail",
        component: (resolve) => require(['@/views/userRefundOrderDetail'], resolve),
      },
      {
        name: "UserCoupon",
        path: "/user/coupon",
        component: (resolve) => require(['@/views/userCoupon'], resolve),
      },
      {
        name: "UserPersonalInformation",
        path: "/user/personalInformation",
        component: (resolve) => require(['@/views/userPersonalInformation'], resolve),
      },
      {
        name: "UserVrified",
        path: "/user/verified",
        component: (resolve) => require(['@/views/userVrified'], resolve),
      },
      {
        name: "UserAddress",
        path: "/user/address",
        component: (resolve) => require(['@/views/userAddress'], resolve),
      },
      {
        name: "UserBankLists",
        path: "/user/bankLists",
        component: (resolve) => require(['@/views/userBankLists'], resolve),
      },
      {
        name: "UserCommission",
        path: "/user/commission",
        component: (resolve) => require(['@/views/userCommission'], resolve),
      },
      {
        name: "UserCommissionDetail",
        path: "/user/commissionDetail",
        component: (resolve) => require(['@/views/userCommissionDetail'], resolve),
      },
      {
        name: "UserWithdrawal",
        path: "/user/withdrawal",
        component: (resolve) => require(['@/views/userWithdrawal'], resolve),
      },
      {
        name: "UserRefundList",
        path: "/user/refundList",
        component: (resolve) => require(['@/views/userRefundList'], resolve),
      },
      {
        name: "UserIntegral",
        path: "/user/integral",
        component: (resolve) => require(['@/views/userIntegral'], resolve),
      },
      {
        name: "UserChangePassword",
        path: "/user/changePassword",
        component: (resolve) => require(['@/views/userChangePassword'], resolve),
      },
      {
        name: "UserDistributor",
        path: "/user/distributor",
        component: (resolve) => require(['@/views/userDistributor'], resolve),
      },
      {
        name: "UserApplyWait",
        path: "/user/applyWait",
        component: (resolve) => require(['@/views/userApplyWait'], resolve),
      },
      {
        name: "UserDisable",
        path: "/user/disable",
        component: (resolve) => require(['@/views/userDisable'], resolve),
      },
      {
        name: "UploadRemittanceCertificateType",
        path: "/user/uploadRemittanceCertificate",
        component: (resolve) => require(['@/views/uploadRemittanceCertificate'], resolve),
      },
      {
        name: "TakeDelivery",
        path: "/user/takeDelivery",
        component: (resolve) => require(['@/views/takeDelivery'], resolve),
      },
      {
        name: "TakeRecordList",
        path: "/user/takeRecordList",
        component: (resolve) => require(['@/views/takeRecordList'], resolve),
      },
      {
        name: "UpdateTakeRecord",
        path: "/user/updateTakeRecord",
        component: (resolve) => require(['@/views/updateTakeRecord'], resolve),
      },
      {
        name: "Refund",
        path: "/user/refund",
        component: (resolve) => require(['@/views/refund'], resolve),
      },
      {
        name: "UserCollection",
        path: "/user/collection",
        component: (resolve) => require(['@/views/userCollection'], resolve),
      },
      {
        name: "UpdateTakeDeliveryPassword",
        path: "/user/updateTakeDeliveryPassword",
        component: (resolve) => require(['@/views/updateTakeDeliveryPassword'], resolve),
      },
      {
        name: "Comment",
        path: "/user/comment",
        component: (resolve) => require(['@/views/userComment'], resolve),
      },
      {
        name: "OrderFollow",
        path: "user/orderFollow",
        component: (resolve) => require(['@/views/orderFollow'], resolve),
      },
      {
        name: "OrderFollow",
        path: "user/orderFollow",
        component: (resolve) => require(['@/views/orderFollow'], resolve),
      },
      {
        name: "TakeInvoice",
        path: "user/takeInvoice",
        component: (resolve) => require(['@/views/takeInvoice'], resolve),
      }
    ]
  },
];

export default new Router({
  mode: 'hash', // 去掉url中的#
  // base:window.location.host + '/shop/',
  base:'/shop/',
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})
