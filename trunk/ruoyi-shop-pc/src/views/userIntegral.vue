<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main integral">
        <h1 class="h1">我的积分</h1>
        <div class="integral_top">
          <p class="p1">
            {{ level }}
            <span class="span1">成长值 {{ historyIntegration }} 距离下一级还需 {{ needIntegration }}</span>
          </p>
          <p class="p1">
            可用积分
            <span class="span2">{{ currentIntegration }}</span>
          </p>
        </div>
        <h1 class="h2">
          会员特权 <i style="color: red;" class="el-icon-warning" @click="popUpPrivilegeDetails()" />
        </h1>
        <div class="integral_p">
          {{ getRightString(discountRate, returnTimes) }}
        </div>
        <h1 class="h2">
          积分明细
        </h1>
        <div v-if="integrationHistoryPullRefresh.totalList.length > 0" class="integral_main">
          <el-table
            :data="integrationHistoryPullRefresh.totalList"
            style="width: 100%"
          >
            <el-table-column
              prop="change_time"
              label="日期"
              align="center"
            />
            <el-table-column
              prop="message"
              label="详细说明"
              width="100"
            />
            <el-table-column
              prop="change_count"
              label="收入/支出"
              align="center"
            >
              <template slot-scope="scope">
                <span :class="getCREASE(scope.row.change_type) === 'DECREASE'?'red':'green'">
                  <template v-if="getCREASE(scope.row.change_type) === 'DECREASE'">-</template>
                  <template v-else>+</template>
                  {{ scope.row.change_count }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <el-empty v-else description="暂无积分" />
        <el-pagination
          v-show="total > pageSize"
          background
          layout="prev, pager, next"
          :current-page.sync="currentPage"
          :page-size="pageSize"
          :total="total"
          @current-change="onLoadIntegrationHistoryPullRefresh"
        />
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { getInteractionHistoryList } from '@/api/shop/integral'
import { toFixed } from '@/utils/common'
import { mapActions } from 'vuex'

export default {
  name: 'UserIntegral',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {
      tableData: [],
      currentIntegration: null,
      historyIntegration: null,
      level: '',
      levelNote: '',
      needIntegration: null,
      discountRate: null,
      returnTimes: null,
      integrationHistoryPullRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false
      },
      total: null,
      currentPage: 1,
      pageSize: 10
    }
  },
  computed: {
  },
  async mounted() {
    await this.onLoadIntegrationHistoryPullRefresh()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    async onLoadIntegrationHistoryPullRefresh() {
      const params = {
        'current_page': this.currentPage,
        'page_size': this.pageSize
      }
      this.loadingOpen()
      const response = await getInteractionHistoryList(params)
      this.loadingStop()
      // console.log('getInteractionHistoryList response', response);
      this.currentIntegration = response.body.current_integration
      this.historyIntegration = response.body.history_integration
      this.level = response.body.level
      this.levelNote = response.body.level_note
      this.needIntegration = response.body.need_integration
      this.discountRate = response.body.discount_rate
      this.returnTimes = response.body.return_times
      const list = response.body.integration_history_model_list
      this.total = response.body.total
      this.integrationHistoryPullRefresh.totalList = list

      // 加载状态结束
      this.integrationHistoryPullRefresh.loading = false

      // 数据全部加载完成
      if (this.total === this.integrationHistoryPullRefresh.totalList.length) {
        // console.log('数据全部加载完成')
        this.integrationHistoryPullRefresh.finished = true
      } else {
        // this.currentPage += 1
      }
    },
    popUpPrivilegeDetails() {
      this.$alert(this.levelNote,`${this.level}特权`,{
        confirmButtonText: '确定'
      })
    },
    getCREASE(changeType) {
      // 0+ 1-
      if (changeType === 1) {
        return 'DECREASE'
      } else {
        return 'INCREASE'
      }
    },
    getRightString(discountRate, returnTimes) {
      let resultString = ''
      if (discountRate > 0) {
        resultString += '购物享 ' + ((100 - discountRate) / 10) + ' 折优惠'
      } else {
        resultString += '购物不享受折扣优惠'
      }
      if (returnTimes) {
        resultString += '; 购物享 ' + this.toFixed(returnTimes) + ' 倍积分回馈;'
      }
      return resultString
    },
    toFixed(value) {
      return toFixed(value)
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .h1{
      height: 40px;
      border-bottom: 1px solid #ddd;
      font-size: 18px;
      color: #000;
      text-indent: 10px;
    }
  }
}
.integral::v-deep{
  .integral_top{
    background: #f5f5f5;
    padding: 20px;
    margin-top: 20px;
    margin-bottom: 20px;
    .p1{
      font-size: 18px;
      color: #000;
      margin-bottom: 15px;
      .span1{
        color: #ac3b40;
        font-size: 14px;
        background: #ffeded;
        margin-left: 10px;
        padding: 5px 10px;
      }
      .span2{
        margin-left: 10px;
        color: #2b8e2c;
        font-size: 22px;
      }
    }
    .p1:nth-last-child(1){
      margin-bottom: 0px;
    }
  }
  .h2{
    color: #030000;
    margin-top: 60px;
    margin-bottom: 20px;
    font-size: 22px;
  }
  .integral_p{
    font-size: 14px;
    color: #000;
  }
  .integral_main{
    .el-tabs__active-bar{
      background-color:$redColor
    }
    .el-tabs__item.is-active{
      color:$redColor;
    }
    .el-tabs__item:hover{
      color:$redColor;
    }
    .el-tabs__item{
      font-size: 18px;
      padding: 0 20px;
    }
    .el-table{
      .span1{
        text-decoration: underline;
      }
      .red{
        color: #ff0000;
      }
      .green{
        color: #449745;
      }
      // th{
      //   text-align: center;
      // }
      // td{
      //   text-align: center;
      // }

    }
  }
  .more-container{
      text-align: center;
      padding: 10px 0;
    }
  .el-icon-warning{
    cursor: pointer;
  }
}
</style>
