<template>
  <div class="orderDetail">
    <div class="layout">
      <div class="orderDetail_top">
        当前位置： <span>个人中心</span>> <span class="span1" @click="go('/user/order')">我的订单</span>> <span class="span2">晒单评论</span>
      </div>
      <div class="orderDetail_title">
        晒单评论
      </div>
      <template v-for="(item, index) in order.get_order_list_product_models">
        <div
          v-if="!(order.refund_status == 5 && item.refund_count == item.count && item.refund_count > 0)"
          :key="index"
        >
          <div

            class="li"
          >
            <div class="cart-img">
              <el-image :src="item.pic | getImg" fit="contain">
                <div slot="error" class="image-slot">
                  <img src="~@/assets/icons/noPicture.png" alt="">
                </div>
              </el-image>
            </div>
            <div class="cart-main">
              <el-rate
                v-model="stars[index]"
                :colors="colors"
              />
              <div class="cart-title">{{ item.name }}</div>
              <div class="cart-title">{{ item.product_attr }}</div>
            </div>
          </div>
          <div class="marginB5">分享你的使用体验吧</div>
          <div class="address-container">
            <div>
              <textarea v-model.trim="contents[index]" class="comment-text" placeholder="亲，写点评论吧，你的评级对其他买家有很大的帮助的~" maxlength="200" @keyup="limitCount(contents[index], index)" />
            </div>
            <div class="wordCount"><span>{{ wordCount[index].count }} / {{ wordCount[index].surplusCount }}</span></div>

          </div>

        </div>
      </template>
      <div class="cart-footer">
        <el-button type="primary" @click="saveComments()">提交</el-button>
      </div>

    </div>
  </div>

</template>

<script>
import { mapActions } from 'vuex'
import { getOrderDetail } from '@/api/shop/order'
import { saveComments } from '@/api/shop/comment'
export default {
  name: 'CommissionLists',
  components: {
  },
  props: [],
  data() {
    return {
      canSave: true,
      radio: '1',
      value: 0,
      value2: 0,
      fileList: [],
      checked: false,
      order: {},
      comments: [],
      stars: [],
      contents: [],
      id: 0,
      count: 0,
      surplusCount: 200,
      colors: ['#ee0a24', '#ee0a24', '#ee0a24'],
      wordCount: []
    }
  },
  computed: {
  },
  async created() {
    await this.initOrderDetail()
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
    async initOrderDetail() {
      this.id = this.$route.query.id
      const response = await getOrderDetail({ id: this.id })
      this.order = response.body
      this.order.get_order_list_product_models.map((v) => {
        this.contents.push('')
        this.stars.push(0)
        this.wordCount.push({
          count: 0,
          surplusCount: 200
        })
      })
    },
    limitCount(data, index) {
      const length = data.toString().length
      this.wordCount[index].count = length
      this.wordCount[index].surplusCount = 200 - length
    },
    async saveComments() {
      if (!this.canSave) {
        return false
      }
      this.canSave = false
      // if (this.stars.length < this.order.get_order_list_product_models.length) {
      //   this.$notify({
      //     message: '你有商品未评价，请评价后再提交',
      //     type: 'warning'
      //   })
      //   this.canSave = true
      //   return false
      // }
      for (let i = 0; i < this.order.get_order_list_product_models.length; i++) {
        const data = this.order.get_order_list_product_models[i]
        if (this.order.refund_status === 5 && data.refund_count === data.count && data.refund_count > 0) {
          continue
        }

        const comment = { id: null, product_id: null, warehouse_type: null, comment_content: null, comment_star: null }
        comment.id = this.id
        comment.product_id = data.product_id
        comment.warehouse_type = this.order.warehouse_type
        comment.comment_content = this.contents[i]
        comment.comment_star = this.stars[i]
        this.comments.push(comment)
        if (!this.stars[i]) {
          this.$notify({
            message: '你有商品未评价，请评价后再提交',
            type: 'warning'
          })
          this.canSave = true
          return false
        }
      }
      const response = await saveComments(this.comments)
      if (response.body.success) {
        this.$notify({
          message: '评价成功',
          type: 'success'
        })
      } else {
        this.$notify({
          message: '评价失败',
          type: 'warning'
        })
      }
      this.canSave = true
      this.$router.back()
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.orderDetail::v-deep{
  background: #fff;
  padding-bottom: 50px;
  .orderDetail_top{
    padding-top: 30px;
    font-size: 15px;
    color: #999;
    letter-spacing: .5px;
    margin-bottom: 25px;
    .span2{
      color: #000;
      display: inline-block;
    }
    .span1{
      cursor: pointer;
      text-decoration:underline;
      color:#555;
    }
    span{
      margin: 0 5px;
    }
  }
  .orderDetail_title{
    font-size: 24px;
    color: #000;
    margin-bottom: 10px;
  }
  .border{
    border: 1px solid #ddd;
    padding: 25px;
    margin-bottom: 15px;
    background: #fff;
  }
  .orderDetail_state{
    display: flex;
    align-items: center;
    font-size: 16px;
    color: #000;
    i{
      width: 45px;
      height: 45px;
      display: inline-block;
      background: url(~@/assets/icons/icon_success.png);
      background-position: center center;
      background-size: contain;
      background-repeat: no-repeat;
      display: inline-block;
      margin-right: 20px;
    }

  }
  .orderDetail_progress{
    .orderDetail_progress_top{
      margin-bottom: 20px;
      span{
        font-size: 16px;
        color: #999;
        margin-right: 40px;
        display: inline-block;
        i{
          width: 15px;
          height: 15px;
          display: inline-block;
          background: #999;
          border-radius: 50%;
          vertical-align: middle;
          margin-top: -2px;
          margin-right: 5px;
        }
      }
      span.actvie{
        color: #0bc261;
        i{
          background-image: url(~@/assets/icons/icon_success.png);
          background-size: contain;
          background-color: transparent;
        }
      }
    }
    .p1{
      margin-bottom: 10px;
      font-size: 14px;
      color: #333;
      .span{
        color: $redColor;
      }
    }
  }
  .orderDetail_info{
    .p1{
      margin-bottom: 10px;
      font-size: 14px;
      color: #333;
    }
  }
  .orderDetail_table{
    margin-bottom: 15px;
    width: 100%;
    border-collapse:separate;
    border-spacing:0px 15px;
    thead{
      tr{

        th{
          border: 1px solid #ddd;
          border-left: 0px;
          color: #999;
          font-size: 15px;
          padding:10px 0;
          font-weight: normal;
        }
        th:nth-child(1){
          border-left: 1px solid #ddd;
        }
      }

    }
    tbody{
      tr{
        border: 1px solid #ddd;
        td{
          text-align: center;
          margin-top: 50px;
          border-top: 1px solid #ddd;
          border-bottom: 1px solid #ddd;
          padding: 10px;
        }
        td:nth-child(1){
          border-left: 1px solid #ddd;
        }
        td:nth-last-child(1){
          border-right: 1px solid #ddd;
        }
        .info{
          display: flex;
          align-items: center;
          text-align: left;
          .img{
            border: 1px solid #ddd;
            margin-right: 10px;
            width: 80px;
            height: 80px;
            img{
              width: 100%;
              height: 100%;
              object-fit: contain;
            }
          }
        }
      }
    }
  }
  .orderDetail_price{
    background: #f7f7f7;
    .p1{
      color: #333;
      font-size: 14px;
      margin-bottom: 15px;
      .span1{
        width: 130px;
        text-align: right;
        margin-right: 10px;
        display: inline-block;
      }
      .span2{

      }
      b{
        font-size: 16px;
        color: $redColor;
      }
    }
    .p1:nth-last-child(1){
      margin-bottom: 0px;
    }
  }
  .amount-red {
  color: #e62129 !important;
}
.li {
        width: 100%;
        border: 1px solid #ddd;
        display: flex;
        align-items: center;
        padding: 10px;
        font-size: 15px;
        color: #000;
        margin-bottom: 15px;
        .cart-img,.image-slot{
          width: 80px;
          height: 80px;
          .el-image{
            width: 100%;
            height: 100%;
          }
        }
        .cart-img{
          padding: 0;
          img{
            width: 80px;
            height: 80px;
              object-fit: contain;
          }
        }
        .cart_div,.cart-img,.cart-main,.cart-sum {
          text-align: center;
          line-height: 20px;
        }
        .cart-main{
          margin-left: 10px;
        }
        .cart-title{
          text-align: left;
        }
      }
      .marginB5{
        margin-bottom: 5px;
      }
      .address-container{
        textarea{
          width: 450px;
          height: 150px;
          border-radius: 5px;
          padding: 10px;
          border: 1px solid #ccc;
        }
      }
      .wordCount{
        margin-bottom: 30px;
        padding-bottom: 30px;
        border-bottom: 1px solid #ccc;
      }
}
</style>
