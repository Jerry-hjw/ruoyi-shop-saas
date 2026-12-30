<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="物流信息"
      left-text=""
      left-arrow
      @click-left="back"
    >
      <template #right>
        <!--        <div class="cart-header-right">管理</div>-->
      </template>
    </van-nav-bar>
    <div class="wrapper">
      <div
        class="cart-body"
        v-if="list.length > 0"
      >
        <div class="application-time">
          <!-- 快递信息： -->
          <van-tabs
            v-model="active"
            type="card"
          >
            <template v-for="(obj,index) in list">
              <van-tab
                :title='obj.name'
                v-if="obj.nu && obj.nu != null"
                :key="index"
              >
                <div class="kd-number-container" v-if="obj.number">
                  <div>快递单号：</div>
                  <div
                    class="number-copy"
                    v-clipboard:copy="obj.number"
                    v-clipboard:success="onCopy"
                    v-clipboard:error="onError"
                  ><span>{{obj.number}}</span> 复制</div>
                </div>
                <div class="qita-tip" v-if="obj.com === 'qita'">
                  暂不支持此物流公司的物流轨迹查询，以上是本次发货的发货信息，请您注意查收，谢谢！
                </div>
              </van-tab>
            </template>
          </van-tabs>
        </div>
        <div
          class="address-container"
          v-if="orderFollow && orderFollow != null"
        >
          <van-steps
            direction="vertical"
            :active="0"
          >
            <template v-for="item,index in orderFollow">
              <van-step :key="index">
                <h3>{{item.context}}</h3>
                <p>{{item.time}}</p>
              </van-step>
            </template>
          </van-steps>
        </div>
      </div>
      <div v-else>
        <van-steps
          direction="vertical"
          :active="0"
        >
          <van-step>
            <h3>商家正在拣货中</h3>
          </van-step>
        </van-steps>

      </div>

    </div>
  </div>
</template>

<script>
import { getCurrency } from "@/api/api";
import { orderFollow } from "@/api/shop/order"
import { Dialog } from "vant";
import { toFixed } from "@/utils/common";

export default {

  name: 'orderFollow',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      list: [],
      orderFollow: null,
      active: null
    }
  },

  computed: {

  },

  watch: {
    active: function (index) {
      console.log("this.active:", this.active)
      if (this.list[index].data != null) {
        this.orderFollow = JSON.parse(this.list[index].data)
      } else {
        this.orderFollow = null;
      }
    }
  },

  created() {
    this.initOrderFollow();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
    getCurrencyType() {
      return getCurrency();
    },
    back() {
      this.$router.back()
    },
    toFixedPrice(value) {
      return toFixed(value)
    },
    go() {
      this.$router.push('/express')
    },
    onCopy(){
      Dialog.alert({message:'复制成功'});
    },
    onError(){
      Dialog.alert({message:'复制失败'});
    },
    initOrderFollow() {
      var id = this.$route.params.id;
      orderFollow({ id: id }).then(response => {
        console.log(response)
        let list = response.body.kuaidi_response_list;
        for (var i = 0; i < list.length; i++) {
          if (list[i].nu && list[i].nu != null) {
            let nu = list[i].nu
            let index = nu.indexOf('：')
            let last = nu.lastIndexOf('：')
            let name = nu.substring(index + 1, last - 5) 
            let number = nu.substring(last + 1)
            //console.log('kd_name', name, number, nu)
            this.list.push({ ...list[i], ...{ name, number } })
          }
        }
        // if(this.list.length == 0){
        //   Dialog.alert({
        //     message: "暂无物流信息",
        //     confirmButtonText:"确定",
        //     confirmButtonColor:"#000"
        //   }).then(() => {
        //     this.$router.back();
        //
        //   })
        // }
        if (this.list.length > 0) {
          this.active = 0;
        }

      });
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
/deep/ .van-hairline--bottom::after {
  border-bottom-width: 0;
}
.header {
  background: @primary-color;
}
.cart-header-right {
  color: #fff;
}
.cart-body {
  padding: 0 15px 0;
}
.bg-extend {
  background: @primary-color;
  width: 100%;
  height: 100px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}
.cart-number {
  line-height: 20px;
  text-align: right;
  color: #fff;
}
.cart-body {
  margin: 10px 0 0;
}
.cart-list {
  background: #fff;
  border-radius: 10px;
  padding: 15px 10px 10px;
  margin-bottom: 15px;
  .cart-list-right {
    align-items: flex-start;
  }
  .cart-img {
    width: 80px;
    height: 80px;
    border-radius: 10px;
    overflow: hidden;
    margin-right: 10px;
    img {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }
  }
  .cart-checkbox {
    margin-right: 5px;
  }
  .cart-main {
    .cart-title {
      color: #333;
      font-size: 14px;
      line-height: 20px;
      // height: 40px;
      max-height: 40px;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
      margin-bottom: 10px;
    }
    .cart-amount {
      color: #e62129;
      font-size: 16px;
      line-height: 28px;
      font-weight: 600;
    }
    .cart-sum {
      line-height: 28px;
    }
  }
  .del-right {
    display: flex;
    justify-content: flex-end;
  }
  .cart-del {
    margin-top: 10px;
    margin-right: 10px;
    line-height: 25px;
    color: #999;
    img {
      width: 15px;
      margin-right: 5px;
    }
  }
}
.cart-disabled {
  background: #e6e6e6;
  .cart-amount-disabled {
    color: #333;
    padding: 0px 8px;
    border-radius: 20px;
    line-height: 24px;
    height: 24px;
    background: #c6c6c6;
  }
}
.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 00px;
  padding: 10px;
  background: #fff;
  width: 100%;
  box-shadow: 0 0 5px #ccc;
}
.cart-btn {
  width: 100%;
  height: 36px;
  line-height: 36px;
  color: #fff;
  text-align: center;
  background: #e62129;
  border-radius: 5px;
}
.cart-total {
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-start;
  font-size: 12px;
  margin-right: 10px;
  span {
    color: #e62129;
    font-size: 16px;
    margin-right: 10px;
  }
}
.sub-warehouse {
  margin: 0 10px 10px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  margin-bottom: 15px;
  overflow: hidden;
}
.cart-good-li {
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px;
  padding-bottom: 5px;
}
.cart-list .cart-good-li:last-child {
  border-bottom: none;
  margin-bottom: 0;
}
.application-time {
  margin-bottom: 10px;
  padding-left: 10px;
}
.refund-text,
.refund-text2 {
  text-align: center;
  padding: 10px 10px 5px;
  line-height: 20px;
  font-size: 12px;
  span {
    display: inline-block;
    font-size: 16px;
    margin-bottom: 5px;
  }
}
.refund-text2 {
  color: #666;
  margin-bottom: 10px;
}
.refund-text-red {
  color: #e62129;
}
.kd-number-container{
  display: flex;
  align-items: center;
  padding: 10px 0 0;
}
.number-copy{
  margin-left: 10px;
  color: #3cc56d;
}
.number-copy span{
  color: #000;
}
.qita-tip{
  padding: 10px 0 0;
  color: #e62129;
}
@media screen and (max-width: 320px) {
  .cart-btn {
  }
}
</style>

