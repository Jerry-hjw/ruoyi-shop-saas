<template>
  <div>
    <el-form :model="dataForm"
             ref="dataForm"
             label-width="130px">

      <el-form-item label="模板名称"
                    prop="name"
                    :rules="[{ required: true, message: '模板名称不能为空'},{max:50,message: '模板名称不能超过50个字符'}]" style="margin-top: 10px">
        <el-input v-model="dataForm.name"
                  placeholder="模板名称" style="width: 200px"></el-input>
      </el-form-item>

      <el-form-item :label= "'默认运费(' + getShopCurrencyName() +')'"
                    prop="defaultFee"
                    :rules="[{required: true, message: '默认运费不能为空'}]" style="margin-top: 10px">
        <el-input-number :min="0" :max="10000" controls-position="right" v-model="dataForm.defaultFee"/>
        <el-button type="primary"
                   icon="el-icon-location-outline"
                   @click="addTransfee()" style="margin-left: 10px">点击添加可配送的区域和运费
        </el-button>
        <el-button type="primary" @click="handleSave">保 存</el-button>
      </el-form-item>
      <el-form-item label="收费方式"
                    prop="chargeType">
        <template>
          <el-radio-group v-model="dataForm.chargeWay">
            <el-radio :label="0" v-if="false">按件数</el-radio>
            <el-radio :label="1" v-if="false">按重量</el-radio>
            <el-radio :label="2" v-if="false">按体积</el-radio>
            <el-radio :label="3">按金额</el-radio>
          </el-radio-group>
        </template>
      </el-form-item>
      <el-table :data="dataForm.rule"
                border
                style="width: 100%;"
                :span-method="arraySpanMethod">
        <el-table-column header-align="center"
                         align="center"
                         width="450"
                         label="可配送区域">
          <template slot-scope="scope">
            <span v-if="!scope.row.cityList || !scope.row.cityList.length">请选择可配送区域</span>
            <span>
                <el-tag v-for="city in scope.row.cityList"
                        :key="city.id"
                >{{ city.label }}</el-tag>
            </span>
            <el-button
              type="text"
              size="small"
              @click="addOrUpdateHandle(`${scope.$index}`)"
            >编辑
            </el-button>
            <!--            <el-button-->
            <!--              type="text"-->
            <!--              size="small"-->
            <!--              @click="addHandle(`${scope.$index}`)"-->
            <!--            >添加</el-button>-->
            <!--            <el-button-->
            <!--              type="text"-->
            <!--              size="small"-->
            <!--              @click="deleteHandle(`${scope.$index}`)"-->
            <!--            >删除</el-button>-->
          </template>
        </el-table-column>
        <el-table-column header-align="center"
                         align="center"
                         :label="'最低价格(' + getShopCurrencyName() +')'"
                         v-if="dataForm.chargeWay === 3"
        >
          <template slot-scope="scope">
            <el-form-item :rules="[{ required: true, message: '最低价格不能为空'}]"
                          label-width="0px"
                          :prop="`rule.${scope.$index}.minAmount`">
              <el-input type="text"
                        v-model="scope.row.minAmount"></el-input>
            </el-form-item>
          </template>
        </el-table-column>
        <el-table-column header-align="center"
                         align="center"
                         :label="'最高价格(' + getShopCurrencyName() +')'"
                         v-if="dataForm.chargeWay === 3">
          <template slot-scope="scope">
            <el-form-item :prop="`rule.${scope.$index}.maxAmount`"
                          label-width="0px"
                          :rules="[{ required: true, message: '最高价格不能为空'}]">
              <el-input type="text"
                        v-model="scope.row.maxAmount"
              ></el-input>
            </el-form-item>
          </template>
        </el-table-column>
        <el-table-column header-align="center"
                         align="center"
                         :label="'运费(' + getShopCurrencyName() +')'"
                         v-if="dataForm.chargeWay === 3">
          <template slot-scope="scope">
            <el-form-item :prop="`rule.${scope.$index}.amountFee`"
                          label-width="0px"
                          :rules="[{ required: true, message: '运费不能为空'}]">
              <el-input type="text"
                        v-model="scope.row.amountFee"
              >
                <i v-if="scope.row.isShow" slot="suffix" class="el-input__icon el-icon-plus"
                   @click="addHandle(`${scope.$index}`)"></i>
                <i v-if="scope.row.isShow && dataForm.rule.length > 1" slot="suffix"
                   class="el-input__icon el-icon-minus" @click="deleteHandle(`${scope.$index}`)"></i>
              </el-input>
            </el-form-item>
          </template>
        </el-table-column>
      </el-table>
      <!--      <div style="margin-top: 20px;margin-left: 10px">-->
      <!--        <el-button type="primary"-->
      <!--                   icon="el-icon-location-outline"-->
      <!--                   @click="addTransfee()">点击添加可配送的区域和运费</el-button>-->
      <!--        <el-button type="primary" @click="handleSave">保 存</el-button>-->
      <!--      </div>-->
    </el-form>
    <el-dialog title="区域选择" :visible.sync="addOrUpdateVisible" width="500px" append-to-body @close="closeDialog">
      <el-form ref="form" label-width="120px">
        <el-form-item label="是否全国配送:" prop="type" v-if="!isDisable">
          <el-radio-group v-model="isNational">
            <el-radio
              :key="true"
              :label="true"
            >是
            </el-radio>
            <el-radio
              :key="false"
              :label="false"
            >否
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否全国配送:" prop="type" v-if="isDisable">
          <el-radio-group v-model="isNational" disabled>
            <el-radio
              :key="true"
              :label="true"
            >是
            </el-radio>
            <el-radio
              :key="false"
              :label="false"
            >否
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item size="mini" label="配送区域:" v-if="!isNational">
          <el-tree
            :data="areaData"
            show-checkbox
            :default-checked-keys="cityIdChecked"
            :default-expanded-keys="cityIdChecked"
            node-key="id"
            ref="tree"
            highlight-current
            :props="defaultProps">
          </el-tree>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {getArea, addTemplate, getTemplate, updateTemplate} from "@/api/shop/template";
  import Template from "./index";

  export default {
    components: {Template},
    name: 'TransportTemplate',
    data() {
      return {
        rowIndex: 0,
        pos: 0,
        isNational: false,
        isDisable: false,
        id: 0,
        spanArr: [],
        cityIdChecked: [],
        areaData: [],
        defaultProps: {
          children: 'children',
          label: 'label'
        },
        visible: false,
        addOrUpdateVisible: false,
        dataForm: {
          name: '',
          chargeWay: 3,
          rule: [{
            cityList: [],
            minAmount: 0,
            maxAmount: '不限',
            amountFee: 0,
            cityId: [],
            isNationalPart: true,
            isShow: false
          }],
          defaultFee: null
        },
        page: {
          total: 0, // 总页数
          currentPage: 1, // 当前页数
          pageSize: 10 // 每页显示多少条
        },
        editVisible: false,
        isNeedUseCache: true
      }
    },
    beforeRouteLeave(to, from, next) {
      if (to.name === 'Template') {
        to.meta.isUseCache = this.isNeedUseCache;
      }
      next();
    },
    activated() {
    },
    created() {
      this.id = this.$route.params.id;
      if (this.id !== 'null') {
        getTemplate(this.id).then(response => {
          this.dataForm = response.data;
          this.getSpanArr(this.dataForm.rule)
        })
      } else {
        this.getSpanArr(this.dataForm.rule)
      }
    },
    methods: {
      getSpanArr(data) {
        this.spanArr = [];
        for (let i = 0; i < data.length; i++) {
          if (i === 0) {
            this.spanArr.push(1);
            this.pos = 0
          } else {
            // 判断当前元素与上一个元素是否相同
            if (data[i].cityList && data[i].cityList.length != 0) {
              if (data[i].cityList[0].id === data[i - 1].cityList[0].id) {
                this.spanArr[this.pos] += 1;
                this.spanArr.push(0);
              } else {
                this.spanArr.push(1);
                this.pos = i;
              }
            } else {
              this.spanArr.push(1);
              this.pos = i;
            }
          }
        }
        for (let i = 0; i < this.spanArr.length; i++) {
          const num = parseInt(this.spanArr[i]);
          if (num == 1) {
            this.dataForm.rule[i].isShow = true;
          } else {
            if (num != 0) {
              this.dataForm.rule[i].isShow = false;
            } else {
              if (i < this.spanArr.length - 1) {
                const k = parseInt(this.spanArr[i + 1]);
                if (k == 0) {
                  this.dataForm.rule[i].isShow = false;
                } else {
                  this.dataForm.rule[i].isShow = true;
                }
              } else {
                this.dataForm.rule[i].isShow = true;
              }
            }
          }
        }
      },
      addHandle(rowIndex) {
        const copyDataRule = this.dataForm.rule;
        // this.dataForm.rule = [];
        const rule = [];
        // const j = parseInt(rowIndex) + parseInt(this.spanArr[rowIndex]) - 1;
        const j = parseInt(rowIndex);
        for (let i = 0; i < copyDataRule.length + 1; i++) {
          if (i <= j) {
            rule[i] = copyDataRule[i];
          } else {
            if (i == j + 1) {
              const city = copyDataRule[rowIndex].cityList;
              if (copyDataRule[j]) {
                let minAmount = copyDataRule[j].maxAmount;
                if (minAmount == '不限' || minAmount == undefined) {
                  minAmount = 0.00;
                }
                rule[i] = {cityList: city, minAmount: minAmount, maxAmount: '不限', amountFee: 0, isNationalPart: false};
              }
            } else {
              rule[i] = copyDataRule[i - 1];
            }
          }
        }
        this.dataForm.rule = rule;
        this.getSpanArr(this.dataForm.rule)
      },
      arraySpanMethod({row, column, rowIndex, columnIndex}) {
        if (columnIndex === 0) {
          const _row = this.spanArr[rowIndex];
          const _col = _row > 0 ? 1 : 0;
          return {
            rowspan: _row,
            colspan: _col
          }
        }
      },
      closeDialog() {
        this.$nextTick(function () {
          //Dom更新完毕
          this.$refs.tree.setCheckedKeys([]);
        });
        this.addOrUpdateVisible = false;
      },
      cancel() {
        this.$nextTick(function () {
          //Dom更新完毕
          this.$refs.tree.setCheckedKeys([]);
        });
        this.addOrUpdateVisible = false;
        this.isNational = false;
        this.isDisable = false;
      },
      handleSave() {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            for (let i = 0; i < this.dataForm.rule.length; i++) {
              const rule = this.dataForm.rule[i]
              if (rule.cityList.length === 0) {
                this.$message({
                  message: '请选择可配送区域',
                  type: 'error',
                  duration: 5000
                })
                return;
              }
              const point = /^[0-9]+.?[0-9]*$/;
              if (!point.test(rule.minAmount)) {
                this.$message({
                  message: '最低价格必须为数字',
                  type: 'error',
                  duration: 5000
                })
                return;
              }
              if (!point.test(rule.maxAmount) && '不限' != rule.maxAmount) {
                this.$message({
                  message: '最高价格必须为数字或者"不限"',
                  type: 'error',
                  duration: 5000
                })
                return;
              }
              if (!point.test(rule.amountFee)) {
                this.$message({
                  message: '运费必须为数字',
                  type: 'error',
                  duration: 5000
                })
                return;
              }
            }
            if (this.dataForm.id) {
              updateTemplate(this.dataForm).then(({data}) => {
                this.$message({
                  message: '修改成功',
                  type: 'success',
                  duration: 500,
                  onClose: () => {
                    this.addOrUpdateVisible = false
                    this.$router.go(-1);
                  }
                })
              })
            } else {
              addTemplate(this.dataForm).then(({data}) => {
                this.$message({
                  message: '保存成功',
                  type: 'success',
                  duration: 500,
                  onClose: () => {
                    this.isNeedUseCache = false;
                    this.addOrUpdateVisible = false
                    this.$route.meta.isUseCache = true;
                    this.$router.go(-1);
                  }
                })
              })
            }
          }
        })
      },
      submitForm() {
        this.addOrUpdateVisible = false;
        if (this.isNational) {
          this.dataForm.rule[this.rowIndex].cityList = [{id: -1, label: '全国配送'}];
          this.dataForm.rule[this.rowIndex].isNationalPart = true;
          this.isNational = false;
        } else {
          const checkedNode = this.$refs.tree.getCheckedNodes();
          let checkedNodeFormat = [];
          for (let i = 0; i < checkedNode.length; i++) {
            if (checkedNode[i].children && checkedNode[i].children.length != 0) {
              for (let j = 0; j < checkedNode[i].children.length; j++) {
                if (!checkedNode[i].children[j]) {
                  checkedNodeFormat.push(checkedNode[i].children[j])
                }
              }
            } else {
              checkedNodeFormat.push(checkedNode[i]);
            }
          }
          this.dataForm.rule[this.rowIndex].cityList = checkedNodeFormat;
          this.isNational = false;
        }
      },
      // 可配送区域和运费编辑
      addOrUpdateHandle(rowIndex) {
        getArea().then(response => {
          let b = false;
          this.areaData = response.data;
          this.cityIdChecked = [];
          this.rowIndex = rowIndex;
          for (let i = 0; i < this.dataForm.rule[rowIndex].cityList.length; i++) {
            this.cityIdChecked.push(this.dataForm.rule[rowIndex].cityList[i].id);
          }
          let city = [];
          for (let i = 0; i < this.dataForm.rule.length; i++) {
            if (i != rowIndex) {
              for (let j = 0; j < this.dataForm.rule[i].cityList.length; j++) {
                city.push(this.dataForm.rule[i].cityList[j].id);
              }
            }
          }
          ;
          for (let i = 0; i < this.cityIdChecked.length; i++) {
            if (-1 == this.cityIdChecked[i]) {
              this.isNational = true;
              this.isDisable = false;
              this.dataForm.rule[rowIndex].isNationalPart = true;
            }
          }
          for (let i = 0; i < city.length; i++) {
            if (-1 == city[i]) {
              b = true;
            }
          }
          if (b) {
            this.isDisable = true;
            this.isNational = false;
          } else {
            this.isDisable = false;
          }
          for (let i = 0; i < city.length; i++) {
            for (let j = 0; j < this.areaData.length; j++) {
              if (this.areaData[j].id == city[i]) {
                this.areaData[j].disabled = true;
                break;
              } else {
                for (let k = 0; k < this.areaData[j].children.length; k++) {
                  if (this.areaData[j].children[k].id == city[i]) {
                    this.areaData[j].children[k].disabled = true;
                    break;
                  } else {
                    for (let l = 0; l < this.areaData[j].children[k].children.length; l++) {
                      if (this.areaData[j].children[k].children[l].id == city[i]) {
                        this.areaData[j].children[k].children[l].disabled = true;
                        break;
                      }
                    }
                  }
                }
              }
            }
          }
          for (let i = 0; i < this.areaData.length; i++) {
            for (let j = 0; j < this.cityIdChecked.length; j++) {
              if (this.areaData[i].id == this.cityIdChecked[j]) {
                this.areaData[i].disabled = false;
                break;
              }
              if (this.areaData[i].children) {
                for (let k = 0; k < this.areaData[i].children.length; k++) {
                  if (this.areaData[i].children[k].id == this.cityIdChecked[j]) {
                    this.areaData[i].children[k].disabled = false;
                    break;
                  }
                  if (this.areaData[i].children[k].children) {
                    for (let l = 0; l < this.areaData[i].children[k].children.length; l++) {
                      if (this.areaData[i].children[k].children[l].id == this.cityIdChecked[j]) {
                        this.areaData[i].children[k].children[l].disabled = false;
                        break;
                      }
                    }
                  }
                }
              }
            }
          }
          this.addOrUpdateVisible = true
        })
      },
      // 添加运费项
      addTransfee() {
        this.editVisible = true;
        let maxAmount = this.dataForm.rule[this.dataForm.rule.length - 1].maxAmount;
        if (maxAmount == '不限') {
          maxAmount = 0.00;
        }
        this.dataForm.rule.push({
          cityList: [],
          minAmount: maxAmount,
          maxAmount: '不限',
          amountFee: 0,
          isNationalPart: false
        })
        this.getSpanArr(this.dataForm.rule);
      },
      // 删除运费项
      deleteHandle(rowIndex) {
        // this.dataForm.rule.splice(parseInt(rowIndex) +parseInt(this.spanArr[rowIndex]) - 1 , 1);
        this.dataForm.rule.splice(parseInt(rowIndex), 1);
        this.getSpanArr(this.dataForm.rule);
      },
      getShopCurrencyName() {
        if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
          return process.env.VUE_APP_BASE_CURRENCY;
        } else {
          return "元"
        }
      }
    }
  }
</script>
