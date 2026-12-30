<template>
  <el-container class="grayBg">
    <el-header>
      <HeadM />
      <HeaderMenu />
    </el-header>
    <el-main>
      <router-view />
    </el-main>
    <Footer />
  </el-container>
</template>

<script>
import HeadM from "@/components/headM";
import HeaderMenu from "@/components/headerMenu";
import Footer from "@/components/footer";

import { mapState, mapActions, store } from "vuex";
export default {
  name: "RouteView",
  data() {
    return {
    };
  },
  components: { HeadM, Footer, HeaderMenu },
  computed: {
    
  },
  methods: {
    
  },
  watch: {
    
  }
};
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
.el-container::v-deep {
  min-height: 100%;
  .el-header {
    height: auto !important;
    padding: 0px;
    box-shadow: 0px 0px 3px #aaa;
    // z-index: 2;
  }
  .el-main {
    padding: 0px;
    min-height: calc(100vh - 578px);
    // z-index: 1;
    padding-top: 3px;
  }
  .el-footer {
    height: auto !important;
    padding: 0px;
  }
}
</style>
