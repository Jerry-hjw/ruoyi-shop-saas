<!--
*@供应商价格对比
*@author
*@date 2022/9/29 11:45
-->
<template>
  <div class="app-container">
    <el-form :model="queryForm" ref="queryForm"  label-width="auto"   label-position="left" :inline="true" :rules="rules" class="demo-dynamic">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="采购币种" prop="currency">
            <el-select v-model="queryForm.currency" placeholder="请选择采购币种"  style="width: 150px"
                       @change="currencyChange"
            >
              <el-option
                v-for="item in currencyOptions"
                :key="item.currencyCode"
                :label="item.currencyName"
                :value="item.currencyCode"
              >
                <span style="float: left">{{ item.currencyName }}</span>
                <span style="float: right; color: #8492a6; font-size: 11px">{{ item.currencyCode }}</span>
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label='实时汇率' prop="exchangeRate">
            <el-input-number v-model="queryForm.exchangeRate" maxlength="20" placeholder="请输入汇率" :step="0.01" :precision="6"
                             @change="priceChange"
                             @blur="priceChange"
                             controls-position="right"
                             :max=99
            />
          </el-form-item>
        </el-col>

      </el-row>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="商品" prop="productName">
            <el-input placeholder="请选择商品" readonly style="cursor:pointer; width: 180px;"
                      @focus="handleSelectProduct" maxlength="50"  v-model="queryForm.productName">
              <i slot="suffix" class="el-input__icon el-icon-search" @click="handleSelectProduct"></i>
            </el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item>
            <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">对比</el-button>
            <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <el-form :model="form" ref="form"  label-width="auto"   label-position="left" :inline="true"  class="demo-dynamic">
      <el-row :gutter="20">
        <el-col :span="4">
          <el-form-item label="期酒价：" prop="enPrimeurPrice">
            {{form.enPrimeurPrice}}
          </el-form-item>
        </el-col>
        <el-col :span="4">
          <el-form-item label="移动平均价：" prop="unitCost">
            {{form.unitCost}}
          </el-form-item>
        </el-col >
        <el-col :span="4">
          <el-form-item label="最低采购价：" prop="minPrice">
            {{form.minPrice}}
          </el-form-item>
        </el-col>
        <el-col :span="4">
          <el-form-item label="最高采购价：" prop="maxPrice">
            {{form.maxPrice}}
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="4">
          <el-form-item label="库存：" prop="stockCountQty">
            {{form.stockCountQty}}
          </el-form-item>
        </el-col>
        <el-col :span="4">
          <el-form-item label="已采购数：" prop="purchaseQty">
            {{form.purchaseQty}}
          </el-form-item>
        </el-col>
        <el-col :span="4">
          <el-form-item label="在途数：" prop="deliveryQty">
            {{form.deliveryQty}}
          </el-form-item>
        </el-col>
        <el-col :span="4">
          <el-form-item label="规格：" prop="spData">
            {{form.spData}}
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <el-table  :data="tableData" style="width: 100%" border stripe>
      <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
      <el-table-column :label="beforePriceLabel" align="center" prop="beforePrice"/>
      <el-table-column :label="priceLabel" align="center" prop="price">
        <template slot-scope="scope">
          <span>{{ scope.row.price ||0}}</span>
        </template>
      </el-table-column>
      <el-table-column label="报价单编号" align="center" prop="quotationId"/>
      <el-table-column label="报价月份" align="center" prop="quotationMonth"/>
      <el-table-column label="有效期" align="center" prop="validDate">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.validDate, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryForm.pageNum"
      :limit.sync="queryForm.pageSize"
      @pagination="getList"
    />
    <br><br><br>

    <el-dialog title="选择商品" :visible.sync="selectDialogVisible" append-to-body width="1000px">
      <detail-dialog v-if="isMask" @setProduct="setProduct" :logo="productQueryParams"  v-bind:z-index="1"
      ></detail-dialog>
    </el-dialog>

    <!-- 选择仓库类型   -->
    <el-dialog title="选择仓库类型" :visible.sync="selectWarehouseTypeOpen" append-to-body width="360px">
      <el-form ref="typeForm" :model="typeForm" :rules="warehouseTypeRules">
        <el-form-item label="仓库类型" prop="warehouseType">
          <el-select v-model="typeForm.warehouseType" placeholder="请选择仓库类型">
            <el-option
              v-for="dict in warehouseTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer" style="text-align:center">
        <el-button @click="selectWarehouseTypeOpen = false">取 消</el-button>
        <el-button type="primary" @click="handleAdd()">下一步</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import supplierCompareProductQuery from "@/views/erp/components/supplierCompareProductQuery";
import {getCurrencies} from "@/api/tx/currency";
import {listSupplierForOptions} from "@/api/erp/supplier";
import {getSupplierCompareProductDetail, getSupplierCompareProductList} from "@/api/shop/changeProductPrice";
import Template from "@/views/shop/template";

export default {
  name: "supplierCompare",
  props: {},
  components: {
    Template,
    'detail-dialog': supplierCompareProductQuery,
  },
  data() {

    let checkExchangeRate = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('汇率不能为空'))
      } else if (isNaN(value)) {
        callback(new Error('汇率只能输入数字'))
      } else if (value <= 0) {
        callback(new Error('汇率不能小于0或等于0'))
      } else {
        callback()
      }
    }
    return {
      //仓库类型字典
      warehouseTypeOptions: [],
      typeForm: {
        warehouseType: null
      },
      warehouseTypeRules: {
        warehouseType: [
          { required: true, message: '仓库类型不能为空', trigger: 'change' }
        ]
      },
      queryForm:{
        pageSize: 10,
        pageNum: 1 ,
        productId :null ,
        currency:null ,
        exchangeRate: 1 ,
        skuStockId:null,
      },
      selectDialogVisible:false ,
      isMask:false ,
      supplierData: [] ,
      open:false ,
      currencyOptions: null,
      productQueryParams: {},
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 遮罩层
      loading: true,
      //供应商列表
      supplierOptions: [],
      form:{},
      tableData:[],
      beforePriceLabel: '',
      priceLabel: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? `报价（${localStorage.getItem("currencyName")}）` : '报价（人民币）',
      selectWarehouseTypeOpen:false,
      rules:{
        exchangeRate: [
          {validator: checkExchangeRate, trigger: 'blur'}
        ],
      }

    }
  },
  created() {
   // this.getList()
    this.getWarehouseTypeList()
    this.getCurrencyOptions()
    this.getSupplierListOptions()
    this.resetQuery()
  },
  methods: {
    getList(){
      if (!this.queryForm.currency || this.queryForm.currency == '') {
        this.msgError("请选择采购币种")
        return
      }
      if (!this.queryForm.productId || this.queryForm.productId == '') {
        this.msgError("请选择商品")
        return
      }
    this.queryForm.warehouseType = this.typeForm.warehouseType
      let that = this
      that.resetForm('form')
      that.tableData = []
      console.log('this.queryForm',this.queryForm)
      getSupplierCompareProductDetail(this.queryForm).then(response=>{
        that.form = response.data
        that.tableData = response.data.quotationList
        that.priceChange()
      })

    },
    //供应商码值转换字符
    supplierIdFormat(row, column) {
      if (this.supplierOptions) {
        let len = this.supplierOptions.length
        for (let i = 0; i < len; i++) {
          if (this.supplierOptions[i].id === row.supplierId) {
            return this.supplierOptions[i].name
          }
        }
        return row.supplierId
      }
      return ''
    },
    priceChange() {
      if (this.queryForm.exchangeRate && this.queryForm.exchangeRate>0 && this.tableData && this.tableData.length > 0) {
        this.tableData.map(item=>{
          if (item.beforePrice > 0) {
            item.price = Number(item.beforePrice * this.queryForm.exchangeRate).toFixed(2);
          }
        });
      }

    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryForm.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.resetForm('form')
      this.tableData = []
      this.beforePriceLabel= '报价'
     // this.handleQuery()
    },
    cleanValue(value) {
      this.queryForm.id = value.replace(/[^\d]/g, '')
      return value.replace(/[^\d]/g, '')
    },
    getWarehouseTypeList() {
      //获取仓库类型
      this.getDicts('sys_warehouse_type').then(response => {
        this.warehouseTypeOptions = response.data
        if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
          this.warehouseTypeOptions = this.warehouseTypeOptions.filter((item) => {
            if (item.dictValue === "2") {
              return true;
            }
          })
        } else {
          this.warehouseTypeOptions = this.warehouseTypeOptions.filter((item) => {
            if (item.dictValue !== "2") {
              return true;
            }
          })
        }
      })
    },
    //下一步选择商品
    handleAdd() {
      this.$refs['typeForm'].validate(valid => {
        if (valid) {
          this.productQueryParams.warehouseType = this.typeForm.warehouseType
          this.form.warehouseType = this.typeForm.warehouseType
          this.selectDialogVisible = true;
          this.isMask = true

        }
      })

    },
    //选择仓库
    handleSelectProduct() {
      this.selectWarehouseTypeOpen = true
      this.$nextTick(() => {
        this.$refs['typeForm'].resetFields()
      })
    },
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data
      })
    },
    currencyChange() {
      if (this.queryForm.currency) {
        for (const o of this.currencyOptions) {
          if (String(o.currencyCode.trim()) === String(this.queryForm.currency.trim())) {
            this.beforePriceLabel = '报价（' + o.currencyName + '）'
            return
          }
        }
      }else {
        this.beforePriceLabel = '报价'
      }
    },
    getSupplierListOptions() {
      listSupplierForOptions().then(response => {
        const list = response.rows
        const len = list.length
        let supplier = {}
        for (let i = 0; i < len; i++) {
          supplier = list[i]
          this.supplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name})
          /*if (supplier.status === 1) {
            this.enableSupplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name})
          }*/
        }
      })
    },
    //获取商品和规格值
    setProduct(data) {
      if(data){
        console.log('data',data)
        this.queryForm.productId  = data.productId
        this.queryForm.productName  = data.productName
        this.queryForm.skuStockId  = data.skuStockId
      }
      this.selectDialogVisible = false
      this.selectWarehouseTypeOpen = false

    },
  },
}
</script>

<style scoped>

</style>
