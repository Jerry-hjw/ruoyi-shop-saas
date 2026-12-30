<template> 
  <div>
  <el-dialog title="物流跟踪"
             :visible.sync="visible"
             :before-close="handleClose"
             width="40%">
    <el-steps direction="vertical"
              :active=logisticsList.length
              finish-status="success"
              space="50px">
      <el-step  v-for="item in logisticsList"
                :key="item.context"
                :title="item.context"
                :description="item.time"></el-step>
    </el-steps>
  </el-dialog>

    <el-dialog title="物流跟踪"
               :visible.sync="visibleList"
               :before-close="handleListClose"
               width="40%">
      <el-row>
        <template v-for="item in logisticsTrackingList" >
          <el-button @click="view(item)" v-if="item.nu && item.nu != null">{{item.nu}}</el-button>
        </template>
      </el-row>
    </el-dialog>

  </div>

</template>
<script>
  import Template from '@/views/shop/template/index'
  const defaultLogisticsList=[
    {context: '订单已提交，等待付款',time:null},
    {context: '订单付款成功,等待揽收',time:null}
  ];
  export default {
    name:'logisticsDialog',
    components: { Template },
    props: {
      value: Boolean,
      logisticsTrackingList:Array,
      currentOrder:Object
    },
    computed:{

    },
    watch:{
      logisticsTrackingList:function(newValue) {
        console.log("value：",newValue)
        this.showDialog(this.value)
      }
    },
    created() {

    },
    data() {
      return {
        logisticsList:[
          {context: '订单已提交，等待付款',time:null},
          {context: '订单付款成功,等待揽收',time:null}
        ],
        visible:false,
        visibleList:false,

      }
    },
    methods:{
      emitInput(val) {
        this.$emit('input', val)
      },
      handleClose(){
        this.visible=false;
        this.emitInput(false);
      },
      handleListClose(){
        this.visibleList=false;
        this.emitInput(false);
      },
      view(obj){
        this.pushData(obj);
        console.log("logisticsList",this.logisticsList)

        this.visibleList = false;
        this.visible = true;
      },
      showDialog(value){
        console.log("this.currentOrder：",this.currentOrder)
        if(value){
          this.logisticsList = [
            {context: '订单已提交，等待付款',time:this.currentOrder.createTime},
            {context: '订单付款成功,等待揽收',time:this.currentOrder.paymentTime}
          ];
          if(this.logisticsTrackingList.length == 1){
            this.pushData(this.logisticsTrackingList[0])
            this.visible = true;
          }else if(this.logisticsTrackingList.length > 1){
            this.visibleList = true;
          }else{
            this.visible = true;
          }
        }else{
          this.logisticsList = [
            {context: '订单已提交，等待付款',time:this.currentOrder.createTime},
            {context: '订单付款成功,等待揽收',time:this.currentOrder.paymentTime}
          ];
          this.visible = true;
        }
      },
      pushData(obj){
        console.log("sadsadsadsadsa:",obj)
        if(!obj.data || obj.data == null){
          return
        }
        let list = JSON.parse(obj.data);
        console.log("this.logisticsList:",typeof this.logisticsList)
        for(var i=0;i<list.length;i++){
          this.logisticsList.push({
            context: list[i].context,
            time:list[i].time
          })
        }
      }
    }
  }
</script>
<style scoped></style>


