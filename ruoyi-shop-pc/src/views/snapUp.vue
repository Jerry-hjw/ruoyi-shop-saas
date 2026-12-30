<template>
  <div class="snapUp layout">
    <h1 class="h1">
      <i class="icon"></i>
      限时抢购
    </h1>
    <div class="snapUp_ul" v-if="seckillTimeList.length>0">
      <div class="li " v-for="item in seckillTimeList" :key="item.id" :class="[item.status == 1 && time > 0?'started':'',page.id==item.id?'active':'']" @click="clickActive(item)">
        <div class="left">
          <p class="p1">{{(item.begin_time).substring(0,5)}}</p>
          <span class="span1">
            <template v-if="item.status == 0">未开始</template>
            <template v-else-if="item.status == 1 && time > 0">已开始</template>
            <template v-else-if="item.status == 2">已暂停</template>
            <template v-else-if="item.status == 3">已结束</template>
            <template v-else>已结束</template>
          </span>
        </div>
        <div class="right" v-if="item.status == 1 && time > 0">
          <p class="p2">
            <i></i>
            距离结束
          </p>
          <p class="p2">
            <CountDown
              :time="time"
              :noClass="true"
              @timeArrival="timeArrival"
            />
          </p>
        </div>
      </div>
     
    </div>
    <ShopListTypeSnapUp
      :isBtn="isBtn"
      :data="shopList"
      :layoutList="5"
    />
  </div>
</template>

<script>
import {getSeckillProductList,getSeckillTimeList} from "@/api/shop/seckill"

import { mapState, mapActions, store } from "vuex";
import ShopListTypeSnapUp from "@/components/shopListTypeSnapUp";
import CountDown from "@/components/countDown";

export default {
  name: 'snapUp',
  props: [],
  components: {
    ShopListTypeSnapUp,
    CountDown
  },
  computed: {
  },
  data() {
    return {
      seckillTimeList:[],
      page:{
        id:null,
        currentPage: 1,
        pageSize:99,
        total:8
      },
      status:-1,
      time: 0,
      shopList:[],
      isBtn:false
    }
  },
  async mounted() {
    this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    async init(){
      await this.getSecKillTimeList();
      await this.getSecKillProductList();
    },
    async getSecKillTimeList(){
      this.loadingOpen();
      var response = await getSeckillTimeList()
      this.loadingStop();
      if (response.head.code == '00') {
        // for(let i of response.body.list){
        //   if(i.status == 1){
        //     this.page.id = i.id
        //   }
        // }
        this.seckillTimeList = response.body.list || [];
      }
    },
    async getSecKillProductList(){
      this.loadingOpen();
      const paramsData = {
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
        id: this.page.id
      };
      var response = await getSeckillProductList(paramsData)
      this.loadingStop();
      if (response.head.code == '00') {
        if(this.seckillTimeList.length>0){
          this.shopList = response.body.list || [];
          this.active = response.body.current_time_id;
          this.status = response.body.status;
          this.page.id = response.body.current_time_id;
          
          if(response.body.status == 1){
            this.time = response.body.time;
            // this.isBtn = this.time > 0?true:false
            if(response.body.time>0){
              this.isBtn = true
            }else{
              this.isBtn = false
            }
          }else{
            this.isBtn = false
          }
        }else{
          this.shopList = [];
        }
        
      }
    },
    async clickActive(obj){
      this.page.id = obj.id;
      // await this.getSecKillTimeList()
      // if(this.seckillTimeList.length>0){
      //   await this.getSecKillProductList();
      // }else{
      //   this.shopList = [];
      // }
      this.init()
      
    },
    timeArrival() {
      setTimeout(() => {
        this.init()
      }, 1000);
      setTimeout(() => {
        this.init()
      }, 61*1000);
    },
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.snapUp{
  margin: 30px auto;
  min-height: 600px;
  .h1{
    display: flex;
    align-items: center;
    font-size: 22px;
    color: #000;
    margin-bottom: 15px;
    i{
      width: 40px;
      height: 40px;
      display: inline-block;
      background: url(~@/assets/icons/snapUp.png);
      background-position: center center;
      background-size: contain;
      background-repeat: no-repeat;
      margin-right: 5px;
    }
  }
  .snapUp_ul{
    background: #fff;
    margin-bottom: 15px;
    display: flex;
    justify-content: space-evenly;
    align-items: center;
    .li{
      display: flex;
      align-items: center;
      padding: 8px 0;
      cursor: pointer;
      border-bottom: 3px solid #fff;
      .left{
        display: flex;
        align-items: center;
      }
      .p1{
        font-size: 26px;
        font-weight: bold;
      }
      .p2{
        color: #fff;
        font-size: 15px;
        display: flex;
        align-items:center;
        line-height: 20px;
        i{
          width: 15px;
          height: 15px;
          display: inline-block;
          margin-right: 5px;
          background: url(~@/assets/icons/icon_clock.png);
          background-position: center center;
          background-size: contain;
          background-repeat: no-repeat;
          margin-right: 5px;
        }
      }
      .span1,
      .span2{
        background: $redColor;
        font-size: 14px;
        color: #fff;
        padding: 8px 10px ;
        border-radius: 5px;
        margin-left: 5px;
      }
      .span2{
        background:#e5e5e5 ;
        color: #000;
      }
    }
    .li.active{
      border-bottom: 3px solid $redColor;
    }
    .li.started{
      background: $redColor;
      border-bottom: 0px;
      .left{
        flex-flow: column;
        padding-left: 30px;
      }
      .right{
        padding: 0 20px;
      }
      .p1{
        color: #fff;
      }
      span{
        padding: 0px;
      }
    }
    
  }
}
</style>
