<template> 
  <stock-in-detail :is-edit='false'></stock-in-detail>
</template>
<script>
  import StockInDetail from './components/StockInDetail'
  export default {
    name: 'addStockIn',
    components: { StockInDetail }
  }
</script>
<style scoped>
</style>