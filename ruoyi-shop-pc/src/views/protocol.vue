<template>
  <div class="register">
    <div class="login_header">
      <div class="layout">
        <div class="login_header_left">
          <img
            src="~@/assets/logo/logo_index.png"
            alt=""
            @click="go('/')"
          >
          <div class="">{{ title | setTitle }}</div>
        </div>
      </div>

    </div>
    <div class="container">
      <p
        class="w-e-text hideOverflow"
        style="padding:10px;background: #fff;"
        v-html="content"
      />
    </div>
  </div>
</template>

<script>
import { getInfo } from '@/api/shop/login'
import { mapActions } from 'vuex'

export default {
  name: 'Register',
  components: {
  },
  filters: {
    setTitle(value) {
      switch (value) {
        case 'distributor.rules.content':
          return '分销商条款'
        case 'usage.rules.content':
          return '用户协议'
        case 'privacy.policy.content':
          return '隐私政策'
        case 'contact.us.content':
          return '关于酒微仓'
      }
    },
    formatDate(value) {
      if (value == null) {
        return '未设置'
      }
    }
  },
  props: [],
  data() {
    return {
      content: '',
      title: ''
    }
  },
  computed: {
  },
  async mounted() {
    const response = await getInfo({ content_type: this.$route.query.contentType })
    this.title = response.body.title
    this.content = response.body.content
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
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.login_header {
    box-shadow: 0px 0px 3px #aaa;
    .layout {
      padding: 10px 0;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .login_header_left {
      display: flex;
      align-items: center;
      font-size: 24px;
      font-weight: bold;
      img {
        height: 73px;
        margin-right: 20px;
        cursor: pointer;
      }
    }
    .login_header_right {
      font-size: 15px;
      color: #333;
      span {
        color: $redColor;
        cursor: pointer;
      }
    }
  }
  .container{
    width: 100%;
    max-width: 1200px;
    margin: 1px auto;
  }
</style>
