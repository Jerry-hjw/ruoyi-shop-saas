<!-- @author ruoyi 20201128 支持三级以上菜单缓存 -->
<template>
  <section class="app-main">
    <transition name="fade-transform" mode="out-in">
      <keep-alive :max="20" :exclude="notCacheName">
        <router-view :key="key"/>
      </keep-alive>
    </transition>
  </section>
</template>

<script>
import Global from "@/layout/components/global.js";

export default {
  name: 'AppMain',
  computed: {
    notCacheName() {
      let visitedViews = this.$store.state.tagsView.visitedViews;
      // 将不缓存的 vue name 加到下面的array
      let noCacheViews = [

        // 系统 ---------------------------------------------
        'User',                             // 用户管理
        'Role',                             // 角色管理
        'Menu',                             // 菜单管理
        // 'Dict',                             // 字典管理
        'ConfigType',                       // 参数类型设置
        // 'Config',                           // 参数设置
        // 'Operlog',                           // 操作日志
        // 'Logininfor',                           // 登录日志
        // 系统 ---------------------------------------------

        'OrderDetail',
        'DomesticWarehouseDeliveryOrderDetail',
        'RefundApplyOrderDetail',
        'RecordDetail',
        'updateProduct',
        'addProductCombin',
        'addProduct',
        'ProductStockWarn',                 // 警戒库存 index
        'WarehouseInventoryHistoryIndex',   // 库存流水 index
        'InventoryWarehouseTypeIndex',      // 总库存 index
        'InventoryIndex',                   // 库存 index
        'AdjustIndex',                      // 调节单 index
        'TransferIndex',                    // 调拨单 index
        'StockOutIndex',                    // 出仓 index
        'StockInIndex',                     // 进仓 index
        'WarehouseIndex',                   // 仓库设定 index
        'UnitIndex',                        // 计量单位 index
        'AccountChangeHistoryIndex',        // 账户流水 index
        'AccountIndex',                     // 账户管理 index
        'JobIndex',                         // 定时任务 index
        'Server',                           // 服务监控
        'AdvertisementIndex',               // 广告列表 index
        'RecommendIndex',                   // 为你推荐 index
        'HotSaleRecommendIndex',            // 热销推荐 index
        'OrderSetting',                     // 订单设置
        'OrderReturnReasonIndex',           // 退货原因设置 index
        'DistributorIndex',                 // 分销商管理 index
        'WithdrawRecordIndex',              // 提现管理 index
        'SurveyIndex',                      // 分销概况
        'CategoryIndex',                    // 商品分类 index
        'CommentIndex',                     // 商品评论 index
        'ArticleIndex',                     // 文章管理 Index
        'CmsCategoryIndex',                 // 文章分类 index
        'FriendLinkIndex',                  // 相关网站 index
        'PrivacyPolicy',                    // 隐私政策
        'UsageRules',                       // 用户协议
        'DistributorRules',                 // 分销商条款
        'ContactUs',                        // 关于酒微仓
        'TransportTemplate',                // 新增/修改运费模板
        'ContentCommon',                    // 协议通用模板
        'ContentCommonDetail',              // 协议通用模板
        'ActivityProduct',                  // 精选活动商品列表
        'SecondkillProduct',                // 秒杀商品列表
        'WarehouseProducts',                // 商品Rfid列表
        'Supplier',                         // 供应商列表
        'SupplierAccount',                  // 供应商账户列表
        'SupplierAccountChangeHistory',     // 供应商账户流水列表
        'SupplierMonthlySettleDetails',     // 供应商月结清算详情
        'purchaseOrder',                    // 采购单
        'Winery',                           // 生产酒庄编码
        'Disassemble',                      // 复合商品拆装
        'CheckDetails',
        'addProductCombinRemovable',                        //添加复合商品
        'updateProductCombinRemovable',                        //添加复合商品
        'AllianceRebate',                   // 加盟商月结返利
        'Franchisee',                       // 加盟商
        'AllianceRebateMonthlySettle',      // 加盟商月结报表
        'RebateMonthlySettleTotal',         // 加盟商月结（总）
        'DistributorPromotion',             // 分销商促销
        'OfflineDailySettle',               // 线下及到店日结
        'DailySettle',                      // 商城日结
        'MonthlySettle',                    // 商城月结
        'ChangeProductPrice',               // 调价单
        'History',                          // 调价单历史
        'ProductSaleDetail',
        'ProductAttrDetail',
        'exchangeApply',                    //换汇管理
        'capitalPool',                      //资金管理
        'CapitalDw',                        //存款管理
        'CapitalDwOutlay',                  //提现管理
        'CapitalTransfer',                  //转账管理
        'CapitalLog',                       //资金流水
      ];
      Object.keys(visitedViews).some((index) => {
        if (visitedViews[index].meta.noCache) {
          noCacheViews.push(visitedViews[index].name);
        }
      });
      return noCacheViews;
    },
    key() {
      return this.$route.path;
    },
  },
  mounted() {
    // 关闭标签触发
    Global.$on("removeCache", (name, view) => {
      this.removeCache(name, view);
    });
  },
  methods: {
    // 获取有keep-alive子节点的Vnode
    getVnode() {
      // 判断子集非空
      if (this.$children.length == 0) return false;
      let vnode;
      for (let item of this.$children) {
        // 如果data中有key则代表找到了keep-alive下面的子集，这个key就是router-view上的key
        if (item.$vnode.data.key) {
          vnode = item.$vnode;
          break;
        }
      }
      return vnode ? vnode : false;
    },
    // 移除keep-alive缓存
    removeCache(name, view = {}) {
      let vnode = this.getVnode();
      if (!vnode) return false;
      let componentInstance = vnode.parent.componentInstance;
      // 这个key是用来获取前缀用来后面正则匹配用的
      let keyStart = vnode.key.split("/")[0];
      let thisKey = `${keyStart}${view.fullPath}`;
      let regKey = `${keyStart}${view.path}`;

      this[name]({componentInstance, thisKey, regKey});
    },
    // 移除其他
    closeOthersTags({componentInstance, thisKey}) {
      Object.keys(componentInstance.cache).forEach((key, index) => {
        if (key != thisKey) {
          // 销毁实例(这里存在多个key指向一个缓存的情况可能前面一个已经清除掉了所有要加判断)
          if (componentInstance.cache[key]) {
            componentInstance.cache[key].componentInstance.$destroy();
          }
          // 删除缓存
          delete componentInstance.cache[key];
          // 移除key中对应的key
          componentInstance.keys.splice(index, 1);
        }
      });
    },
    // 移除所有缓存
    closeAllTags({componentInstance}) {
      // 销毁实例
      Object.keys(componentInstance.cache).forEach((key) => {
        if (componentInstance.cache[key]) {
          componentInstance.cache[key].componentInstance.$destroy();
        }
      });
      // 删除缓存
      componentInstance.cache = {};
      // 移除key中对应的key
      componentInstance.keys = [];
    },
    // 移除单个缓存
    closeSelectedTag({componentInstance, regKey}) {
      let reg = new RegExp(`^${regKey}`);
      Object.keys(componentInstance.cache).forEach((key, i) => {
        if (reg.test(key)) {
          // 销毁实例
          if (componentInstance.cache[key]) {
            componentInstance.cache[key].componentInstance.$destroy();
          }
          // 删除缓存
          delete componentInstance.cache[key];
          // 移除key中对应的key
          componentInstance.keys.splice(i, 1);
        }
      });
    },
    // 刷新单个缓存
    refreshSelectedTag({componentInstance, thisKey}) {
      Object.keys(componentInstance.cache).forEach((key, index) => {
        if (null != thisKey && key.replace("/redirect", "") == thisKey) {
          // 1 销毁实例(这里存在多个key指向一个缓存的情况可能前面一个已经清除掉了所有要加判断)
          if (componentInstance.cache[key]) {
            componentInstance.cache[key].componentInstance.$destroy();
          }
          // 2 删除缓存
          delete componentInstance.cache[key];
          // 3 移除key中对应的key
          componentInstance.keys.splice(index, 1);
        }
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.app-main {
  /* 50= navbar  50  */
  min-height: calc(100vh - 50px);
  width: 100%;
  position: relative;
  overflow: hidden;
}

.fixed-header + .app-main {
  padding-top: 50px;
}

.hasTagsView {
  .app-main {
    /* 84 = navbar + tags-view = 50 + 34 */
    min-height: calc(100vh - 84px);
  }

  .fixed-header + .app-main {
    padding-top: 84px;
  }
}
</style>

<style lang="scss">
// fix css style bug in open el-dialog
.el-popup-parent--hidden {
  .fixed-header {
    padding-right: 15px;
  }
}
</style>
