<template>
  <div>
    <el-dialog :title="title" :visible.sync="open"  width="80%"  append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="auto" :inline="true" >
        <el-row>
          <el-form-item label="标题" prop="title">
            <template v-if="form.action === 'view' || form.action === 'approve'">
              <span class="mr20">{{form.title || '无'}}</span>
            </template>
            <template v-else>
              <el-input v-model="form.title" maxlength="200" style="width:500px;" placeholder="请输入标题"
                        :disabled="form.action === 'view' || form.action === 'approve'"
              />
            </template>
          </el-form-item>
          <!-- </el-row>
          <el-row> -->
          <el-form-item label="仓库类型" prop="warehouseType">
            {{formatWarehouseType(form.warehouseType)}}
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <template v-if="form.action === 'view' || form.action === 'approve'">
              {{form.remark || '无'}}
            </template>
            <template v-else>
              <el-input
                style="width:500px"
                type="textarea"
                :disabled="form.action === 'view' || form.action === 'approve'"
                v-model="form.remark"
                placeholder="请输入备注"
                maxlength="200"
                :autosize="{ minRows: 2, maxRows: 4}"
              />
            </template>

          </el-form-item>
        </el-row>
      </el-form>

      <div style="margin-top: 10px"></div>
      <el-button
        type="primary"
        icon="el-icon-plus"
        v-show="!(form.action === 'view' || form.action=== 'approve') && form.changePriceType!==1"
        size="mini"
        @click="handleStockOutAdd"
        v-hasPermi="['shop:changeProductPrice:add']"
      >新 增
      </el-button>
      <el-button
        type="warning"
        icon="el-icon-download"
        size="mini"
        v-show="form.action !== 'create'"
        @click="exportProducts"
      >导 出
      </el-button>
      <div style="margin-top: 10px"></div>
      <!--  添加修改或者是审批的弹框-->
      <el-table
        v-loading="loading"
        :data="tableData"
        @selection-change="handleSelectionChange"
        max-height="500"
        row-key="id"
        :default-expand-all="true"
        :tree-props="{children: 'compositeModelList'}"
      >
        <el-table-column label="商品编号" align="center" prop="productId" width="110">
        </el-table-column>
        <el-table-column label="商品" align="center" prop="productName">
          <template slot-scope="scope">
            <el-tag type="danger" size="mini" v-if="scope.row.isRemovable" style="margin-right:5px">复合商品</el-tag>
            <span>{{ scope.row.productName }}</span>
          </template>
        </el-table-column>

        <el-table-column label="规格" align="center" prop="skuName"  width="100">
          <template slot-scope="scope">
            {{scope.row.skuName}}
          </template>
        </el-table-column>
        <el-table-column label-class-name="deleteLine" label="零售价" align="center" prop="originalPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.originalPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.originalPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.originalPriceBefore>0">
                <s>{{sumPrice(scope.row.originalPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.originalPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.originalPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.originalPrice || 0,scope.row.originalPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.originalPrice || 0,scope.row.originalPriceBefore || 0),(scope.row.productNum || 1))}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="会员价" align="center" prop="price" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.price,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.price||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.priceBefore>0">
                <s>{{sumPrice(scope.row.priceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.price,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.priceBefore>0">
                <span :class="calculateTheDifference(scope.row.price || 0,scope.row.priceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.price || 0,scope.row.priceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="初级加盟价" align="center" prop="agentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.agentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.agentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.agentPriceBefore>0">
                <s>{{sumPrice(scope.row.agentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.agentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.agentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.agentPrice || 0,scope.row.agentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.agentPrice || 0,scope.row.agentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="高级加盟价" align="center" prop="secAgentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.secAgentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.secAgentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.secAgentPriceBefore>0">
                <s>{{sumPrice(scope.row.secAgentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.secAgentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.secAgentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.secAgentPrice || 0,scope.row.secAgentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.secAgentPrice || 0,scope.row.secAgentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="区域加盟价" align="center" prop="regionalAgentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.regionalAgentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.regionalAgentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.regionalAgentPriceBefore>0">
                <s>{{sumPrice(scope.row.regionalAgentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.regionalAgentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.regionalAgentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.regionalAgentPrice || 0,scope.row.regionalAgentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.regionalAgentPrice || 0,scope.row.regionalAgentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="省级加盟价" align="center" prop="provincialAgentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.provincialAgentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.provincialAgentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.provincialAgentPriceBefore>0">
                <s>{{sumPrice(scope.row.provincialAgentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.provincialAgentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.provincialAgentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.provincialAgentPrice || 0,scope.row.provincialAgentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.provincialAgentPrice || 0,scope.row.provincialAgentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="总部利润价" align="center" prop="totalProfitPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.totalProfitPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.totalProfitPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.totalProfitPriceBefore>0">
                <s>{{sumPrice(scope.row.totalProfitPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.totalProfitPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.totalProfitPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.totalProfitPrice || 0,scope.row.totalProfitPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.totalProfitPrice || 0,scope.row.totalProfitPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="总部利润" align="center" prop="totalProfit" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.totalProfit,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.totalProfit||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.totalProfitBefore>0">
                <s>{{sumPrice(scope.row.totalProfitBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.totalProfit,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.totalProfitBefore>0">
                <span :class="calculateTheDifference(scope.row.totalProfit || 0,scope.row.totalProfitBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.totalProfit || 0,scope.row.totalProfitBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="锚定币种" width="125" align="center" prop="exchangeCurrency"  />
        <el-table-column label="调价汇率（前）" width="125" align="center" prop="exchangeRateBefore"  />
        <el-table-column label="调价汇率（后）" width="125" align="center" prop="exchangeRateAfter"  />
        <el-table-column label="汇率浮动比例" width="125" align="center" prop="exchangeRateRatio"  />

        <el-table-column label="操作" align="center" width="160" >
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              v-if="form.action === 'create' || form.action === 'update'"
              @click="handleChangePriceForm(scope.row,scope.$index,'edit')"
            >修改
            </el-button>
            <el-button
              size="mini"
              type="danger"
              v-if="(form.action === 'create' || form.action === 'update')&& !scope.row.compositeProductId"
              @click="handleDeleteTable(scope.$index)"
            >删除
            </el-button>
            <el-button
              size="mini"
              type="primary"
              v-if="(form.action === 'approve' || form.action === 'view')"
              @click="handleChangePriceForm(scope.row,scope.$index,'view')"
            >查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer"  class="dialog-footer">
        <template v-if="form.action === 'create' || form.action === 'update'" >
          <el-button type="primary" @click="submitForm('form')" v-preventReClick :loading="submitLoading">保 存</el-button>
          <el-button @click="cancel">取 消</el-button>
        </template>
        <template v-if="form.status === 0 && form.action === 'approve' ">
          <el-button type="danger" @click="rejectForm" v-preventReClick>拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
          <el-button @click="cancel">取 消</el-button>
        </template>
      </div>
    </el-dialog>

    <!--选择商品    -->
    <el-dialog title="选择商品" :visible.sync="selectDialogVisible" append-to-body width="1500px">
      <detail-dialog  @setProduct="setProduct" :logo="productQueryParams"  v-bind:z-index="1"
      ></detail-dialog>
    </el-dialog>

    <!-- 单独调价单弹出框     -->
    <product-info v-if="productInfoVisible" :value="productInfoData" @setProductInfo="setProductInfo" @openClose="openClose">
    </product-info>
  </div>
</template>

<script>
import Template from "@/views/shop/template/index.vue";
import {
  addChangeProductPrice, exportChangeProductPriceDetail, getChangeProductPrice,
  updateChangeProductPrice,
  updateChangeProductPriceOrder
} from "@/api/shop/changeProductPrice";
import Dict from "@/views/system/dict/index.vue";
import priceChangeProductQuery from "@/views/erp/components/PriceChangeProductQuery.vue";
import changeProductPriceInfoDialog from "@/views/shop/changeProductPrice/changeProductPriceInfoDialog.vue";
import {toFixed} from "@/utils/common";
import {exportAdjust} from "@/api/erp/capitalDw";

export default {
  name: "ChangeProductPriceDialog",
  props: ['changePriceData'],
  components: {
    Dict,
    Template,
    'detail-dialog': priceChangeProductQuery,
    'product-info':changeProductPriceInfoDialog,
  },
  data() {
    return {
      title:'',
      open:false,
      // 遮罩层
      loading: true,
      //弹出框数据
      tableData: [],
      // 表单参数
      form: {
        id:null,
        title: null,
        status: null,
        changePriceType: null,
        warehouseType: null,
        remark:null,
      },
      selectDialogVisible: false,
      productInfoVisible:false,
      productQueryParams: {},
      submitLoading: false,
      productInfoData:{},
      //审核拒绝弹窗
      rejectVisible: false,
      // 表单校验
      rules: {
        title: [
          { required: true, message: '请输入标题', trigger: 'blur' }
        ],
      },
      //仓库类型字典
      warehouseTypeOptions: [],
      typeForm: {
        warehouseType: null
      },
    }
  },
  created() {
    console.log('changePriceData',this.changePriceData)
    this.getWarehouseOptions()
    this.initForm(this.changePriceData)
  },


  watch: {
    changePriceData(changePriceData, newval) {
      //监听传输过来的值
      this.initForm(this.changePriceData)
    },
  },
  methods: {
    formatWarehouseType(value){
      for(let i of this.warehouseTypeOptions){
        if(value === parseInt(i.dictValue)){
          return i.dictLabel
        }
      }
    },
    initForm(data){
      if (data) {
        if (data.action === 'create') {
          this.reset()
          this.title = '新增调价单'
          this.tableData = []
          this.form = { action: 'create', title: '', warehouseType: this.changePriceData.warehouseType }
          this.open = true
          this.loading = false
        }else{
          this.handleView(data.id,data.action)
        }
        this.open = true
      }

    },
    //获取仓库类型
    getWarehouseOptions() {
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

    // 取消按钮
    cancel() {
      this.open = false;
      this.$emit('backListView')
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        index:null,
        agentPrice: null,
        inPrice: null,
        originalPrice: null,
        price: null,
        productId: null,
        productName: null,
        productSn: null,
        productUnit: null,
        provincialAgentPrice: null,
        regionalAgentPrice: null,
        secAgentPrice: null,
        skuStockId: null,
        skuName: null,
        unitCost: null,
        priceBefore: null,
        originalPriceBefore: null,
        agentPriceBefore: null,
        secAgentPriceBefore: null,
        regionalAgentPriceBefore: null,
        provincialAgentPriceBefore: null,
        totalProfitPrice:null,
        totalProfitPriceBefore:null,
        totalProfit: null,
        totalProfitBefore: null,
        compositeModelList:[],
      }
      this.resetForm('form')
      this.resetForm('changePriceForm')
    },
    //批准
    storageForm() {
      this.approveStatus = 2
      this.id = this.form.id
      let params = {
        id: this.form.id,
        status : this.approveStatus,
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      updateChangeProductPriceOrder(params).then(response => {
        loading.close()
        this.msgSuccess('审核成功')
        this.open = false
        this.$emit('backListView')
      }).catch(() => {
        loading.close()
      })
    },
    //拒绝
    rejectForm() {
      this.id = this.form.id
      this.approveStatus = 1
      let params = {
        id: this.form.id,
        status: this.approveStatus,
        // rejectReason: this.form.rejectReason
      }
      updateChangeProductPriceOrder(params).then(response => {
        this.msgSuccess('拒绝成功')
        this.open = false
        //this.rejectVisible = false
        //this.getList()
        this.$emit('backListView')
      })
    },

    /** 新增按钮操作 */
    /* handleAdd() {
           this.reset()
           this.title = '新增调价单'
           this.tableData = []
           this.form = { action: 'create', title: '', warehouseType: this.changePriceData.warehouseType }
           this.open = true
           this.submitLoading = false
         //  this.selectWarehouseTypeOpen = false
     },*/
    handleView(id, action){
      // this.reset()
      // let that = this
      getChangeProductPrice(id).then(response => {
        console.log("response------------",response )
        this.form.id = id
        this.form.action =response.data.action
        this.form.title =response.data.title
        this.form.status =response.data.status
        this.form.remark =response.data.remark
        this.form.warehouseType =response.data.warehouseType
        this.form.changePriceType =response.data.changePriceType
        this.form.action = action
        console.log("this.form", this.form)
        this.tableData = response.data.detailList
        this.loading = false
        /*if(this.tableData) {
          this.form.warehouseType = this.tableData[0].warehouseType
        }*/

        if(action=='view'){
          this.title = '查看调价单: '  + id
        }else if(action=='approve'){
          this.title = '审核调价单: '  + id
        }else if(action =='update'){
          this.title = '修改调价单: '  + id
          // this.typeForm.warehouseType = response.data.warehouseType
        }
      })
    },
    handleStockOutAdd() {
      this.productQueryParams = { pageNum: 1, warehouseType: this.form.warehouseType }
      if (this.tableData && this.tableData.length > 0) {
        this.productQueryParams.tableDataList = this.tableData
      }
      this.selectDialogVisible = true
    },
    exportProducts(){
      console.log('form',this.form)
      const id= this.form.id
      this.$confirm('是否确认导出所有调价单商品数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportChangeProductPriceDetail(id);
      }).then(response => {
        this.download(response.msg);
      })
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    calculateTheDifference(val1,val2){
      return Number(val1) - Number(val2)
    },
    sumPrice(val1,val2){
      return Number(val1).toFixed(0)
    },
    handleChangePriceForm(row,index,action){
      if (row.type == null) {
        row.type = 0
      }

      this.productInfoData = {
        data:JSON.parse(JSON.stringify(row)),
        formType:action,
        warehouseType:this.form.warehouseType ,
        warehouseOptions:this.warehouseTypeOptions,
      };
      //this.productInfoIndex = index
      //打开调价单商品窗口
      this.productInfoVisible = true
    },
    handleDeleteTable(index) {
      this.$delete(this.tableData, index)
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          for(let i of this.tableData){
            if(!i.productId){
              this.$message('请选择商品')
              return false
            }
            /*if (i.totalProfit <= 0) {
              this.msgError(`商品：${i.productName} 的 总部利润价小于等于0!`)
              return false
            }*/

          }
          if(this.tableData.length<=0){
            this.$message('请选择商品')
            return false
          }
          if (this.form.title == 0) {
            this.msgError('标题不能为空！')
            return
          }
          var messageInner = '';
          for(let i of this.tableData){

            if(i.inPrice>0){
              if(i.provincialAgentPrice<i.inPrice){
                messageInner+=`商品：${i.productName} 的 省级加盟价小于最高进货价。</br>`
              }
            }
            if(i.compositeModelList && i.compositeModelList.length>0){
              for(let item of i.compositeModelList){
                if(item.inPrice>0){
                  if(this.sumPrice(item.provincialAgentPrice,item.productNum || 1)<item.inPrice){
                    messageInner+=`商品：${item.productName} 的 省级加盟价小于最高进货价。</br>`
                  }
                }
              }
            }
            if (Number(i.originalPrice) > 0 && Number(i.totalProfit>0)) {
              if (Number(i.originalPrice) < Number(i.totalProfit)) {
                messageInner+=`商品：${i.productName} 的 零售价小于总部利润。</br>`
              }
            }
          }
          if(messageInner){
            const strArr = Array.from(messageInner.split('</br>')).filter(v => v && v.trim())
            //创建vnode
            const h = this.$createElement;
            const arr = []
            strArr.forEach(str => {
              arr.push(h('span', {class: 'str-span'}, str))
            })

            this.$msgbox({
              title: '确认信息',
              message: h('p', {class: 'product-dom'}, arr),
              showCancelButton: true,
              customClass: 'my-message-box',
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              this.updateChangeProductPriceFunction()
            }).catch(() => {

            });
            
          }else{
            this.updateChangeProductPriceFunction()
          }
        }
      })
    },
    updateChangeProductPriceFunction(){

      this.tableData.map(item=>{
        console.log('item',item)
        item.distributorPromotion = item.tempDistributionForm;
      })

      this.form.productChangePriceModelList = this.tableData
      if (this.form.id != null) {
        updateChangeProductPrice(this.form).then(response => {
          this.msgSuccess('修改成功')
          this.open = false
          this.$emit('backListView')
        })
      } else {
        addChangeProductPrice(this.form).then(response => {
          this.msgSuccess('新增成功')
          this.open = false
          this.$emit('backListView')
        })
      }
    },

    openClose() {
      this.productInfoVisible = false
    },

    //获取商品和规格值
    setProduct(data){
      if(data){
        console.log('data',data)
        let that = this
        if (this.tableData && this.tableData.length>0){
          if (!Array.isArray(data)) {
            this.beforePrice(data)
            that.tableData.push(data)
          }else{
            data.forEach(item=>{
              console.log('item',item)
              if (!this.checkTableDataExist(this.tableData, item)) {
                this.beforePrice(item)
                that.tableData.push(item)
              }

            })
          }
        }else{
          this.tableData = []
          if (!Array.isArray(data)){
            this.beforePrice(data)
            that.tableData.push(data)
          }else{
            data.forEach(item=>{
              if (!this.checkTableDataExist(this.tableData, item)) {
                this.beforePrice(item)
                that.tableData.push(item)
              }
            })
          }

        }
      }
      this.selectDialogVisible = false
    },
    checkTableDataExist(tableDataList, data) {
      for (let i = 0;i <tableDataList.length; i++) {
        let record = tableDataList[i];
        if (data.skuStockId) {
          if (record.skuStockId == data.skuStockId && record.productId == data.productId) {
            return true;
          }
        } else {
          if (record.productId == data.productId) {
            return true;
          }
        }
      }
      return false;
    },
    beforePrice(data){
      data.priceBefore = data.price
      data.originalPriceBefore = data.originalPrice
      data.agentPriceBefore = data.agentPrice
      data.secAgentPriceBefore = data.secAgentPrice
      data.regionalAgentPriceBefore = data.regionalAgentPrice
      data.provincialAgentPriceBefore = data.provincialAgentPrice
      data.totalProfitPriceBefore = data.totalProfitPrice
      data.totalProfitBefore = data.totalProfit
    },

    setProductInfo(data) {
      if(data) {
        this.forTableData(data)
        this.productInfoVisible = false
      }

    },

    forTableData(obj) {
      this.tableData.map((item, index) => {
        //复合商品 套装
        if (obj.productType != 0 && item.productId == obj.productId) {
          this.$set(this.tableData, index, obj)
          //单品
        } else if (obj.productType == 0 && item.productId == obj.productId) {
          if (obj.skuStockId) {
            if (item.skuStockId == obj.skuStockId) {
              this.$set(this.tableData, index, obj)
            }
          } else {
            this.$set(this.tableData, index, obj)
          }
        }
      })
      let combinList = this.tableData.filter(item => (item.relateSkuStockId != null || item.relateProductId != null))
      if (combinList && combinList.length>0){
        combinList.map(item => {
          if (item.relateSkuStockId){
            if (item.relateSkuStockId == obj.skuStockId && obj.productId == item.relateProductId) {
              item.originalPrice = obj.originalPrice * item.combinQty;
              item.price = obj.price * item.combinQty;
              item.agentPrice = obj.agentPrice * item.combinQty;
              item.secAgentPrice = obj.secAgentPrice * item.combinQty;
              item.regionalAgentPrice = obj.regionalAgentPrice * item.combinQty;
              item.provincialAgentPrice = obj.provincialAgentPrice * item.combinQty;
              item.totalProfitPrice = obj.totalProfitPrice * item.combinQty;
              item.totalProfit = this.toFixedPrice(obj.totalProfit * item.combinQty,2)
              item.type = obj.type
            }
          }else{
            if (obj.productId == item.relateProductId) {
              item.originalPrice = obj.originalPrice * item.combinQty;
              item.price = obj.price * item.combinQty;
              item.agentPrice = obj.agentPrice * item.combinQty;
              item.secAgentPrice = obj.secAgentPrice * item.combinQty;
              item.regionalAgentPrice = obj.regionalAgentPrice * item.combinQty;
              item.provincialAgentPrice = obj.provincialAgentPrice * item.combinQty;
              item.totalProfitPrice = obj.totalProfitPrice * item.combinQty;
              item.totalProfit = this.toFixedPrice(obj.totalProfit * item.combinQty,2)
              item.type = obj.type
            }
          }
        })
      }
    },

    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },


  },

}
</script>

<style scoped  lang="scss">
@import url("../../../assets/styles/product-change.scss");
.el-dialog__body{
  height: 50vh;overflow: auto;
}
</style>
