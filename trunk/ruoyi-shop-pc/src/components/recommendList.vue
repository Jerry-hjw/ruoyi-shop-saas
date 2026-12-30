<template>
  <div>
    <h1 class="h1">猜你喜欢</h1>
    <ShopListTypeOne
      :data="homeRecommendProduct"
      :layoutList="4"
    />
  </div>
</template>

<script>
import { getRecommendList } from "@/api/shop/index"

import ShopListTypeOne from "@/components/shopListTypeOne";

import { mapState, mapActions, store } from "vuex";

export default {
  name: 'recommendList',
  props: [],
  components: {
    ShopListTypeOne
  },
  computed: {
  },
  data() {
    return {
      homeRecommendProduct:[]
    }
  },
  async mounted() {
    this.getRecommendList()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    async getRecommendList() {
      const params = {
        "current_page": 1,
        "page_size": 4
      };
      this.loadingOpen();
      var response = await getRecommendList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.homeRecommendProduct = response.body.get_recommend_list;
      }
    },
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.h1{
  font-size: 20px;
  color: #000;
  margin-bottom: 15px;
}
</style>
