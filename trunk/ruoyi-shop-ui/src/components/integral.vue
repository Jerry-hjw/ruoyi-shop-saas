<template>
  <div>
    <van-nav-bar title="会员等级" left-text="" left-arrow @click-left="back">
    </van-nav-bar>
    <div class="integral">
      <div class="integral_top">
        <p class="p3">{{level}}</p>
        <span class="p4">成长值 {{historyIntegration}} 距离下一级还需 {{needIntegration}}</span>
        <p class="p3">可用积分 {{currentIntegration}}</p>
      </div>
      <div class="integral_main">
        <van-row>
          <van-col span="auto">
            <h1 class="h1">会员特权</h1>
          </van-col>
          <van-col span="auto" offset="1">
            <van-icon name="warning-o" size="22px" color="red" @click="popUpPrivilegeDetails()"/>
          </van-col>
        </van-row>
        <ul class="integral_ul">
          <li>
            <div class="text">{{ getRightString(discountRate, returnTimes) }}</div>
          </li>
        </ul>
        <h1 class="h1">积分明细</h1>
        <ul class="integral_ul">
          <van-list
            v-model="integrationHistoryPullRefresh.loading"
            :finished="integrationHistoryPullRefresh.finished"
            finished-text="没有更多了"
            @load="onLoadIntegrationHistoryPullRefresh()"
          >
            <li v-for="(item, index) in integrationHistoryPullRefresh.totalList" v-if="item.change_count != null && item.change_count > 0" :key="index">
              <div class="img" v-if="getCREASE(item.change_type) === 'DECREASE'">
                <img src="@/assets/icon/icon_coin1.png" alt="">
              </div>
              <div class="img img2" v-else>
                <img src="@/assets/icon/icon_coin2.png" alt="">
              </div>
              <div class="text">
                <p class="p1">{{item.message}}</p>
                <p class="p2">{{item.change_time}}</p>
              </div>
              <div class="right">
                <template v-if="getCREASE(item.change_type) === 'DECREASE'">-</template>
                <template v-else>+</template>
                {{item.change_count}}
              </div>
            </li>
          </van-list>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api";
  import {getInteractionHistoryList} from "@/api/shop/integral"
  import {Dialog} from "vant";
  import {toFixed} from "@/utils/common";

  export default {
    name: 'integral',
    mixins: [],
    components: {},
    props: {},
    data() {
      return {
        currentIntegration: null,
        historyIntegration: null,
        level: "",
        levelNote: "",
        needIntegration: null,
        discountRate: null,
        returnTimes: null,
        integrationHistoryPullRefresh: {
          list: [],
          totalList: [],
          loading: false,
          finished: false,
          refreshing: false,
        },
        total: null,
        currentPage: 1,
        pageSize: 10
      }
    },
    computed: {},

    watch: {},

    created() {
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      popUpPrivilegeDetails() {
        Dialog.alert({
          title: this.level + '特权',
          message: this.levelNote,
        }).then(() => {
          // on close
        });
      },
      onLoadIntegrationHistoryPullRefresh() {
        setTimeout(() => {
          const params = {
            'current_page': this.currentPage,
            'page_size': this.pageSize,
          };
          getInteractionHistoryList(params).then(response => {
            // console.log('getInteractionHistoryList response', response);
            this.currentIntegration = response.data.body.current_integration;
            this.historyIntegration = response.data.body.history_integration;
            this.level = response.data.body.level;
            this.levelNote = response.data.body.level_note;
            this.needIntegration = response.data.body.need_integration;
            this.discountRate = response.data.body.discount_rate;
            this.returnTimes = response.data.body.return_times;
            const list = response.data.body.integration_history_model_list;
            const total = response.data.body.total;

            for (let i = 0; i < list.length; i++) {
              this.integrationHistoryPullRefresh.totalList.push(list[i]);
            }

            // 加载状态结束
            this.integrationHistoryPullRefresh.loading = false;

            // 数据全部加载完成
            if (total === this.integrationHistoryPullRefresh.totalList.length) {
              // console.log('数据全部加载完成')
              this.integrationHistoryPullRefresh.finished = true;
            } else {
              this.currentPage += 1;
            }

          })
        }, 500);
      },
      getCREASE(changeType) {
        // 0+ 1-
        if (changeType === 1) {
          return 'DECREASE'
        } else {
          return 'INCREASE'
        }
      },
      back() {
        this.$router.back()
      },
      go(page) {
        this.$router.push(page);
      },
      getRightString(discountRate, returnTimes) {
        let resultString = '';
        if (discountRate > 0) {
          resultString += '购物享 ' + ((100 - discountRate) / 10) + ' 折优惠';
        } else {
          resultString += '购物不享受折扣优惠';
        }
        if (returnTimes) {
          resultString += '; 购物享 ' + this.toFixed(returnTimes) + ' 倍积分回馈;'
        }
        return resultString;
      },
      toFixed(value){
        return toFixed(value)
      },
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");

  .integral_top {
    background: @red-color;
    color: #fff;
    padding: 10px;
    min-height: 140px;
    padding-bottom: 50px;
    background-image: url('~@/assets/icon/integral_bg.png');
    background-position: center bottom;
    background-size: 100% auto;
    background-repeat: no-repeat;

    .p1 {
      font-size: 14px;
    }

    .p2 {
      text-align: center;
      font-size: 46px;

    }
    .p3 {
      font-size: 16px;
      padding: 5px;
    }
    .p4 {
      font-size: 14px;
      padding: 5px;
      color: #a52f34;
      background-color: #fddddf;
      width: 66%;
    }
  }

  .integral_main {
    padding: 15px;
    border-radius: 30px 30px 0 0;
    margin-top: -30px;
    background: #f3f3f6;

    .h1 {
      font-size: 16px;
      margin-bottom: 15px;
    }

    .integral_ul {
      li {
        margin-bottom: 15px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px;
        border-radius: 10px;
        background: #fff;
        box-shadow: 1px 2px 3px 0px #ddd;

        .img {
          background: #ffebeb;
          width: 50px;
          height: 50px;
          display: flex;
          justify-content: center;
          align-items: center;
          border-radius: 50%;
          margin-right: 10px;

          img {
            width: 50%;
          }
        }

        .img2 {
          background: #fff9ec;
        }

        .text {
          flex: 1;

          .p1 {
            font-size: 16px;
            color: #222;
            margin-bottom: 5px;
          }

          .p2 {
            font-size: 14px;
            color: #999;
          }
        }

        .right {
          font-size: 20px;
          color: #333;
        }
      }
    }
  }
</style>

