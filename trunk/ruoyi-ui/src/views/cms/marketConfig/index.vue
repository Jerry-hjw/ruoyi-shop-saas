<template>
  <div class="app-container">
    <div>
      <el-form ref="elForm" size="medium" label-width="100px">
        <h3 class="text">{{$t('tablecol.cms_config_parking')}}</h3>
        <el-row type="flex" justify="start" align="top">
          <el-col :span="6" v-for="(obj, index) in this.parkingLotMaintainList">
            <el-form-item :label="obj.showName">
              <el-switch
                v-model="obj.status"
                @change='changeStatus($event, obj.item, index, "parkingLotMaintain")'/>
            </el-form-item>
          </el-col>
          <el-col :span="6"></el-col>
          <el-col :span="6"></el-col>
          <el-col :span="6"></el-col>
        </el-row>
      </el-form>
      <el-divider/>
      <el-form :model="defaultUnit" ref="elForm" size="medium" :inline="true" label-width="100px">
        <h3 class="text">{{$t('tablecol.cms_config_unit')}}</h3>
        <el-form-item :label="$t('tablecol.cms_config_defaultUnit')" prop="status">
          <el-select v-model="defaultUnit.item" :placeholder="$t('tablecol.common_choice')" filterable size="small">
            <el-option
              v-for="obj in defaultUnitConversionList"
              :key="obj.item"
              :label="obj.showName"
              :value="obj.item"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="mini" @click="changeDefaultUnit()" v-hasPermi="['cms:marketConfig:update']">{{$t('tablecol.common_sure')}}
          </el-button>
        </el-form-item>
        <el-row type="flex" justify="start" align="top">
          <el-col :span="6" v-for="(obj, index) in this.unitConversionList">
            <el-form-item :label="obj.showName">
              <el-switch
                v-model="obj.status"
                @change='changeStatus($event, obj.item, index, "unitConversion")'/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <el-divider/>

      <el-form ref="elForm" size="medium" label-width="100px">
        <h3 class="text">{{$t('tablecol.cms_config_price')}}</h3>
        <el-row type="flex" justify="start" align="top">
          <el-col :span="6" v-for="(obj, index) in this.priceList">
            <el-form-item :label="obj.showName">
              <el-switch
                v-model="obj.status"
                @change='changeStatus($event, obj.item, index, "price")'/>
            </el-form-item>
          </el-col>
          <el-col :span="6"></el-col>
          <el-col :span="6"></el-col>
          <el-col :span="6"></el-col>
        </el-row>
      </el-form>
      <el-divider/>
    </div>
  </div>
</template>
<script>
  import {getPage, changeSwitchStatus, changeDefaultUnit} from '@/api/cms/marketConfig'

  export default {
    components: {},
    data() {
      return {
        parkingLotMaintainList: [],
        defaultUnitConversionList: [],
        unitConversionList: [],
        priceList: [],
        defaultUnit: {
          item: ''
        }
      }
    },
    computed: {},
    watch: {},
    created() {
      this.initPage();
    },
    mounted() {
    },
    methods: {
      // 初始化頁面
      initPage() {
        this.loading = true;
        getPage().then(response => {
          // this.formData = response.data;
          this.parkingLotMaintainList = response.data.parkingLotMaintainList;
          let defaultUnitConversionList = [];
          let index = 0;
          let unitConversionList = response.data.unitConversionList;
          this.unitConversionList = unitConversionList;
          this.priceList = response.data.priceList;
          unitConversionList.filter((obj, i) => {
            if (obj.default) {
              this.defaultUnit.item = obj.item;
            }
            if (obj.status === true) {
              defaultUnitConversionList[index++] = obj;
            }
          });
          this.defaultUnitConversionList = defaultUnitConversionList;
          console.log('defaultUnitConversionList', defaultUnitConversionList);

          this.loading = false;
        });
      },
      changeStatus: function (newStatus, item, index, flag) {
        console.log("currItem :", this.defaultUnit.item);
        console.log("item :", item);

        let $that = this;

        let itemList;
        let errorMsg;
        if (flag === "parkingLotMaintain") {
          itemList = $that.parkingLotMaintainList;
          errorMsg = this.$t('tablecol.cms_config_parkingNoEmpty');
        } else if (flag === "price") {
          itemList = $that.priceList;
          errorMsg = this.$t('tablecol.cms_config_unitNoEmpty');
        } else {
          itemList = $that.unitConversionList;
          errorMsg = this.$t('tablecol.cms_config_priceNoEmpty');
        }

        let openNum = 0;
        // 至少要開啟一項
        if (newStatus === false) {
          // 1、關閉時才需要判斷是否全關
          // 2、全關 即 openNum == 0，時報錯誤
          itemList.filter((obj, i) => {
            if (obj.item !== item) {
              // console.log('item name : ' + obj.showName + '   ' + 'item status : ' + obj.status);
              if (obj.status === true) {
                openNum++;
              }
            }
          });
        }

        let infoMsg = newStatus ? this.$t('tablecol.cms_config_sureOpen') : this.$t('tablecol.cms_config_sureOpen');
        let isFilter = false;
        this.$confirm(infoMsg, this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function () {
          if (newStatus === false && openNum === 0) {
            isFilter = true;
            throw new Error()
          }
          if (item === $that.defaultUnit.item) {
            isFilter = true;
            errorMsg = this.$t('tablecol.cms_config_defaultNoClose');
            throw new Error()
          }
          return changeSwitchStatus(newStatus, item);
        }).then(() => {
          $that.msgSuccess(this.$t('tablecol.common_editSuc'));
          $that.initDefaultUnitList();
        }).catch(function () {
          if (isFilter) {
            $that.msgError(errorMsg);
          }
          let oldStatus = !newStatus;
          console.log('oldStatus : ' + oldStatus);
          console.log('newStatus : ' + newStatus);
          itemList[index].status = oldStatus;
        });

      },
      changeDefaultUnit: function () {
        changeDefaultUnit(this.defaultUnit.item).then(() => {
          this.initPage();
          this.msgSuccess(this.$t('tablecol.common_editSuc'));
        })
      },
      initDefaultUnitList() {
        let index = 0;
        let defaultUnitList = [];
        let unitConversionList = this.unitConversionList;
        for (let i = 0; i < unitConversionList.length; i++) {
          if (unitConversionList[i].status === true) {
            defaultUnitList[index++] = unitConversionList[i];
          }
        }
        this.defaultUnitConversionList = defaultUnitList;
      }
    }
  }
</script>

<style scoped>

  .text {
    width: 100%;
    font-size: 16px;
    font-family: "Microsoft YaHei";
    color: #01050e;
  }

  .el-form-item__label {
    color: #01050e;
  }

</style>
