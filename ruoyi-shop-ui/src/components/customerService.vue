<template>
  <div class="customerService" @click="customerService"></div>

</template>


<script>
  import {getCurrency} from "@/api/api"

export default {

  name: 'CustomerService',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
    }
  },

  computed: {},

  watch: {},

  created() {

  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    back () {
      this.$router.back()
    },
    index(){
      this.$router.push("index");
    },
    go(page) {
      this.$router.push(page);
    },
    customerService(){
      _MEIQIA('showPanel');
    }
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
</style>

