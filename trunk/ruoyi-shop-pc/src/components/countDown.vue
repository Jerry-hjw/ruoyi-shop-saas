<template>
  <div :class="!noClass?'countDown':'countDown2'">
    <template v-if="timeData.day">
      <span class="span1">{{timeData.day}}</span>
      天
    </template>
    <span>{{timeData.hour}}</span>
    <template >:</template>
    <span>{{timeData.min}}</span>
    <template >:</template>
    <span>{{timeData.second}}</span>
  </div>
</template>

<script>

export default {
  name: 'countDown',
  props: ['time','noClass'],
  components: {
  },
  watch: {
    time(){
      this.timeData.time = this.time
      this.init()
    }
  },
  computed: {
  },
  destroyed() {
    clearInterval(this.timerFun)
  },
  data() {
    return {
      timeData:{
        day:0,
        time:0,
        hour:0,
        min:'00',
        second:'00',
      },
      timerFun:null,
    }
  },
  async mounted() {
    if(this.time){
      this.timeData.time = this.time
      this.init()
    }
    
  },
  beforeRouteLeave(){
    clearInterval(this.timerFun)
  },
  methods: {
    format(val){
      let day = 0; // 剩余的天
      let hour = 0; // 剩余的小时
      let min = '00'; // 剩余的分钟
      let second = '00'; // 剩余的秒
      let t = this.timeData.time;
      // let t = 4000;
      if(!val){
        // hour = Math.floor(t / 3600000); // 剩余的小时
        // min = Math.floor(t / 60000 - hour * 60); // 剩余的分钟 已排小时
        // second = Math.floor(t / 1000 - hour * 3600 - min * 60); // 剩余的秒

        day = Math.floor(t / 86400000); // 剩余的天
        hour = Math.floor(t / 3600000 - day * 24); // 剩余的小时 已排除天
        min = Math.floor(t / 60000 - day * 1440 - hour * 60); // 剩余的分钟 已排除天和小时
        second = Math.floor(t / 1000 - day * 86400 - hour * 3600 - min * 60); // 剩余的秒
      }
      this.timeData.day = day
      this.timeData.hour = hour
      this.timeData.min = min<=9?'0'+min:min
      this.timeData.second = second<=9?'0'+second:second
    },
    init(){
      clearInterval(this.timerFun)
      this.countDown()
      this.timerFun = setInterval(this.countDown, 1000)
    },
    countDown(){
      if(this.timeData.time >= 1000){
        this.timeData.time= this.timeData.time - 1000;
        this.format()
      }else{
        this.format(1)
        clearInterval(this.timerFun)
        this.$emit("timeArrival");
      }
    }
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.countDown{
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  span{
    position: relative;
    margin: 0 5px;
    height: 30px;
    min-width: 28px;
    font-size: 14px;
    text-align: center;
    background-color: #000;
    border-radius: 3px;
    padding: 0 2px;
    color: #fff;
    line-height: 30px;
    &:before{
      content: " ";
      position: absolute;
      background: #000;
      width: 1px;
      height: 6px;
      top: 50%;
      left: -1px;
      margin-top: -3px;
      z-index: 1;
    }
    &:after{
      content: " ";
      position: absolute;
      background: #000;
      width: 1px;
      height: 6px;
      top: 50%;
      right: -1px;
      margin-top: -3px;
      z-index: 1;
    }
  }
  .span1{
    background: none;
    margin: 0;
    padding: 0;
    min-width: initial;
    margin-right: 5px;
    &:before{
      display: none;
    }
    &:after{
      display: none;
    }
  }
  
}
.countDown2{
  display: flex;
  align-items: center;
  justify-content: center;
  span{
    margin: 0 2px;
    text-align: center;
    color: #fff;
    font-size: 14px;
  }
  .span1{
    background: none;
    margin: 0;
    padding: 0;
    min-width: initial;
    margin-right: 5px;
    &:before{
      display: none;
    }
    &:after{
      display: none;
    }
  }
}
</style>
