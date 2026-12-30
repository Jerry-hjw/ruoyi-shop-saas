<template>
  <div class="loading">
    <!-- <van-loading type="spinner" color="#1989fa" style="position: absolute;left: 45%;top: 50%"/> -->
    <div class="loading_img">
      <img src="~@/assets/icon/loading.gif" alt="">
    </div>
    
  </div>
</template>

<script>
  import Vue from 'vue';
  import {Loading} from 'vant';

  Vue.use(Loading);

  export default {
    name: 'LOADING',
    data() {
      return {}
    },
  }
</script>
<style scoped>
  .loading {
    position: fixed;
    z-index: 9999;
    width: 100% ;
    height: 100% ;
    display: flex;
    justify-content: center;
    align-items: center;
    top:0%;
    left: 0%;
    /* background: rgba(255, 255, 255, 0.8); */
  }
  .loading_img{
    width: 100px;
    height: 100px;
    border-radius: 30px;
    background: rgba(255, 255, 255, 0.8);
    display: flex;
    justify-content: center;
    align-items: center;
  }
  .loading img{
      width: 70px;
      height: 70px;
  }
</style>
