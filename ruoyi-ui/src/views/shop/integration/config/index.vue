<template>
  <div>
    <obtain-integration/>
    <consume-integration/>
    <br>
    <br>
  </div>
</template>

<script>
import ObtainIntegration from './components/obtain'
import ConsumeIntegration from './components/consume'

export default {
  name: 'orderSetting',
  components: {
    ObtainIntegration,    // 积分获取规则
    ConsumeIntegration    // 积分兑换规则
  }
}
</script>
