<template>
   <el-footer class="footer">
    <div class="footer_top">
      <div class="layout">
        <div class="left">
          <img src="~@/assets/logo/logo_index.png" alt="" class="img">
          <p class="p1">客服热线：+853 2875 5816</p>
          <p class="p1">工作时间：09:00 - 24:00(周一到周日)</p>
        </div>
        <div class="right">
          <ul v-for="item in data">
            <p class="p1">{{item.title}}</p>
            <li @click="go('/shoppingProcess?contentType='+ i.key)" v-for="i in item.list">{{i.name}}</li>
          </ul>

          <!-- <ul>
            <p class="p1">购物指南</p>
            <li>购物流程</li>
            <li>优惠券说明</li>
            <li>运费标准</li>
            <li>通关关税</li>
            <li>完税价格表</li>
            <li>商品税率表</li>
          </ul>
          <ul>
            <p class="p1">物流配送</p>
            <li>配送方式</li>
            <li>物流跟踪</li>
          </ul>
          <ul>
            <p class="p1">售后服务</p>
            <li>退货政策</li>
            <li>取消订单</li>
            <li>退款说明</li>
            <li>退款流程</li>
          </ul>
          <ul>
            <p class="p1">帮助信息</p>
            <li>账户注册</li>
            <li>找回密码</li>
            <li>常见问题</li>
            <li>注册协议</li>
          </ul>
          <ul>
            <p class="p1">关于我们</p>
            <li>网站简介</li>
            <li>联系我们</li>
          </ul> -->
        </div>
      </div>
    </div>
    <div class="footer_bottom">
      <div class="layout">
        <div class="p">
          <span @click="go('/index')">首页</span>
          <span @click="go('/shoppingProcess?contentType='+ 'contact.us.content')">关于我们</span>
          <span @click="go('/shoppingProcess?contentType='+ 'privacy.policy.content')">服务协议及隐私政策</span>
          <span @click="go('/shoppingProcess?contentType='+ 'usage.rules.content')">会员章程协议</span>
          <span @click="go('/shoppingProcess?contentType='+ 'disclaimer')">免责声明</span>
        </div>
        <div class="p" v-if="getShopType() =='CN'">
          ©2023 酒微仓版权所有    ICP证<a href="https://beian.miit.gov.cn/#/Integrated/index" target="_blank">粤ICP备2021074839号-1</a>
        </div>
      </div>
    </div>
  </el-footer>
</template>

<script>
import {getShopType} from '@/api/api'
export default {
  name: 'demo',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      data:[
        {
          title:'关于我们',
          list:[
            {
              name:'关于酒微仓',
              key:'contact.us.content'
            }
          ]
        },
        {
          title:'相关协议',
          list:[
            {
              name:'服务协议及隐私政策',
              key:'privacy.policy.content'
            },
            {
              name:'会员章程协议',
              key:'usage.rules.content'
            },
            {
              name:'平台分销协议',
              key:'distributor.rules.content'
            },
            {
              name:'免责声明',
              key:'disclaimer'
            }
          ]
        }
        ,{
          title:'帮助信息',
          list:[
            {
              name:'购物帮助',
              key:'shopping.help'
            },
            {
              name:'支付方式',
              key:'pay.type'
            },
            {
              name:'存仓与提货',
              key:'warehousing.and.delivery'
            },
            {
              name:'会员专区',
              key:'members.only'
            }
          ]
        }

      ]
    }
  },
  async mounted() {
  },
  methods: {
    go(page) {
      this.$router.push(page);
    },
    getShopType(){
      return getShopType()
    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.footer{
  box-shadow: 0px 0px 10px #dedede;
  .footer_top{
    background: #fff;
    padding: 30px 0;
    .layout{
      align-items: center;
      justify-content: space-between;
      display: flex;
    }
    .left{
      .img{
        width: 180px;
        height: auto;
        margin-bottom: 35px;
      }
      .p1{
        color: #494949;
        font-size: 14px;
        margin-bottom: 10px;
      }
    }
    .right{
      display: flex;
      justify-content: flex-end;
      ul{
        margin-left: 50px;
        .p1{
          font-weight: 600;
          cursor: initial;
          color: #494949;
          font-size: 14px;
          margin-bottom: 10px;
        }
        li{
          color: #494949;
          font-size: 14px;
          margin-bottom: 10px;
          cursor: pointer;
        }
        li:hover{
          color:$redColor;
          // font-weight: 600;
        }


      }
    }
  }
  .footer_bottom{
    background: #000000;
    padding: 25px 0;
    .layout{
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      font-size: 14px;
      color: #fff;
      .p{
        display: flex;
        margin-top: 10px;
        color: #ddd;
        span{
          margin: 0 10px;
          cursor: pointer;
        }

        a{
          color: #ddd;
          text-decoration: underline ;
          margin-left: 5px;
        }
        a:hover,
        span:hover{
          color:#fff
        }
      }
      .p:nth-child(1){
        margin-top: 0px;
      }
    }
  }
}
</style>
