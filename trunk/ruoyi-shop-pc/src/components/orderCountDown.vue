<template>
  <div class="countDown">
    <span>{{timeData.hour}}</span>小时
    <span>{{timeData.min}}</span>分
    <span>{{timeData.second}}</span>秒内
  </div>
</template>

<script>

export default {
  name: 'orderCountDown',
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
  
  data() {
    return {
      timeData:{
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
        hour = Math.floor(t / 3600000); // 剩余的小时
        min = Math.floor(t / 60000 - hour * 60); // 剩余的分钟 已排小时
        second = Math.floor(t / 1000 - hour * 3600 - min * 60); // 剩余的秒
      }
      this.timeData.hour = hour
      this.timeData.min = min<9?'0'+min:min
      this.timeData.second = second<9?'0'+second:second
    },
    init(){
      clearInterval(this.timerFun)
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
  color: $redColor;
  span{
    color: $redColor;
    margin: 0 3px;
  }
  
}

</style>
