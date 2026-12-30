<template>
  <div class="suspension">
    <el-backtop class="i_backtop" :right="60" :bottom="140">
      <i class="el-icon-arrow-up"></i>
      顶部
    </el-backtop>
    <div class="i_customerService" @click="customerService">
      <i></i>
      客服
    </div>

    <div class="mypopup" v-show="show">
      <div class="popup_head">
        <div class="head_main">
          <div class="head_title">酒微仓客服</div>
        </div>
        <div class="popup_close" @click="show = !show">
          <i class="el-icon-close"></i>
        </div>
      </div>
      <div class="popup_main">
        <div class="description">
          <p>欢迎光临酒微仓！</p>
          <p>我们的服务时间：11:00 - 20:00</p>
          <p>扫码可添加您的专属客服，在线为您提供售前售后优质服务与高效的沟通！</p>
        </div>

        <div>
          <el-button type="danger" round @click="toWechat">联系客服</el-button>
        </div>

        <div class="qrcode">
          <img src="@/assets/demo/kefu_img.jpg" alt="qrcode" />
        </div>

      </div>
    </div>


  </div>
</template>

<script>

export default {
  name: 'goHome',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      show: false
    }
  },
  async mounted() {
  },
  methods: {
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    showPopup() {
      this.show = true;
    },
    customerService(){
      // _MEIQIA('showPanel');
      this.showPopup()
    },
    toWechat() {
      window.location.href = 'https://work.weixin.qq.com/kfid/kfc98d5352e4526979f'
    },
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.suspension{
  position: fixed;
  bottom: 70px;
  right: 60px;
  z-index: 99999;
  touch-action: none;
  text-align: center;
  display: inline-table;

}
.i_customerService{

  background: #fff;
  width: 60px;
  height: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-flow: column;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  border-radius: 15px;
  box-shadow: 0 0 5px 0 #999;
  overflow: hidden;
  i{
    width: 30px;
    height: 30px;
    display: inline-block;
    background-image: url('~@/assets/icons/icon_customerService.png');
    background-size: contain;
    background-repeat: no-repeat;
  }
}
.i_backtop{
  background: #fff;
  width: 60px;
  height: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-flow: column;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  border-radius: 15px;
  box-shadow: -0px -0px 5px 0 #999;
  overflow: hidden;
  i{
    font-size: 23px;
    color: #f7575e;
    margin-top: -5px;
    margin-bottom: 2px;
  }
}
.i_backtop:hover{
  background: #f7575e;
  color: #fff;
  i{
    color: #fff;
  }
}

// 客服弹框相关
.mypopup {
  position: fixed;
  z-index: 2008;
  max-height: 100%;
  width: 80%;
  max-width: 330px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: #fff;
  overflow: hidden;
  border-radius: 6px;
  box-shadow: 0 5px 20px 3px #c8c9cc;

  .popup_head {
    color: #fff;
    box-sizing: border-box;
    padding: 10px 12px;
    font-size: 14px;
    display: flex;
    position: relative;
    justify-content: flex-start;
    background: #f7575e;
    /* .head_left {
      margin-right: 5px;
      img {
        display: block;
        height: 40px;
      }
    } */
    .head_main {
      flex: 1;
      display: flex;
      align-items: center;
      .head_title {
        font-size: 16px;
        margin-bottom: 5px;
      }
      .head_desc {
        text-overflow: ellipsis;
        white-space: nowrap;
        overflow: hidden;
      }
    }
    .popup_close {
      position: absolute;
      z-index: 2;
      font-size: 20px;
      color: #fff;
      top: 10px;
      right: 10px;
      cursor: pointer;
    }
  }
  .popup_main {
    text-align: center;
    padding: 10px 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 80%;
    margin: 0 auto;
    .description {
      text-align: left;
    }
    .qrcode {
      height: 280px;
      margin-top: 5px;
      img {
        width: 100%;
        height: 100%;
        object-fit: contain;
        overflow: hidden;
        border-radius: 10px;
        box-shadow: 0 1px 0 .8px #f5f5f5;
      }
    }
    .el-button--danger {
      width: 180px;
      border: none;
      margin-top: 10px;
      border-radius: 10px;
      background: #f7575e;
    }
  }
}
</style>
