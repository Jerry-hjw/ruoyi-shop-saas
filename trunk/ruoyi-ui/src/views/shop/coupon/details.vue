<template>
  <div class="app-container">
    <div class="table-layout">
      <el-row>
        <el-col :span="4" class="table-cell-title">名称</el-col>
        <el-col :span="4" class="table-cell-title">优惠券类型</el-col>
        <el-col :span="4" class="table-cell-title">可使用商品</el-col>
        <el-col :span="4" class="table-cell-title">使用门槛</el-col>
        <el-col :span="4" class="table-cell-title">面值</el-col>
        <el-col :span="4" class="table-cell-title">状态</el-col>
      </el-row>
      <el-row>
        <el-col :span="4" class="table-cell">
          <el-popover
            placement="top-start"
            title="名称"
            width="200"
            trigger="hover"
            :content="couponData.name">
            <span slot="reference">{{couponData.name | formatLongText}}</span>
          </el-popover>
        </el-col>
        <el-col :span="4" class="table-cell">{{ couponData.type | formatType(that) }}</el-col>
        <el-col :span="4" class="table-cell">{{ couponData.useType | formatUseType(that) }}</el-col>
        <el-col :span="4" class="table-cell">{{ getUseMessage(couponData) }}</el-col>
        <el-col :span="4" class="table-cell">{{ couponData.amount + (couponData.discountType === 0 ? getShopCurrencyName() : '折') }}</el-col>
        <el-col :span="4" class="table-cell">{{ parseTime(couponData.endTime, '{y}-{m}-{d} {h}:{i}:{s}') | formatStatus }}</el-col>
      </el-row>
      <el-row>
        <el-col :span="4" class="table-cell-title">有效期</el-col>
        <el-col :span="4" class="table-cell-title">总发行量</el-col>
        <el-col :span="4" class="table-cell-title">已领取</el-col>
        <el-col :span="4" class="table-cell-title">待领取</el-col>
        <el-col :span="4" class="table-cell-title">已使用</el-col>
        <el-col :span="4" class="table-cell-title">未使用</el-col>
      </el-row>
      <el-row>
        <el-col :span="4" class="table-cell" style="font-size: 13px">
          {{ parseTime(couponData.startTime, '{y}-{m}-{d}') }} 至 {{ parseTime(couponData.endTime, '{y}-{m}-{d}') }}
        </el-col>
        <el-col :span="4" class="table-cell">{{ couponData.publishCount }}</el-col>
        <el-col :span="4" class="table-cell">{{ couponData.receiveCount }}</el-col>
        <el-col :span="4" class="table-cell">{{ couponData.publishCount - couponData.receiveCount }}</el-col>
        <el-col :span="4" class="table-cell">{{ couponData.useCount }}</el-col>
        <el-col :span="4" class="table-cell">{{ couponData.publishCount - couponData.useCount }}</el-col>
      </el-row>
    </div>
    <el-card class="filter-container" shadow="never">
      <div>
        <span><i class="el-icon-search"/> 筛选搜索</span>
      </div>
      <div style="margin-top: 15px">
        <coupon-history-list :couponData="couponData" v-if="couponData.id !== null" :coupon-id="$route.params.id"/>
      </div>
    </el-card>
  </div>
</template>

<script>
  import {getCouponDetailsData} from "@/api/shop/coupon";
  import CouponHistoryList from './components/couponHistoryList'

  export default {
    name: "CouponDetails",
    components: {
      CouponHistoryList
    },
    data() {
      return {
        that: this,
        enums: {
          typeOptions: [],
          useTypeOptions: [],
        },
        couponData: {},

        couponHistoryList: {},
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          useStatus: null,
          orderSn: null,
          couponId: null
        }
      };
    },
    filters: {
      formatLongText(value) {
        if (value === undefined || value === null || value === '') {
          return '暂无';
        } else if (value.length > 10) {
          return value.substr(0, 10) + '...';
        } else {
          return value;
        }
      },
      formatType(type, that) {
        if (type !== undefined) {
          for (let i = 0; i < that.enums.typeOptions.length; i++) {
            if (type === parseInt(that.enums.typeOptions[i].dictValue)) {
              return that.enums.typeOptions[i].dictLabel;
            }
          }
          return '';
        }
      },
      formatUseType(useType, that) {
        if (useType !== undefined) {
          for (let i = 0; i < that.enums.useTypeOptions.length; i++) {
            if (useType === parseInt(that.enums.useTypeOptions[i].dictValue)) {
              return that.enums.useTypeOptions[i].dictLabel;
            }
          }
          return '';
        }
      },
      formatStatus(endTime) {
        if (!endTime) return;
        
        const dateStringArray = endTime.split(' ')

        const yearMonthDayArray = dateStringArray[0].split('-')
        const hourMinuteSecondArray = dateStringArray[1].split(':')

        const year = Number(yearMonthDayArray[0])
        const month = Number(yearMonthDayArray[1]) - 1
        const day = Number(yearMonthDayArray[2])

        const hour = Number(hourMinuteSecondArray[0])
        const minute = Number(hourMinuteSecondArray[1])
        const second = Number(hourMinuteSecondArray[2])

        const endDate = new Date(year, month, day, hour, minute, second)
        if (endDate.getTime() > new Date().getTime()) {
          return '未过期'
        } else {
          return '已过期';
        }
      }
    },
    beforeRouteLeave(to, from, next) {
      if (to.name === 'Coupon') {
        to.meta.isUseCache = true;
      }
      next();
    },
    created() {
      this.openLoading();

      this.getDicts("coupon_type").then(response => {
        this.enums.typeOptions = response.data;
      });
      this.getDicts("coupon_use_type").then(response => {
        this.enums.useTypeOptions = response.data;
      });

      this.queryParams.couponId = this.$route.params.id;
      this.getCouponDetailsData();
    },
    methods: {
      getUseMessage(obj) {
        let discountTypeMessage;
        if (obj.discountType === 0) { // 固定面值满减
          discountTypeMessage = this.getShopCurrencyName()
        } else if (obj.discountType === 1) { // 满件折
          discountTypeMessage = '件'
        } else { // 满额折
          discountTypeMessage = this.getShopCurrencyName()
        }
        return '满' + obj.minPoint + discountTypeMessage + '可用';
      },

      /** 查询服务器信息 */
      getCouponDetailsData() {
        getCouponDetailsData(this.queryParams.couponId).then(response => {
          this.couponData = response.data;
          this.loading.close();
        });
      },
      // 打开加载层
      openLoading() {
        this.loading = this.$loading({
          lock: true,
          text: "拼命读取中",
          spinner: "el-icon-loading",
          background: "rgba(0, 0, 0, 0.7)"
        });
      },
      // 使用类型：0->全场通用；1->指定分类；2->指定商品字典翻译
      useTypeFormat(row, column) {
        return this.selectDictLabel(this.useTypeOptions, row.useType);
      },
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm("queryForm");
        this.handleQuery();
      },
      getShopCurrencyName() {
        if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
          return process.env.VUE_APP_BASE_CURRENCY;
        } else {
          return "元"
        }
      }
    }
  };
</script>
<style scoped>
  .filter-container {
    margin-top: 20px;
  }

  .table-layout {
    margin-top: 20px;
    border-left: 1px solid #DCDFE6;
    border-top: 1px solid #DCDFE6;
  }

  .table-cell {
    height: 60px;
    line-height: 40px;
    border-right: 1px solid #DCDFE6;
    border-bottom: 1px solid #DCDFE6;
    padding: 10px;
    font-size: 14px;
    color: #606266;
    text-align: center;
    overflow: hidden;
  }

  .table-cell-title {
    border-right: 1px solid #DCDFE6;
    border-bottom: 1px solid #DCDFE6;
    padding: 10px;
    background: #F2F6FC;
    text-align: center;
    font-size: 14px;
    color: #303133;
  }

  .app-container {
    width: 80%;
    margin: 20px auto;
  }
</style>
