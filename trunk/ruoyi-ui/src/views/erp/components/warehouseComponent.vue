<template>
  <div class="app-container" style="height:100%;">
  <el-form ref="form" :model="createForm"   :inline="true">
    <el-form-item label="仓库" prop="warehouseId" label-width="100px">
      <el-select v-model="createForm.warehouseId" placeholder="请选择仓库"  filterable @change="warehouseChange" >
        <el-option
          v-for="item in enableWarehouseIdOptions"
          :key="item.key"
          :label="item.value"
          :value="parseInt(item.key)">
          <span style="float: left">{{ item.value }}</span>
          <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
        </el-option>
      </el-select>
    </el-form-item>
    <el-form-item label="子仓库" prop="onlyWarehouseSubId" label-width="100px">
      <el-select v-model="createForm.onlyWarehouseSubId" placeholder="请选择子仓库"  filterable clearable>
        <el-option
          v-for="item in onlyWarehouseSubOptions"
          :key="item.key"
          :label="item.value"
          :value="parseInt(item.key)">
          <span style="float: left">{{ item.value }}</span>
          <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
        </el-option>
      </el-select>
    </el-form-item>
  </el-form>
  <div  class="dialog-footer">
    <el-button type="primary" @click="handleCurrentChange()" v-preventReClick >下一步</el-button>
    <el-button  @click="cancel()">取 消</el-button>
  </div>
  </div>
</template>

<script>
import {listWarehouseSub} from "@/api/erp/warehouseSub";
import {listWarehouse} from "@/api/erp/warehouse";

export default {
  name: "warehouseComponent",
  props: ['logo'],

  data() {
    return {
      createForm:{warehouseId:null,onlyWarehouseSubId:null},
      // 仓库ID字典
      warehouseIdOptions: [],
      enableWarehouseIdOptions: [],
      onlyWarehouseSubOptions:[],
      warehouseType:null,
      warehouseName:null,
      warehouseSubName:null,
      //仓库类型
      warehouseTypeOptions:[
        {
          value:0,
          label:'保税仓'
        },
        {
          value:1,
          label:'国内仓'
        },
        {
          value:2,
          label:'海外仓'
        }
      ],
      returnForm:{},
    }
  },
  created() {
    //获取仓库类型
    this.getDicts('sys_warehouse_type').then(response => {
      this.warehouseTypeOptions = response.data
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions)
    })
    this.reSet()

  },
  methods:{
    reSet(){
     this.createForm.warehouseId=null,
     this.createForm.onlyWarehouseSubId=null
    },

    getWarehouseOptions(warehouseTypeOptions) {
      var warehouseQueryParams = { pageNum: 0, pageSize: 99999999 }
      listWarehouse(warehouseQueryParams).then(response => {
        var warehouseList = response.rows
        var len = warehouseList.length
        var optionObj = null
        var optionArr = []
        var enableArr = []
        for (var i = 0; i < len; i++) {
          optionObj = {}
          optionObj.key = warehouseList[i].id
          optionObj.value = warehouseList[i].name
          optionObj.type = warehouseList[i].type
          for (var a = 0; a < warehouseTypeOptions.length; a++) {
            if (warehouseTypeOptions[a].dictValue == optionObj.type) {
              optionObj.typeName = warehouseTypeOptions[a].dictLabel
            }
          }
          if (warehouseList[i].status == 1) {//有效
            enableArr.push(optionObj)
          }
          optionArr.push(optionObj)
        }
        this.enableWarehouseIdOptions = enableArr
        this.warehouseIdOptions = optionArr
        this.getWarehouseSubOptions(this.warehouseIdOptions);
      })
    },

    warehouseChange(value) {
      console.log('warehouseChange value',value)
      let sLen = this.warehouseSubOptions.length
      this.onlyWarehouseSubOptions = []
      this.returnForm.onlyWarehouseSubId=null
      for (let i = 0; i < sLen; i++) {
        if (value == this.warehouseSubOptions[i].warehouseId) {
          this.onlyWarehouseSubOptions.push(this.warehouseSubOptions[i])
        }
      }

    },
    getWarehouseSubOptions(warehouseIdOptions) {
      let queryParam = {pageNum : 1, pageSize : 999999};
      listWarehouseSub(queryParam).then(response => {
        const warehouseSubList = response.rows;
        const len = warehouseSubList.length;
        let optionObj = null;
        const optionArr = [];
        this.warehouseSubOptions = [];
        if (len > 0) {
          for (let i = 0; i < len; i++) {
            optionObj = {};
            optionObj.key = warehouseSubList[i].id;
            optionObj.value = warehouseSubList[i].name;
            optionObj.warehouseId = warehouseSubList[i].warehouseId;
            for (let a = 0; a < warehouseIdOptions.length; a++) {
              if (warehouseIdOptions[a].key === warehouseSubList[i].warehouseId) {
                optionObj.typeName = warehouseIdOptions[a].value
              }
            }
            optionArr.push(optionObj);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },

    //获取仓库名字
    getWarehouseName(warehouseId,onlyWarehouseSubId){
      let wLen = this.enableWarehouseIdOptions.length
      for (let i = 0; i < wLen; i++) {
        if (warehouseId == this.enableWarehouseIdOptions[i].key) {
          this.warehouseType = this.enableWarehouseIdOptions[i].type
          this.warehouseName = this.enableWarehouseIdOptions[i].value
        }
      }
      let sLen = this.warehouseSubOptions.length
      for (let i = 0; i < sLen; i++){
        if (onlyWarehouseSubId == this.warehouseSubOptions[i].key) {
          this.warehouseSubName = this.warehouseSubOptions[i].value
        }
      }

    },

    handleCurrentChange() {
      if (this.createForm.warehouseId == null){
        this.msgInfo('请选择仓库。');
        return;
      }
      if (this.createForm.onlyWarehouseSubId == null){
        this.msgInfo('请选择子仓库。');
        return;
      }
      this.getWarehouseName(this.createForm.warehouseId,this.createForm.onlyWarehouseSubId)

      let data ={
        warehouseId:this.createForm.warehouseId ,
        warehouseName:this.warehouseName,
        warehouseSubId:this.createForm.onlyWarehouseSubId,
        warehouseSubName:this.warehouseSubName,
        warehouseType: this.warehouseType
      }
      console.log('handleCurrentChange',data)
      if (this.logo == 'constitute'){
        this.$emit("setWarehouse", data);
      }else {
       this.$emit("setWarehouseTwo",data)
      }

    },
    cancel(){
      let data = null
      if (this.logo == 'constitute') {
        this.$emit("setWarehouse", data);
      }else {
        this.$emit("setWarehouseTwo",data)
      }

    }


  },
}



</script>

<style scoped>
.dialog-footer{
  vertical-align:middle;
  text-align: center;
  line-height: 23px;
}
</style>
