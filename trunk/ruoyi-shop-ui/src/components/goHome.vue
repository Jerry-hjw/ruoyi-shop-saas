<template>
  <div class="suspension_box">
    <div
      class="suspension"
      @click="onClick"
      @mousedown="down"
      @touchstart="down"
      @mousemove="move"
      @touchmove="move"
      @mouseup="end"
      @touchend="end"
      ref="fu"
    >
      <div class="goHome" @click="go('/')" v-show="!hidden">
        <i></i>
        首页
      </div>
      <div class="i_customerService" @click="customerService">
        <i></i>
        客服
      </div>
    </div>

    <div class="mypopup" v-show="show">
      <div class="popup_head">
        <!-- <div class="head_left">
          <img
            src="@/assets/icon/logo20220424001.png"
            alt="logo"
          />
        </div> -->
        <div class="head_main">
          <div class="head_title">酒微仓客服</div>
        </div>
        <div class="popup_close" @click="show = !show">
          <van-icon name="cross" />
        </div>
      </div>
      <div class="popup_main">
        <div class="description">
          <p>欢迎光临酒微仓！</p>
          <p>我们的服务时间：11:00 - 20:00</p>
          <p>扫码可添加您的专属客服，在线为您提供售前售后优质服务与高效的沟通！</p>
        </div>

        <div>
          <van-button type="danger" @click="toWechat" round block>联系客服</van-button>
        </div>

        <div class="qrcode">
          <img src="@/assets/kefu_img.jpg" alt="qrcode" />
        </div>

      </div>
    </div>

  </div>
</template>


<script>
export default {
  name: "goHome",

  mixins: [],

  components: {},

  props: {},

  data() {
    return {
      isLoading: false,
      flags: false, //控制使用
      position: {
        x: 0,
        y: 0,
      },
      nx: "",
      ny: "",
      dx: "",
      dy: "",
      xPum: "",
      yPum: "",
      hidden: false,
      show: false,
    };
  },

  computed: {},

  watch: {
    $route(to, form) {
      var hidddenList = ["index"];
      if (hidddenList.includes(to.name)) {
        this.hidden = true;
      } else {
        this.hidden = false;
      }
    },
  },

  created() {},

  mounted() {},

  destroyed() {},

  methods: {
    getCurrencyType() {
      return getCurrency();
    },
    back() {
      this.$router.back();
    },
    index() {
      this.$router.push("index");
    },
    go(page) {
      this.$router.push(page);
    },
    callback() {
      this.$router.go(-1);
    },
    showPopup() {
      this.show = true;
    },
    toWechat() {
      window.location.href = 'https://work.weixin.qq.com/kfid/kfc98d5352e4526979f'
    },
    onRefresh() {
      // window.location.reload();
      setTimeout((res) => {
        console.log(res);
        this.isLoading = false;
      }, 1000);
    },
    down() {
      this.flags = true;
      var touch;
      if (event.touches) {
        touch = event.touches[0];
      } else {
        touch = event;
      }
      this.position.x = touch.clientX;
      this.position.y = touch.clientY;
      this.dx = this.$refs.fu.offsetLeft;
      this.dy = this.$refs.fu.offsetTop;
    },
    move() {
      if (this.flags) {
        var touch;
        if (event.touches) {
          touch = event.touches[0];
        } else {
          touch = event;
        }
        this.nx = touch.clientX - this.position.x;
        this.ny = touch.clientY - this.position.y;
        this.xPum = this.dx + this.nx;
        this.yPum = this.dy + this.ny;
        let width = window.innerWidth - this.$refs.fu.offsetWidth; //屏幕宽度减去自身控件宽度
        let height = window.innerHeight - this.$refs.fu.offsetHeight; //屏幕高度减去自身控件高度
        this.xPum < 0 && (this.xPum = 0);
        this.yPum < 0 && (this.yPum = 0);
        this.xPum > width && (this.xPum = width);
        this.yPum > height && (this.yPum = height);
        // if (this.xPum >= 0 && this.yPum >= 0 && this.xPum<= width &&this.yPum<= height) {
        this.$refs.fu.style.left = this.xPum + "px";
        this.$refs.fu.style.top = this.yPum + "px";
        // }
        //阻止页面的滑动默认事件
        document.addEventListener(
          "touchmove",
          function () {
            // event.preventDefault();
          },
          false
        );
      }
    },
    //鼠标释放时候的函数
    end() {
      this.flags = false;
    },
    onClick() {
      //在这里我是作为子组件来使用的
      this.$emit("click");
    },
    customerService() {
      // _MEIQIA('showPanel');
      this.showPopup();
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
.goHome {
  background: #fff;
  width: 50px;
  height: 50px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-flow: column;
  font-size: 14px;
  color: #333;

  i {
    width: 20px;
    height: 20px;
    display: inline-block;
    background-image: url("~@/assets/icon/menu/icon_home_on.png");
    background-size: contain;
    background-repeat: no-repeat;
  }
}
.i_customerService {
  background: #fff;
  width: 50px;
  height: 50px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-flow: column;
  font-size: 14px;
  color: #333;
  border-top: 1px solid #ddd;
  i {
    width: 20px;
    height: 20px;
    display: inline-block;
    background-image: url("~@/assets/icon/icon_customerService.png");
    background-size: contain;
    background-repeat: no-repeat;
  }
}
.suspension {
  position: fixed;
  bottom: 120px;
  left: 15px;
  z-index: 99999;
  touch-action: none;
  text-align: center;
  display: inline-table;
  overflow: hidden;
  border-radius: 20px;
  box-shadow: 0 0 5px 0 #999;
}


//客服弹框相关

/deep/ .van-overlay {
  display: none;
}
/deep/ .van-popup.van-popup--center {
  box-shadow: 0 0 20px 10px #ccc;
  border-radius: 8px;
  overflow: hidden;

  .van-popup__close-icon--top-right {
    color: #fff;
    top: 10px;
    right: 10px;
  }
}
/deep/ .van-overflow-hidden {
  overflow: auto !important;
}
.suspension_box {
  position: relative;
}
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
    .van-button {
      width: 180px;
      border: none;
      margin-top: 10px;
      background: #f7575e;
    }
  }
}
</style>

