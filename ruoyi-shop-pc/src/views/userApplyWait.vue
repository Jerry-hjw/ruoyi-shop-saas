<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div>
          <i class="el-icon-success icon-success" />
          <p class="p1">您的申请已提交，请耐心等待审核</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { mapActions } from 'vuex'

export default {
  name: 'UserOrder',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {

    }
  },
  computed: {
  },
  watch: {

  },
  async mounted() {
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
    },
    async getOrder(index, status) {
      const route = this.$route
      const path = route.path
      const query = { type: index }
      this.status = status
      this.active = index
      this.$router.replace({ path, query })
      // await this.onLoadOrderList()
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    display: flex;
    justify-content: center;
    align-items: center;
    text-align: center;
    .p1{
      font-size: 18px;
    }
  }
  .icon-success{
    color: #3cc56d;
    font-size: 80px;
    margin-bottom: 10px;
  }
}
</style>
