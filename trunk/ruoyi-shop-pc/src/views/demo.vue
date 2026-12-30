<template>
  <div class="layout">
  </div>
</template>

<script>

export default {
  name: 'demo',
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
</style>
