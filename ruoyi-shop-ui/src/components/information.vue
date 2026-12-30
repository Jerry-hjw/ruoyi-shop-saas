<template>
  <div class="allContainerButton">
    <van-nav-bar title="资讯中心">
      <!--      <template #right>-->
      <!--        <img class="wechat_icon" src="../assets/icon/icon_wechat2.png" alt="">-->
      <!--      </template>-->
    </van-nav-bar>
    <van-tabs v-model="active">
      <van-tab
        v-for="obj in this.categoryList"
        :title="obj.category_name"
        :name="Number(obj.category_id)"
        :key="Number(obj.category_id)"
      >
        <div
          class="information_content"
          v-if="obj.category_id !== -1"
        >
          <InformationList :category-id="Number(obj.category_id)"/>
        </div>
        <div
          class="information_content information_content2"
          v-else
        >
          <div class="information_content_list">
            <div class="information_content_title">关注我们</div>
            <div class="information_content_text">
              酒微倉是創新的科網企業，推動酒文化數字进程，为東西方酒文化提供跨境供應鏈服務平台。通過銀聯商務境外的商業數據增信及酒微倉創新的微公倉監管核銷模式，將交易數據轉化成為數字資產，助推澳門成為中國連接世界酒文化數字經濟的交易中心。
            </div>
            <ul class="information_content_qr">
              <li>
                <img src="../assets/wechatcode.png" alt="">
                <p>微信公众号</p>
              </li>
              <li>
                <img src="../assets/tiktopqrcode.jpg" alt="">
                <p>抖音</p>
              </li>
              <li>
                <img src="../assets/toutiaoqrcode.png" alt="">
                <p>今日头条</p>
              </li>
              <li>
                <img src="../assets/xiaohongshuqrcode.png" alt="">
                <p>小红书</p>
              </li>
            </ul>
          </div>

          <div class="information_content_list" v-show="false">
            <div class="information_content_title">合作伙伴</div>
            <div class="link_logo">
              <div><img
                src="../assets/logo_UnionPay.png"
                alt=""
              ></div>
              <div><img
                src="../assets/logo_easytone.png"
                alt=""
              ></div>
              <div><img
                src="../assets/logo_ipim.png"
                alt=""
              ></div>
            </div>
          </div>
        </div>
      </van-tab>
    </van-tabs>
    <Tabbar :key="timer"/>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getArticleCategoryList} from "@/api/shop/information"
import tabbar from "@/layouts/tabbar"
import InformationList from "@/layouts/informationList"

export default {
  name: 'information',
  mixins: [],
  components: {
    Tabbar: tabbar,
    InformationList
  },
  props: {},
  data() {
    return {
      categoryList: [],
      active: null,
      timer: new Date().getTime(),
    }
  },
  computed: {},

  watch: {},

  beforeRouteLeave(to, from, next) {
    if (from.name === 'information') {
      from.meta.isUseCache = false;
    }
    next();
  },

  activated() {
    this.timer = new Date().getTime();
    if (!this.$route.meta.isUseCache) {
      this.init()
    }
  },

  created() {
    // this.getArticleCategoryList();
    this.init()
  },

  destroyed() {
  },

  methods: {
    init(){
      this.categoryList = [];
      this.active = null;
      this.getArticleCategoryList();
    },
     getCurrencyType(){
        return getCurrency();
      },
    getArticleCategoryList() {
      getArticleCategoryList({}).then(response => {
        const list = response.data.body.article_category_model_list;
        const ListData = [
          {
            category_id: -1,
            category_name: '关注我们'
          }
        ]
        for (const o of list) {
          ListData.push(o);
        }
        console.log(this.categoryList)
        this.categoryList = ListData
        this.active = this.categoryList[0].category_id
      });
    },
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.information_content {
  height: calc(100vh - 150px);
  overflow: auto;
}

/deep/ .van-tabs__wrap {
  margin-bottom: 10px;

  .van-tabs__nav {
    background: initial;
  }

  .van-tab--active {
    color: @red-color;
    font-size: 16px;
    font-weight: bold;
  }

  .van-tabs__line {
    border-radius: 10px;
    height: 5px;
    color: @red-color;
    background-color: @red-color;
    width: 25px;
  }
}

.information_content2 {
  padding: 5px 15px;

  .information_content_list {
    background: #fff;
    padding: 10px;
    border-radius: 10px;
    margin-bottom: 15px;
    box-shadow: 0 0 5px #ccc;
  }

  .information_content_title {
    font-size: 16px;
    font-weight: bold;
    color: #000;
    margin-bottom: 20px;
  }

  .information_content_text {
    color: #666;
    font-size: 14px;
    text-indent: 2em;
    line-height: 25px;
  }

  .information_content_qr {
    display: flex;
    flex-wrap: wrap;
    margin-top: 20px;

    li {
      width: 50%;
      text-align: center;
      margin-bottom: 20px;

      img {
        width: 60%;
        margin: 0 auto;
      }

      p {
        font-size: 12px;
        color: #333;
      }
    }
  }

  .link_logo {
    display: grid;
    grid-template-columns: 1fr 1fr;
    grid-row-gap: 20px;
    grid-column-gap: 20px;
    margin-bottom: 10px;
    text-align: center;

    img {
      width: 80%;
      margin: 0 auto;
    }
  }

}

.wechat_icon {
  width: 30px;
}
</style>

