<template>
  <div>
    <van-nav-bar title="秒杀活动" left-text="" left-arrow @click-left="back">
    </van-nav-bar>
    <div class="snapUp">
      <div class="snapUp_time">
        <ul class="snapUp_time_ul">
          <template v-for="(seckillTime) in seckillTimeList">
            <li
              @click="clickActive(seckillTime)"
              v-if="seckillTime.id === active"
              class="active"
              :key="seckillTime.id"
            >
              <span class="span1">{{ subStringDate(seckillTime.begin_time) }} </span>
              <span class="span2">{{ statusFormat(seckillTime.status) }}</span>
            </li>
            <li
              @click="clickActive(seckillTime)"
              :key="seckillTime.id"
              v-else
            >
              <span class="span1">{{ subStringDate(seckillTime.begin_time) }} </span>
              <span class="span2">{{ statusFormat(seckillTime.status) }}</span>
            </li>
          </template>
        </ul>
        <div class="snapUp_time_title">
          <div class="left">
            <i class="i_clock"></i>今日限时购
          </div>
          <div class="right">
            <template v-if="status === 0">
              距开始
            </template>
            <template v-if="status === 1">
              距结束
            </template>
            <van-count-down :time="time" class="clock" @finish="finish">
              <template #default="timeData">
                <span class="block">{{ timeData.hours }}</span>
                <span class="colon">:</span>
                <span class="block">{{ timeData.minutes }}</span>
                <span class="colon">:</span>
                <span class="block">{{ timeData.seconds }}</span>
              </template>
            </van-count-down>
          </div>
        </div>
      </div>
      <div class="snapUp_list">
        <ShopListTypeThree :shopList="shopList" :status="status"/>
      </div>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api"
  import {getSeckillProductList,getSeckillTimeList} from "@/api/shop/seckill"
  import ShopListTypeThree from "@/layouts/shopListTypeThree"
  import {Notify} from "vant";
  export default {
    name: 'snapUp',
    mixins: [],
    components: {
      ShopListTypeThree
    },
    props: {},
    data() {
      return {
        active:0,
        status:-1,
        time: 30 * 60 * 60 * 1000,
        seckillTimeList: [

        ],
        shopList: [
        ],
        params:{
          "current_page": 1,
          "page_size": 99,
          "id":null
        }
      }
    },
    computed: {},

    watch: {},

    created() {
      //获取秒杀活动时间列表
      this.getSecKillTimeList();
      this.getSeckillProductList(this.params);
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      getSecKillTimeList() {//获取秒杀活动时间列表
        getSeckillTimeList({}).then(response => {
          let list = response.body.list;
          console.log("getSeckillTimeList:",list);
          this.seckillTimeList = list;
        });
      },
      getSeckillProductList(param) {//获取秒杀活动时间列表
        getSeckillProductList(param).then(response => {
          let list = response.body.list;
          console.log("getSeckillProductList:",response);
          if(list == null || list[0] == null){
            Notify({type: 'warning', message: "该时间段还未添加商品"});
            return ;
          }
          this.shopList = list;
          this.time = response.body.time;
          this.active = response.body.current_time_id;
          this.status = response.body.status;
          this.params.id = this.active;
        });
      },
      clickActive(obj){
        this.params.id = obj.id;
        this.getSeckillProductList(this.params);
      },
      back() {
        this.$router.back()
      },
      go(page) {
        this.$router.push(page);
      },
      changeStringTimeToTimeStamp(time) {
        var timeStamp = 0;
        var hour = time.split(':')[0];
        var min = time.split(':')[1];
        var sec = time.split(':')[2];
        timeStamp = Number(hour * 3600) + Number(min * 60) + Number(sec);
        return new Date(timeStamp);
      },
      getImg(imgPath) {
        return imgPath?getImgUrl() + imgPath:null;
      },
      statusFormat(status){
        if(status === 0){
          return "未开始";
        }else if(status === 1){
          return "已开始"
        }else if(status === 2){
          return "已暂停"
        }else if(status === 3){
          return "已结束"
        }
        return status;
      },
      finish(){
        if(this.status == 0 || this.status == 1){
          this.getSecKillTimeList();
          this.getSeckillProductList(this.params);
        }
      },
      subStringDate(value){
        if(value && value != null){
          return value.substring(0,5);
        }
        return "00:00"
      }
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");
  .snapUp{
    .snapUp_time{
      color: #fff;
      background: @red-color;
      padding-bottom: 70px;
      border-radius: 0 0 20px 20px;
      .snapUp_time_ul{
        display: flex;
        align-items: flex-end;
        margin-bottom: 15px;
        width: 100%;
        overflow-x: auto;
        li{
          width: 25%;
          text-align: center;
          padding: 0 10px;
          span{
            display: block;
          }
          .span1 {
            font-size: 20px;
          }
          .span2 {
            font-size: 11px;
            padding: 2px 0;
            border-radius: 10px;
          }
        }
        li.active{
          .span1 {
            font-size: 26px;
          }
          .span2 {
            background: @red-color3;
          }
        }
      }
      .snapUp_time_title{
        display: flex;
        justify-content: space-between;
        align-items: flex-end;
        padding:0 15px;
        .left{
          font-size: 16px;
          .i_clock {
            width: 20px;
            height: 20px;
            display: inline-block;
            background: url('~@/assets/icon/icon_clock.png');
            background-size: contain;
            background-position: center center;
            margin-right: 5px;
            vertical-align: middle;
            margin-top: -3px;
          }
        }
        .right{
          display: flex;
          align-items: center;
          font-size: 12px;
          .clock {
            display: flex;
            align-items: center;
            margin-left: 10px;
            .i_clock {
              width: 18px;
              height: 18px;
              display: inline-block;
              background: url('~@/assets/icon/icon_clock2.png');
              background-size: contain;
              background-position: center center;
              margin-right: 5px;
            }

            .colon {
              display: inline-block;
              margin: 0 3px;
              color: #fff;
            }

            .block {
              display: inline-block;
              width: 22px;
              color: #fff;
              font-size: 12px;
              text-align: center;
              background-color: #000;
              border-radius: 5px;
              font-weight: 400;
            }
          }
        }
      }
    }
    .snapUp_list{
      padding: 0 15px;
      margin-top: -60px;
    }
  }

</style>

