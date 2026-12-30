<template>
  <div>
    <iframe
      class="iframe"
      :src="this.$route.query.link"
    />
  </div>
</template>

<script>

export default {
  name: 'externalLink',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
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
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.iframe{
  width:100%;
  height:600px;
  border:0px
}
</style>
