<!--<template>-->
<!--  <div>-->
<!--    <el-form ref="elForm" size="medium" label-width="100px">-->
<!--      <h3 class="text">停車場空位維護</h3>-->
<!--      <el-row type="flex" justify="start" align="top">-->
<!--        <el-col :span="6" v-for="(obj, index) in this.parkingLotMaintainList">-->
<!--          <el-form-item :label="obj.showName">-->
<!--            <el-switch-->
<!--              v-model="obj.status"-->
<!--              @change='changeStatus($event, obj.item, index, "parkingLotMaintain")'/>-->
<!--          </el-form-item>-->
<!--        </el-col>-->
<!--        <el-col :span="6"></el-col>-->
<!--        <el-col :span="6"></el-col>-->
<!--        <el-col :span="6"></el-col>-->
<!--      </el-row>-->
<!--    </el-form>-->
<!--    <el-divider/>-->
<!--    <el-form :model="defaultUnit" ref="elForm" size="medium" :inline="true" label-width="100px">-->
<!--      <h3 class="text">單位轉換維護</h3>-->
<!--      <el-form-item label="默認單位" prop="status">-->
<!--        <el-select v-model="defaultUnit.item" placeholder="请选择默認單位" filterable size="small">-->
<!--          <el-option-->
<!--            v-for="obj in defaultUnitConversionList"-->
<!--            :key="obj.item"-->
<!--            :label="obj.showName"-->
<!--            :value="obj.item"-->
<!--          />-->
<!--        </el-select>-->
<!--      </el-form-item>-->
<!--      <el-form-item>-->
<!--        <el-button type="primary" size="mini" @click="changeDefaultUnit()" v-hasPermi="['cms:marketConfig:update']">確定-->
<!--        </el-button>-->
<!--      </el-form-item>-->
<!--      <el-row type="flex" justify="start" align="top">-->
<!--        <el-col :span="6" v-for="(obj, index) in this.unitConversionList">-->
<!--          <el-form-item :label="obj.showName">-->
<!--            <el-switch-->
<!--              v-model="obj.status"-->
<!--              @change='changeStatus($event, obj.item, index, "unitConversion")'/>-->
<!--          </el-form-item>-->
<!--        </el-col>-->
<!--      </el-row>-->
<!--    </el-form>-->
<!--    <el-divider/>-->

<!--    <el-form ref="elForm" size="medium" label-width="100px">-->
<!--      <h3 class="text">價格圖表維護</h3>-->
<!--      <el-row type="flex" justify="start" align="top">-->
<!--        <el-col :span="6" v-for="(obj, index) in this.priceList">-->
<!--          <el-form-item :label="obj.showName">-->
<!--            <el-switch-->
<!--              v-model="obj.status"-->
<!--              @change='changeStatus($event, obj.item, index, "price")'/>-->
<!--          </el-form-item>-->
<!--        </el-col>-->
<!--        <el-col :span="6"></el-col>-->
<!--        <el-col :span="6"></el-col>-->
<!--        <el-col :span="6"></el-col>-->
<!--      </el-row>-->
<!--    </el-form>-->
<!--    <el-divider/>-->
<!--  </div>-->
<!--</template>-->

<!--<script>-->
<!--  import {changeSwitchStatus, changeDefaultUnit} from '@/api/cms/marketConfig'-->

<!--  export default {-->
<!--    name: 'MaintainItem',-->
<!--    props: {-->
<!--      parkingLotMaintainList: {-->
<!--        type: Array,-->
<!--        required: true-->
<!--      },-->
<!--      unitConversionList: {-->
<!--        type: Array,-->
<!--        required: true-->
<!--      },-->
<!--      defaultUnitConversionList: {-->
<!--        type: Array,-->
<!--        required: true-->
<!--      },-->
<!--      priceList: {-->
<!--        type: Array,-->
<!--        required: true-->
<!--      },-->
<!--      defaultUnit: {-->
<!--        type: Object,-->
<!--        required: true-->
<!--      }-->
<!--    },-->
<!--    data() {-->
<!--      return {}-->
<!--    },-->
<!--    created() {-->
<!--    },-->
<!--    mounted() {-->
<!--    },-->
<!--    methods: {-->
<!--      changeStatus: function (newStatus, item, index, flag) {-->
<!--        console.log("currItem :", this.defaultUnit.item);-->
<!--        console.log("item :", item);-->

<!--        let $that = this;-->

<!--        let itemList;-->
<!--        let errorMsg;-->
<!--        if (flag === "parkingLotMaintain") {-->
<!--          itemList = $that.parkingLotMaintainList;-->
<!--          errorMsg = "停車場空位維護至少開啟一項";-->
<!--        } else if (flag === "price") {-->
<!--          itemList = $that.priceList;-->
<!--          errorMsg = "價格圖表維護維護至少開啟一項";-->
<!--        } else {-->
<!--          itemList = $that.unitConversionList;-->
<!--          errorMsg = "單位轉換維護至少開啟一項";-->
<!--        }-->

<!--        let openNum = 0;-->
<!--        // 至少要開啟一項-->
<!--        if (newStatus === false) {-->
<!--          // 1、關閉時才需要判斷是否全關-->
<!--          // 2、全關 即 openNum == 0，時報錯誤-->
<!--          itemList.filter((obj, i) => {-->
<!--            if (obj.item !== item) {-->
<!--              // console.log('item name : ' + obj.showName + '   ' + 'item status : ' + obj.status);-->
<!--              if (obj.status === true) {-->
<!--                openNum++;-->
<!--              }-->
<!--            }-->
<!--          });-->
<!--        }-->

<!--        let infoMsg = newStatus ? '是否確認開啟' : '是否確認關閉';-->
<!--        let isFilter = false;-->
<!--        this.$confirm(infoMsg, this.$t('tablecol.common_warning'), {-->
<!--          confirmButtonText: this.$t('tablecol.common_sure'),-->
<!--          cancelButtonText: this.$t('tablecol.common_cancel'),-->
<!--          type: "warning"-->
<!--        }).then(function () {-->
<!--          if (newStatus === false && openNum === 0) {-->
<!--            isFilter = true;-->
<!--            throw new Error()-->
<!--          }-->
<!--          if (item === $that.defaultUnit.item) {-->
<!--            isFilter = true;-->
<!--            errorMsg = '默認單位不能關閉';-->
<!--            throw new Error()-->
<!--          }-->
<!--          return changeSwitchStatus(newStatus, item);-->
<!--        }).then(() => {-->
<!--          $that.msgSuccess('修改成功');-->
<!--          $that.initDefaultUnitList();-->
<!--        }).catch(function () {-->
<!--          if (isFilter) {-->
<!--            $that.msgError(errorMsg);-->
<!--          }-->
<!--          let oldStatus = !newStatus;-->
<!--          console.log('oldStatus : ' + oldStatus);-->
<!--          console.log('newStatus : ' + newStatus);-->
<!--          itemList[index].status = oldStatus;-->
<!--        });-->

<!--      },-->
<!--      changeDefaultUnit: function () {-->
<!--        changeDefaultUnit(this.defaultUnit.item).then(() => {-->
<!--          this.$parent.initPage();-->
<!--          this.msgSuccess("修改成功");-->
<!--        })-->
<!--      },-->
<!--      initDefaultUnitList() {-->
<!--        let index = 0;-->
<!--        let defaultUnitList = [];-->
<!--        let unitConversionList = this.unitConversionList;-->
<!--        for (let i = 0; i < unitConversionList.length; i++) {-->
<!--          if (unitConversionList[i].status === true) {-->
<!--            defaultUnitList[index++] = unitConversionList[i];-->
<!--          }-->
<!--        }-->
<!--        this.defaultUnitConversionList = defaultUnitList;-->
<!--      }-->
<!--    }-->
<!--  }-->
<!--</script>-->
