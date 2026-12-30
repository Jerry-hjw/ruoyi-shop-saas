<template>
    <div class="app-container">
      <el-card class="card-box">
        <div slot="header">
          <span>{{pageTitle}}</span>
        </div>
        <el-dialog title="选择组装商品" :visible.sync="combinQueryVisible"  append-to-body width="50%"><!-- 组装单-->
          <ProductCombinComponents-dialog @setCombin="setCombin" :logo="form.warehouseType" v-bind:z-index="1" ref="warehouseQuery" />
        </el-dialog>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <el-form ref="form" :model="form" :rules="rules" :label-position="labelPosition"  >
              <el-row>
                <el-col :span="8">
                  <el-form-item label="仓库" prop="warehouseName" label-width="100px">
                    <el-input
                      disabled
                      style="max-width:300px;padding-right:10px"
                      v-model="form.warehouseName"
                      placeholder="请选择仓库"
                    />
                  </el-form-item>
                </el-col>

                <el-col :span="8">
                  <el-form-item label="子仓库" prop="warehouseSubName" label-width="100px">
                    <el-input
                      disabled
                      style="max-width:300px;padding-right:10px"
                      v-model="form.warehouseSubName"
                      placeholder="请选择子仓库"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row>
                <el-col :span="8">
                  <el-form-item label="商品" prop="combineName" label-width="100px">
                    <el-input
                      :disabled="type !='0' && type !='1' && type!='10' && type !='11'"
                      style="max-width:300px;padding-right:10px"
                      @focus="handleSelectCombineName()"
                      v-model="form.combineName"
                      placeholder="请选择商品"
                      prefix-icon="el-icon-search"
                    >
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item :label="constituteQtyLabel" prop="constituteQty" label-width="100px">
                    <el-input
                      :disabled="type !='0' && type !='1' && type!='10' && type !='11'"
                      style="max-width:300px;padding-right:10px"
                      v-model="form.constituteQty"
                      placeholder="请填写组装数量"
                    >
                    </el-input>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row>
                <el-col :span="8">
                  <el-form-item label="单位成本" prop="delivery" label-width="100px">
                    <el-input
                      :disabled="true"
                      style="max-width:300px;padding-right:10px"
                      v-model="form.unitCost"
                      placeholder="单位成本"
                    >
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="单位" prop="uintName" label-width="100px">
                    <el-input
                      :disabled="true"
                      style="max-width:300px;padding-right:10px"
                      v-model="form.uintName"
                      placeholder="请填单位"
                    >
                    </el-input>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row>
                <el-col :span="8">

                </el-col>
                <el-col :span="6">

                </el-col>
              </el-row>
            </el-form>
            <el-button
              type="primary"
              style="float: right;"
              @click="showRfidList()"
              v-preventReClick
               v-if="status ==1"
            >组装仓库商品</el-button>
            <br>
            <br>
            <br>
          </div>
        <!--                  //详细内容-->
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <el-table v-loading="loading" :data="constituteList" @selection-change="handleSelectionChange">
              <el-table-column type="selection" width="55" align="center" v-if="false"/>
              <el-table-column label="商品编号" align="center" prop="productId"/>
              <el-table-column label="商品名称" align="center" prop="productName" width="300px"/>
              <el-table-column label="规格" align="center" v-if="false" prop="skuId"/>
              <el-table-column label="规格" align="center" prop="skuName" :formatter="skuStockIdFormat"/>
              <el-table-column label="商品单位" align="center" prop="unitName"/>
              <el-table-column label="库存数量" align="center" prop="stockQty" v-if="isShowStock"/>
              <el-table-column label="组合数量" align="center" prop="unitQty">
                <template slot-scope="scope">
                  <el-input :disabled="true" v-model="scope.row.unitQty" @input="setUnitCost(scope.row)" placeholder="请输入内容"/>
                </template>
              </el-table-column>
              <el-table-column label="组装后库存" align="center" prop="difference" :formatter="differenceFormat" v-if="isShowStock"/>
              <el-table-column label="商品单位成本" align="center" prop="unitCost"/>
              <el-table-column label="成本" align="center" prop="totalCos" :formatter="totalCosFormat"/>
              <el-table-column label="操作" align="center"  >
                <template slot-scope="scope">
                  <el-button
                    size="mini"
                    type="text"
                    icon="el-icon-search"
                    v-if="status ==1"
                    @click="showProductRfid(scope.row)"
                    v-hasPermi="['erp:check:edit']"
                  >查看仓库商品列表
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

          </div>
        <div class="dialog-footer" v-if="type ==='0'  || type === '10' " style="text-align: center;margin-top: 20px">
          <el-button   type="primary" @click="submitForm('form')" v-preventReClick >保 存</el-button>
          <el-button   @click="cancel">取 消</el-button>
        </div>
        <div class="dialog-footer" v-if="type === '1' || type=== '11' " style="text-align: center;margin-top: 20px">
          <el-button   type="primary" @click="updateCombinForm('form')" v-preventReClick >保 存</el-button>
          <el-button   @click="cancel">取 消</el-button>
        </div>
        <div class="dialog-footer" v-if="type === '2'|| type === '12'" style="text-align: center;margin-top: 20px">
          <el-button   type="primary" @click="approvalCombinForm('form')" v-preventReClick >审 批 通 过</el-button>
          <el-button   type="danger" @click="rejectCombinForm">拒绝</el-button>
          <el-button   @click="cancel">取 消</el-button>
        </div>
      </el-card>

            <!-- 查看RFID列表 -->
      <el-dialog title="组装仓库商品列表" :visible.sync="rfidListOpen" append-to-body width="70%">
          <el-table v-loading="loading" :data="productRfidList">
<!--            <el-table-column label="RFID编码" align="center" prop="rfid"/>-->
            <el-table-column label="商品编码" align="center" prop="productCode"/>
            <el-table-column label="状态" align="center" prop="status" :formatter="warehouseProductsStatusFormat" />
            <el-table-column label="进仓单编号" align="center" prop="stockInId"/>
            <el-table-column label="进仓时间" align="center" prop="stockInTime">
              <template slot-scope="scope">
                <span>{{ parseTime(scope.row.stockInTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" align="center" prop="createTime">
              <template slot-scope="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
              </template>
            </el-table-column>
            <el-table-column label="更新时间" align="center" prop="updateTime">
              <template slot-scope="scope">
                <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center">
              <template slot-scope="scope">
                <el-button
                  size="mini"
                  type="text"
                  icon="el-icon-search"
                  @click="showConstituteRfid(scope.row)"

                  v-hasPermi="['erp:check:edit']"
                >查看仓库商品列表
                </el-button>
              </template>
            </el-table-column>
          </el-table>
      </el-dialog>

      <!-- 组装商品的RFID -->
      <el-dialog title="仓库商品列表" :visible.sync="isShowProductRfid" append-to-body width="70%">
        <product-rfid-components
          v-if="isShowProductRfid"
          type="constitute_product"
          :detail="detail"
        />
        <span slot="footer" class="dialog-footer"/>
      </el-dialog>

      <!-- 【单条】组装的RFID -->
      <el-dialog title="仓库商品列表" :visible.sync="isShowConstituteRfid" append-to-body width="80%">
        <product-rfid-components
          v-if="isShowConstituteRfid"
          type="constitute_set"
          :detail="detail"
          :constitute-id="constituteId"
          :constitute-warehouse-products-id="constituteWarehouseProductsId"
        />
        <span slot="footer" class="dialog-footer"/>
      </el-dialog>

    </div>
</template>


<script>
import {
  getByProductDatailCombin,
  addConstitute,
  updateConstitute,
  getConstituteDetail,
  approval,
  reject,
  destuffingApproval,
  getConstituteRfidList,
  getChangeConstituteDetail
} from '@/api/erp/constitute'
  import warehouseQuery from "@/views/erp/components/WarehouseQuery.vue";
  import productCombinComponents from "@/views/erp/components/ProductCombinComponents.vue";
  import {  WarehouseProductsStatusEnum } from '@/enums/erp/rfidEnum'
  import productRfidComponents from '@/views/erp/components/productRfidListComponents'
import {listWarehouseSub} from "@/api/erp/warehouseSub";
import {listWarehouse} from "@/api/erp/warehouse";

  export default {
    name: 'ConstituteDetails',
    components: {
      'ProductCombinComponents-dialog': productCombinComponents,
      productRfidComponents
    },
        data() {
            return {
              isShowStock: true,
              constituteWarehouseProductsId: null,
              constituteId: null,
              detail: {
                id: Number,
                productId: Number,
                productName: String,
                productSkuName: String,
                productCode: null,
              },
              isShowProductRfid: false,
              isShowConstituteRfid: false,
              pageTitle : '',
              constituteData:{},
              labelPosition: 'left',
              //table的值
              constituteList:[],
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
              //
              loading:'',
              constituteQtyLabel:'组装数量',
              //0代表创建，1修改，2审批
              type:0,
              // 0创建；1审批；2拒绝
              status:0,
              //控制仓库选择弹框
              warehouseQueryVisible:false,
              // 总条数
              total: 0,
              //
              handleSelectionChange:[],
              //仓库类型
              warehouseType:'',
              //组合商品弹框
              combinQueryVisible:false,
              queryParams: {
                productMainId:null,
                type:'',
                id:null,
                warehouseId:null,
                warehouseSubId:null,
              },
              form:{
                unitCost:0,
                uintId:'',
                warehouseId:null,
                warehouseSubId:null,
                warehouseName:'',
                warehouseSubName:'',
                constituteQty:0,
                combineName:'',
              },
              //表单验证
              rules:{
                warehouseName: [
                  { required: true, message: '请先选择仓库', trigger: 'change' }
                ],
                combineName: [
                  { required: true, message: '请先选择商品', trigger: 'change' }
                ],
                constituteQty:[
                  { required: true, message: '请输入组装数量', trigger: 'blur' },
                  {
                    pattern: /^[0-9]*[1-9][0-9]*$/,
                    message: '只能输入数字',
                    trigger: 'blur'
                  }
                ]
              },
              rfidListOpen: false,
              productRfidList:null
            };
        },

    beforeRouteLeave(to, from, next) {
      if (to.name === 'Constitute') {
        to.meta.isUseCache = true;
      }
      next();
    },
    created() {
      //获取仓库类型
      this.getDicts("sys_warehouse_type").then(response => {
        this.warehouseTypeOptions = response.data;
      });
      this.init()

    },
    activated() {
      this.init()
    },
    mounted() {

    },
        methods: {
          init() {
            console.log('this.$route.query',this.$route.query)
            this.isShowStock = true
            this.pageTitle = "组装单";
            this.pageTitle = this.$route.query.pageTitle;
            this.form.warehouseId = this.$route.query.warehouseId;
            this.form.warehouseSubId = this.$route.query.warehouseSubId;
            this.form.warehouseName = this.$route.query.warehouseName;
            this.form.warehouseSubName = this.$route.query.warehouseSubName;
            this.queryParams.warehouseId = this.$route.query.warehouseId;
            this.queryParams.warehouseSubId = this.$route.query.warehouseSubId;
            this.form.warehouseType = this.$route.query.warehouseType;
            this.queryParams.warehouseType = this.$route.query.warehouseType;

            this.status = this.$route.query.status
            console.info('created.. status ' + this.status);
              debugger
            if (this.$route.query.type != undefined && this.$route.query.type != '10' && this.$route.query.type != '0'){
              //this.$refs.form.resetFields();
              this.type = this.$route.query.type;
              this.form.id = this.$route.query.id;
              this.form.combineName = this.$route.query.productName;
              this.queryParams.productMainId = this.$route.query.combineId;
              this.form.uintId = this.$route.query.uintId;
              this.form.uintName = this.$route.query.unitName;
              this.form.unitCost = this.$route.query.unitCost;
              this.form.constituteQty = this.$route.query.constituteQty;
              this.queryParams.id = this.$route.query.id;

              this.queryParams.type = 1;

              this.getChangeDetailList()
              if (this.$route.query.type == '3') {
                this.isShowStock = false
              }

            } else if (this.$route.query.type == '0') {//创建
              this.$refs.form.resetFields();
              this.type = this.$route.query.type;//组装
              this.form.id = null;
              this.form.combineName = null;
              //this.queryParams.productMainId = null;
              this.form.uintId = null;
              this.form.uintName = null;
              this.form.unitCost = null;
              this.form.constituteQty = null;
             // this.form.warehouseType = null;
              this.queryParams.id = null;

              this.constituteList = [];

            }

            if (this.$route.query.type === '0'){
              this.constituteQtyLabel = '组装数量';
            }
            this.$forceUpdate()

          },
          showConstituteRfid(row) {

            this.resetRfidParams();

            this.detail.id = row.id
            this.detail.productId = row.productId
            this.detail.productName = this.form.combineName
            this.detail.productSkuName = null
            this.detail.productCode = row.productCode
            this.constituteWarehouseProductsId = row.id
            this.constituteId = Number(this.form.id)

            this.isShowConstituteRfid = true
          },
          showProductRfid(row) {
            this.resetRfidParams();
            this.detail.id = row.id
            this.detail.productId = row.productId
            this.detail.productName = row.productName
            this.detail.productSkuName = this.skuStockIdFormat(row)
            this.isShowProductRfid = true;
          },
          resetRfidParams() {
            this.detail.id = null
            this.detail.productId = null
            this.detail.productName = null
            this.detail.productSkuName = null
            this.detail.productCode = null
            this.constituteWarehouseProductsId = null
            this.constituteId = null
          },
            /** 查询服务器信息 */
            getList() {
              this.form.unitCost = 0;
              console.log('getList',this.queryParams)
              getByProductDatailCombin(this.queryParams).then(response => {
                    this.constituteList = response.rows;
                    this.total = response.total;
                    var totalCost = Number(0);
                    for (var i=0; i<this.constituteList.length;i++){
                      //this.form.unitCost = this.form.unitCost  + ((this.constituteList[i].unitQty *10) * (this.constituteList[i].unitCost * 10) / 100).toFixed(2);
                       totalCost += Number(this.constituteList[i].unitQty) * Number(this.constituteList[i].unitCost);
                    }
                    console.log('totalCost', totalCost);
                     this.form.unitCost = totalCost.toFixed(2);

                });
            },
          getDetailList() {
            this.form.unitCost = 0;
            var that = this;
            getConstituteDetail(this.queryParams).then(response => {
              that.constituteList = response.rows;
              that.total = response.total;
              var totalCost = Number(0);
              for (var i=0; i<that.constituteList.length;i++){
                  totalCost += Number(that.constituteList[i].unitQty) * Number(that.constituteList[i].unitCost);
              }
              console.log('totalCost', totalCost);
                that.form.unitCost = totalCost.toFixed(2);
            });
          },
          getChangeDetailList() {
            console.log('getChangeDetailList');
            this.form.unitCost = 0;
            let that = this;
            console.log('this.queryParams',this.queryParams)
            getChangeConstituteDetail(this.queryParams).then(response => {
              that.constituteList = response.rows;
              that.total = response.total;
              var totalCost = Number(0);
              for (var i=0; i<that.constituteList.length;i++){
                  totalCost += Number(that.constituteList[i].unitQty) * Number(that.constituteList[i].unitCost);
              }
              console.log('totalCost', totalCost);
              that.form.unitCost = totalCost.toFixed(2);
            });
          },
            //计算成本
            setUnitCost(row){
              this.form.unitCost = 0;
              var totalCost = Number(0);
              for (var i=0; i<this.constituteList.length;i++){
                  totalCost += Number(this.constituteList[i].unitQty) * Number(this.constituteList[i].unitCost);
              }
              console.log('totalCost', totalCost);
              this.form.unitCost = totalCost.toFixed(2);

            },
            //计算差异值
            differenceFormat(row){
              if (!this.form.constituteQty) {
                return ''
              }
              if (this.form.constituteQty == 0) {
                return ''
              }
              var difference = row.stockQty  - (row.unitQty * this.form.constituteQty);
              if ( difference !== 0){
                  row.difference = difference.toFixed(2);
                  return difference.toFixed(2);
              }else {
                row.difference = 0;
                return 0;
              }

            },
            //保存
            submitForm(form){
              if (this.form.constituteQty < 1) {
                this.msgError("组装数量不能小于1.")
                return;
              }

              this.$refs[form].validate((valid) => {
                if (valid){
                  if (this.constituteList){
                    for(var i=0;i<this.constituteList.length;i++){
                      if (this.constituteList[i].unitCost === 0){
                        this.msgError("商品编号为:["+ this.constituteList[i].productId+"]的商品，单位成本不能为空！")
                        return;
                      }

                      if (this.constituteList[i].stockQty == null  || this.constituteList[i].stockQty ===0
                          || (this.constituteList[i].difference != null && Number(this.constituteList[i].difference) < 0)) {
                            this.msgError("商品编号为:["+ this.constituteList[i].productId+"]的商品组装后库存不足！")
                            return;
                      }


                    }
                  }
                  let params = new FormData();
                  // let params = new URLSearchParams();
                  params.append('warehouseId', this.form.warehouseId);
                  params.append('warehouseSubId', this.form.warehouseSubId);
                  params.append('productId', this.queryParams.productMainId)
                  params.append('stock', this.form.constituteQty)
                  if (this.type === '10'){
                    params.append('type', 2)
                  }else {
                    params.append('type', 1)
                  }
                  if (this.form.uintId === null){
                    params.append('erpUnitId', '')
                  }else{
                    params.append('erpUnitId', this.form.uintId)
                  }

                  params.append('unitCost', this.form.unitCost)

                  var addObj = {warehouseId : this.form.warehouseId,
                    warehouseSubId : this.form.warehouseSubId,
                  productId : this.queryParams.productMainId,
                  stock :  this.form.constituteQty,
                  type : 1 ,
                  unitCost: this.form.unitCost};

                  if (this.form.uintId === null){
                    addObj.erpUnitId = '';
                  }else{
                    addObj.erpUnitId =  this.form.uintId;
                  }

                  var detailList = [];
                  var detailObj = null;
                  var listLen = this.constituteList.length;
                  for (var i=0;i<listLen;i++) {
                      detailObj = {productId: this.constituteList[i].productId,
                                   skuId: this.constituteList[i].skuId,
                                   stockQty: this.constituteList[i].stockQty,
                                   unitQty: this.constituteList[i].unitQty,
                                   erpUnitId: this.constituteList[i].erpUnitId,
                                   unitCost: this.constituteList[i].unitCost
                                  };

                      detailList.push(detailObj);

                  }
                  addObj.detailList = detailList;
                  params.append('productCombinDatailModel', JSON.stringify(detailList));
                  const loading = this.$loading({
                    lock: true,
                    text: 'Loading',
                    spinner: 'el-icon-loading',
                    background: 'rgba(0, 0, 0, 0.7)'
                  });
                  if (this.type === '10'){
                    addConstitute(addObj).then(response => {
                      loading.close();
                      this.msgSuccess("添加成功");
                      this.$router.push({
                        path: '/erp/dismounting/index',
                        query: {}
                      });
                    }).catch(() => {
                      loading.close();
                    });
                  }else {
                    addConstitute(addObj).then(response => {
                      loading.close();
                      this.msgSuccess("添加成功");
                      this.$router.push({
                        path: '/erp/constitute/index',
                        query: {}
                      });
                    }).catch(() => {
                      loading.close();
                    });
                  }
                }
              })
            },
          //修改
          updateCombinForm(form){
              if (this.form.constituteQty < 1) {
                this.msgError("组装数量不能小于1.")
                return;
              }
              console.log('updateCombinForm  ', this.constituteList);
            this.$refs[form].validate((valid) => {
              if (valid){
                if (this.constituteList){
                  for(var i=0;i<this.constituteList.length;i++){
                    if (this.constituteList[i].unitCost === 0){
                      this.msgError("商品编号为:["+ this.constituteList[i].productId+"]的商品，单位成本不能为空！")
                      return;
                    }
                    console.log('this.constituteList  ' + i, this.constituteList[i]);
                    if (this.constituteList[i].stockQty == null  || this.constituteList[i].stockQty ===0
                         || (this.constituteList[i].difference != null && Number(this.constituteList[i].difference) < 0)) {
                          this.msgError("商品编号为:["+ this.constituteList[i].productId+"]的商品组装后库存不足！")
                          return;
                    }
                  }
                }
                //let params = new URLSearchParams();
                let params = new FormData();
                params.append('id', this.form.id);
                params.append('warehouseId', this.form.warehouseId);
                params.append('productId', this.queryParams.productMainId)
                params.append('stock', this.form.constituteQty)
                if (this.form.uintId === null){
                  params.append('erpUnitId', '')
                }else{
                  params.append('erpUnitId', this.form.uintId)
                }
                params.append('unitCost', this.form.unitCost)

                var addObj = {id : this.form.id,
                     warehouseId : this.form.warehouseId,
                    productId : this.queryParams.productMainId,
                    stock :  this.form.constituteQty,
                    type : 1 ,
                    unitCost: this.form.unitCost};

                if (this.form.uintId === null){
                  addObj.erpUnitId = '';
                }else{
                  addObj.erpUnitId =  this.form.uintId;
                }

                var detailList = [];
                var detailObj = null;
                var listLen = this.constituteList.length;
                for (var i=0;i<listLen;i++) {
                    detailObj = {productId: this.constituteList[i].productId,
                                  skuId: this.constituteList[i].skuId,
                                  stockQty: this.constituteList[i].stockQty,
                                  unitQty: this.constituteList[i].unitQty,
                                  erpUnitId: this.constituteList[i].erpUnitId,
                                  unitCost: this.constituteList[i].unitCost
                                };

                    detailList.push(detailObj);

                }

                addObj.detailList = detailList;

                params.append('productCombinDatailModel', JSON.stringify(detailList));
                const loading = this.$loading({
                  lock: true,
                  text: 'Loading',
                  spinner: 'el-icon-loading',
                  background: 'rgba(0, 0, 0, 0.7)'
                });
                updateConstitute(addObj).then(response => {
                  loading.close();
                  this.msgSuccess("修改成功");
                  this.$router.push({
                    path: '/erp/constitute/index',
                    query: {}
                  });
                }).catch(() => {
                  loading.close();
                });
              }
            });
          },
          //拒绝
          rejectCombinForm(){
            let params = new URLSearchParams();
            params.append('id', this.form.id);
            if (this.type === '12'){
              params.append('type', 2);
              reject(params).then(response => {
                this.msgSuccess("拒绝成功");
                this.$router.push({
                  path: '/erp/dismounting/index',
                  query: {}
                });
              });
            }else {
              params.append('type', 1);
              reject(params).then(response => {
                this.msgSuccess("拒绝成功");
                this.$router.push({
                  path: '/erp/constitute/index',
                  query: {}
                });
              });
            }

          },
          //审批
          approvalCombinForm(){
            let params = new URLSearchParams();
            params.append('id', this.form.id);
            //params.append('productCombinDatailModel', JSON.stringify(this.constituteList));
            const loading = this.$loading({
              lock: true,
              text: 'Loading',
              spinner: 'el-icon-loading',
              background: 'rgba(0, 0, 0, 0.7)'
            });
            if (this.type === '12'){
              destuffingApproval(params).then(response => {
                loading.close();
                this.msgSuccess("审批成功!");
                this.$router.push({
                  path: '/erp/dismounting/index',
                  query: {}
                });
              }).catch(() => {
                loading.close();
              });
            } else {
              approval(params).then(response => {
                loading.close();
                this.msgSuccess("审批成功!");
                this.$router.push({
                  path: '/erp/constitute/index',
                  query: {}
                });
              }).catch(() => {
                loading.close();
              });
            }

          },
            //计算成本
            totalCosFormat(row){
              if (row.unitQty){
                return row.unitQty * row.unitCost;
              }else {
                return 0;
              }

            },
          //规格id字典翻译
          skuStockIdFormat(row, column){
            // return row.productSku[0].value;
            let sku='';
            if (row.skuName){
              if (row.skuName === null || row.skuName === '' ){
                return '';
              }
              let sp = JSON.parse(row.skuName);
              if (sp) {
                for (let i = 0; i < sp.length; i++) {
                  sku = sku + "   " + sp[i].key + ":" + sp[i].value;
                }
              }
              return sku;
            }else {
              return sku;
            }

          },
            /*//获取选择弹框返回信息
            setWarehouse(data){
              this.$refs.form.resetFields();
              this.constituteList = []
              this.form.warehouseType = data.type;
              this.form.warehouseName = data.name;
              this.form.warehouseId =data.id;
              this.queryParams.warehouseId = data.id;
              this.form.constituteQty = '';
              this.form.uintId = '';
              this.form.uintName ='';
              this.form.combineName = '';
              this.form.unitCost = null
              this.queryParams.productMainId = '';
              this.warehouseQueryVisible = false;
            },*/
          //获取套装信息
          setCombin(data){
            debugger
            this.form.constituteQty = data.stock;
            this.form.uintId = data.erpUnitId;
            if (data.unitName === null){
              this.form.uintName ='';
            }else {
              this.form.uintName = data.unitName;
            }

            this.form.combineName = data.productName;
            this.$refs.form.combineName = this.form.combineName,
            this.queryParams.productMainId = data.productId;


              if (this.queryParams.productMainId){
                this.queryParams.type = 1;
                this.form.unitCost = 0;
                this.getList();
              }
              this.combinQueryVisible = false;

          },
          //弹出套装商品
          handleSelectCombineName(){
              if (this.form.warehouseId){
                  this.combinQueryVisible = true;
              }
          },
          //取消返回组装单
          cancel(){
            if (this.type === '10' || this.type === '11' || this.type === '12'){
              this.$router.push({
                path: '/erp/dismounting/index',
                query: {}
              });
            }else {
              this.$router.push({
                path: '/erp/constitute/index',
                query: {}
              });
            }
          },

          //仓库弹框
          handleSelectWarehouse() {
            this.warehouseQueryVisible = true
          },
          showRfidList() {
            getConstituteRfidList({ constituteId: this.form.id, type: 1 }).then(response => {
              this.productRfidList = response.rows
              this.rfidListOpen = true
            })
          }, warehouseProductsStatusFormat(row) {
            console.log('warehouseProductsStatusFormat  :  ' + row.status)
            for (const o of WarehouseProductsStatusEnum) {
              if (o.code === row.status) {
                return o.name
              }
            }
          }
            // 打开加载层
            // openLoading() {
            //     this.loading = this.$loading({
            //         lock: true,
            //         text: "拼命读取中",
            //         spinner: "el-icon-loading",
            //         background: "rgba(0, 0, 0, 0.7)"
            //     });
            // }
        }
    };
</script>
<style lang="scss" scoped>
.el-form-item__content::v-deep{
  margin-right: 10px;
}
</style>
