<template>
  <div class="sidebar-logo-container" :class="{'collapse':collapse}" :style="{ backgroundColor: sideTheme === 'theme-dark' ? variables.menuBg : variables.menuLightBg }">
    <transition name="sidebarLogoFade">
      <router-link v-if="collapse" key="collapse" class="sidebar-logo-link" to="/">
        <img v-if="logo" :src="logo" class="sidebar-logo">
        <div class="text" v-else>
          <h1 class="sidebar-title" :style="{ color: sideTheme === 'theme-dark' ? variables.sidebarTitle : variables.sidebarLightTitle }">{{ title }} </h1>
          <p class="p1">{{ warehouseTypeName }}</p>
        </div>

      </router-link>
      <router-link v-else key="expand" class="sidebar-logo-link" to="/">
        <img v-if="logo" :src="logo" class="sidebar-logo">
        <div class="text">
          <h1 class="sidebar-title" :style="{ color: sideTheme === 'theme-dark' ? variables.sidebarTitle : variables.sidebarLightTitle }">{{ title }} </h1>
          <p class="p1">{{ warehouseTypeName }}</p>
        </div>
      </router-link>
    </transition>
  </div>
</template>

<script>
import logoImg from '@/assets/logo/logo.png'
import variables from '@/assets/styles/variables.scss'

export default {
  name: 'SidebarLogo',
  props: {
    collapse: {
      type: Boolean,
      required: true
    }
  },
  computed: {
    variables() {
      return variables;
    },
	sideTheme() {
      return this.$store.state.settings.sideTheme
    }
  },
  created() {
    this.setShopName() //设置商城名称
  },
  data() {
    return {
      title: '酒微仓管理系統',
      logo: logoImg,
      warehouseType: process.env.VUE_APP_PLATFORM_TYPE,
      warehouseTypeName:'',
    }
  },
  methods: {
    setShopName() {
      switch(this.warehouseType) {
        case 'SG':
          this.warehouseTypeName =  '新加坡商城';
          break;
        case 'CN':
          this.warehouseTypeName =  '国内商城';
          break;
        case 'PNH':
          this.warehouseTypeName =  '金边商城';
          break;
        default:
          this.warehouseTypeName =  '海外商城';
          break;
      }
    },
  }
}
</script>

<style lang="scss" scoped>
.sidebarLogoFade-enter-active {
  transition: opacity 1.5s;
}

.sidebarLogoFade-enter,
.sidebarLogoFade-leave-to {
  opacity: 0;
}

.sidebar-logo-container {
  position: relative;
  width: 100%;
  height: 50px;
  line-height: 50px;
  background: #2b2f3a;
  text-align: center;
  overflow: hidden;

  & .sidebar-logo-link {
    height: 100%;
    width: 100%;
    display: flex !important;;
    align-items: center;
    justify-content: center;
    & .sidebar-logo {
      width: 32px;
      height: 32px;
      vertical-align: middle;
      margin-right: 12px;
    }
    .text{
      display: flex;
      flex-flow: column;
      h1{
        line-height: 20px;
        height: 20px;
      }
      .p1{
        display: block;
        width: 100%;
        height: 14px;
        line-height: 14px;
        color: #fff;
        font-size: 12px;
        margin: 0;
        text-align: left;
      }
    }
    & .sidebar-title {
      display: inline-block;
      margin: 0;
      color: #fff;
      font-weight: 600;
      line-height: 50px;
      font-size: 14px;
      font-family: Avenir, Helvetica Neue, Arial, Helvetica, sans-serif;
      vertical-align: middle;
    }
  }

  &.collapse {
    .sidebar-logo {
      margin-right: 0px;
    }
  }
}
</style>
