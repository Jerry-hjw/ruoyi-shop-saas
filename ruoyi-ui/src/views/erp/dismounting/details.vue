<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>拆装单</span>
                    </div>
<!--                  <el-dialog title="选择仓库" :visible.sync="warehouseQueryVisible"  append-to-body width="50%" >
                    <warehouseQuery-dialog     @setWarehouse="setWarehouse"  v-bind:z-index="1" ref="warehouseQuery"></warehouseQuery-dialog>
                  </el-dialog>-->
                  <el-dialog title="选择组装商品" :visible.sync="combinQueryVisible"  append-to-body width="50%">
                    <ProductCombinComponents-dialog @setCombin="setCombin"  :logo="form.warehouseType"    v-bind:z-index="1" ref="warehouseQuery"></ProductCombinComponents-dialog>
                  </el-dialog>
                  <el-dialog title="选择库存套装商品" :visible.sync="combinVisible"  append-to-body width="50%"><!--折装装用 -->
                    <InventoryProductCombinComponents-dialog @setCombin="setCombin"  :logo="form.warehouseId" :warehouseSubId="form.warehouseSubId" v-bind:z-index="1" ref="warehouseQuery"></InventoryProductCombinComponents-dialog>
                  </el-dialog>
                    <div class="el-table el-table--enable-row-hover el-table--medium">

                      <el-form ref="form" :model="form" :rules="rules" :label-position="labelPosition"  >
                        <table cellspacing="0" style="width: 100%;">
                          <tr>
                            <td width="180px">
                              <div class="cell">
                                <el-form-item label="仓库 " prop="warehouseName" label-width="90px">
                                  <el-input
                                    disabled
                                    style="width:300px"
                                    v-model="form.warehouseName"
                                    placeholder="请选择仓库"
                                  />
                                </el-form-item>
                              </div>
                            </td>
                            <td width="180px">
                              <div class="cell">
                                <el-form-item label="子仓库" prop="warehouseSubName"label-width="90px">
                                  <el-input
                                    disabled
                                    style="width:300px"
                                    v-model="form.warehouseSubName"
                                    placeholder="请选择子仓库"
                                  />
                                </el-form-item>
                              </div>
                            </td>
                          </tr>
                          <tr>
                            <td width="180px">
                              <div class="cell">
                                <el-form-item label="商品 " prop="combineName" label-width="90px">
                                  <el-input
                                    :disabled="type !='0' && type !='1' && type!='10' && type !='11'"
                                    style="width:300px"
                                    @focus="handleSelectCombineName()"
                                    v-model="form.combineName"
                                    placeholder="请选择商品"
                                    prefix-icon="el-icon-search"
                                  >
                                  </el-input>
                                </el-form-item>
                              </div>
                            </td>
                             <td>
                              <div class="cell">
                                <el-form-item :label="constituteQtyLabel" prop="constituteQty" label-width="90px">
                                  <el-input
                                    :disabled="type !='0' && type !='1' && type!='10' && type !='11'"
                                    style="width:300px"
                                    v-model="form.constituteQty"
                                    placeholder="请填写拆装数量"
                                  >
                                  </el-input>
                                </el-form-item>
                              </div>
                            </td>
                          </tr>
                          <tr>
                            <td width="180px">
                              <div class="cell">
                                <el-form-item label="原组装数量 " prop="oldQty" label-width="90px">
                                  {{form.oldQty}}
                                </el-form-item>
                              </div>
                            </td>
                            <td>
                              <div class="cell">
                                <el-form-item label="单位成本 " prop="delivery" label-width="90px">
                                  <el-input
                                    :disabled="true"
                                    style="width:300px"
                                    v-model="form.unitCost"
                                    placeholder="单位成本"
                                  >
                                  </el-input>
                                </el-form-item>
                              </div>
                            </td>

                          </tr>
                          <tr>
                            <td width="180px">
                              <div class="cell">
                                <el-form-item label="单位 " prop="uintName" label-width="90px">
                                  <el-input
                                    :disabled="true"
                                    style="width:300px"
                                    v-model="form.uintName"
                                    placeholder="请填单位"
                                  >
                                  </el-input>
                                </el-form-item>
                              </div>
                            </td>
                            <td>
                              <div class="cell">
                              </div>
                            </td>
                          </tr>
                        </table>
                      </el-form>
                    </div>
                  <!--                  //详细内容-->
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                      <el-table v-loading="loading" :data="constituteList" @selection-change="handleSelectionChange">
                        <el-table-column type="selection" width="55" align="center" v-if="false" />
                        <el-table-column label="商品编号" align="center" prop="productId"  />
                        <el-table-column label="商品名称" align="center" prop="productName"  />
                        <el-table-column label="规格" align="center" v-if="false" prop="skuId"  />
                        <el-table-column label="规格" align="center" prop="skuName" :formatter="skuStockIdFormat"   />
                        <el-table-column label="商品单位" align="center" prop="unitName"  />
                        <el-table-column label="组合数量" align="center" prop="unitQty"  >
                          <template slot-scope="scope">
                            <el-input  :disabled="true" v-model="scope.row.unitQty" @input="setUnitCost(scope.row)" placeholder="请输入内容"></el-input>
                          </template>
                        </el-table-column>
                        <el-table-column label="库存数量" align="center" prop="stockQty" width="180" v-if="isShowStock"/>
                        <el-table-column label="拆装后库存" align="center" prop="difference" :formatter="differenceFormatDismounting" v-if="isShowStock"/>
                        <el-table-column label="商品单位成本" align="center" prop="unitCost" />
                          <el-table-column label="成本" align="center" prop="totalCos" :formatter="totalCosFormat"  />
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
                   <div class="dialog-footer" style="text-align: center;margin-top: 20px">
                    <el-button   type="primary" @click="showRfidList()" v-preventReClick v-if="type === '13'"  >仓库商品列表 </el-button>
                  </div>
                </el-card>
            </el-col>
        </el-row>

                    <!-- 查看RFID列表 -->
      <el-dialog title="拆装仓库商品列表" :visible.sync="rfidListOpen" append-to-body width="70%">
          <el-table v-loading="loading" :data="productRfidList">
            <el-table-column label="RFID编码" align="center" prop="rfid"/>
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
          </el-table>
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
  import InventoryProductCombinComponents from "@/views/erp/components/InventoryProductCombinComponents.vue";
  import {  WarehouseProductsStatusEnum } from '@/enums/erp/rfidEnum'


  export default {
        name: "ConstituteDetails",
        components: {
        "warehouseQuery-dialog": warehouseQuery,
         "ProductCombinComponents-dialog": productCombinComponents,
         "InventoryProductCombinComponents-dialog": InventoryProductCombinComponents
        },
        data() {
            return {
              isShowStock: true,
              constituteData:{},
              labelPosition: 'left',
              //table的值
              constituteList:[],
              //
              loading:'',
              constituteQtyLabel:'组装数量',
              //0代表创建，1修改，2审批
              type:0,
              //拆装商品查询
              combinVisible:false,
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
                pageNum: 1,
                pageSize: 5,
                productMainId:null,
                type:'',
                id:null,
                warehouseId:null
              },
              form:{
                unitCost:0,
                uintId:'',
                constituteQty:0,
                warehouseName:'',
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
                  { required: true, message: '请输入拆装数量', trigger: 'blur' },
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
      if (to.name === 'Dismounting') {
        to.meta.isUseCache = true;
      }
      next();
    },
    created() {
      this.init()
    },
    activated() {
      this.init()
    },
        methods: {
          init() {
            //type :10 新建, type 13 ：查看
           // debugger
            this.isShowStock = true;
             console.info('this.$route.query.type  ' + this.$route.query.type);
            this.form.warehouseName = this.$route.query.warehouseName;
            this.form.warehouseSubName = this.$route.query.warehouseSubName;
            this.form.warehouseId = this.$route.query.warehouseId;
            this.queryParams.warehouseId = this.$route.query.warehouseId;
            this.form.warehouseSubId = this.$route.query.warehouseSubId;
            this.queryParams.warehouseSubId = this.$route.query.warehouseSubId;
            this.form.warehouseType = this.$route.query.warehouseType;
            if (this.$route.query.type != undefined && this.$route.query.type != '10' && this.$route.query.type != '0'){
              this.type = this.$route.query.type;
              if (this.$route.query.type === '11' || this.$route.query.type === '12' ){
                this.constituteQtyLabel = '拆装数量';
              }
              this.form.id = this.$route.query.id;
              this.form.combineName = this.$route.query.productName;
              this.queryParams.productMainId = this.$route.query.combineId;
              this.form.uintId = this.$route.query.uintId;
              this.form.uintName = this.$route.query.unitName;
              this.form.unitCost = this.$route.query.unitCost;
              this.form.constituteQty = this.$route.query.constituteQty;
              this.form.warehouseType = this.$route.query.warehouseType;
              this.queryParams.id = this.$route.query.id;

              this.form.oldQty = this.$route.query.oldQty;
              console.log('this.form.oldQty  ' + this.form.oldQty);
              if (this.$route.query.type <10){
                this.queryParams.type = 1;
              }else {
                this.queryParams.type = 2;
              }

              if (this.$route.query.type == '13') {
                this.isShowStock = false
              }
              this.getChangeDetailList();
            }
            if (this.$route.query.type === '10'){
              //this.$refs.form.resetFields();
              this.type = this.$route.query.type;
              this.constituteList = []
              this.form.constituteQty = '';
              this.form.oldQty = '';
              this.form.uintId = '';
              this.form.uintName ='';
              this.form.combineName = '';
              this.queryParams.productMainId = '';
              this.constituteQtyLabel = '拆装数量';
            }
            if (this.$route.query.type === '0'){
              this.constituteQtyLabel = '组装数量';
            }
          },
            /** 查询服务器信息 */
            getList() {
              this.form.unitCost = 0;
              console.log('this.queryParams',this.queryParams)
              getByProductDatailCombin(this.queryParams).then(response => {
                    console.log(response.rows)
                    this.constituteList = response.rows;
                    this.total = response.total;
                    for (var i=0; i<this.constituteList.length;i++){
                      this.form.unitCost = this.form.unitCost+(this.constituteList[i].unitQty * this.constituteList[i].unitCost)
                    }
                });
            },
          getDetailList() {
            this.form.unitCost = 0;
            getConstituteDetail(this.queryParams).then(response => {
              this.constituteList = response.rows;
              this.total = response.total;
              for (var i=0; i<this.constituteList.length;i++){
                this.form.unitCost = this.form.unitCost+(this.constituteList[i].unitQty * this.constituteList[i].unitCost)
              }
            });
          },
          getChangeDetailList() {
            this.form.unitCost = 0;
            getChangeConstituteDetail(this.queryParams).then(response => {
              this.constituteList = response.rows;
              this.total = response.total;
              for (var i=0; i<this.constituteList.length;i++){
                this.form.unitCost = this.form.unitCost+(this.constituteList[i].unitQty * this.constituteList[i].unitCost)
              }
            });
          },
            //计算成本
            setUnitCost(row){
              this.form.unitCost = 0;
              for (var i=0; i<this.constituteList.length;i++){
                this.form.unitCost = this.form.unitCost+(this.constituteList[i].unitQty * this.constituteList[i].unitCost)
              }
            },
            //计算差异值
            differenceFormatDismounting(row){
              if (!this.form.constituteQty) {
                return ''
              }
              if (this.form.constituteQty == 0) {
                return ''
              }
              var difference = row.stockQty  + (row.unitQty * this.form.constituteQty);
              if ( difference !== 0){
                return difference;
              }else {
                return 0;
              }
            },
            //保存
            submitForm(form){
              debugger
              if (this.form.constituteQty < 1) {
                  this.msgError("组装数量不能小于1.")
                  return;
              }
              console.log('拆装数量不能大于原组装数量.',this.form.constituteQty ,this.form.oldQty)
              if (this.form.constituteQty > this.form.oldQty) {
                this.msgError("拆装数量不能大于原组装数量.")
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

                    }
                  }
                  let params = new URLSearchParams();
                  params.append('warehouseId', this.form.warehouseId);
                  params.append('warehouseSubId', this.form.warehouseSubId);
                  params.append('productId', this.queryParams.productMainId)
                  params.append('stock', this.form.constituteQty)
                  if (this.type === '10'){
                    params.append('type', 2)//拆装
                  }else {
                    params.append('type', 1)// 组装
                  }
                  if (this.form.uintId === null){
                    params.append('erpUnitId', '')
                  }else{
                    params.append('erpUnitId', this.form.uintId)
                  }

                  params.append('unitCost', this.form.unitCost);

                  var addObj = {warehouseId : this.form.warehouseId,
                                warehouseSubId : this.form.warehouseSubId,
                               productId : this.queryParams.productMainId,
                               stock :  this.form.constituteQty,
                               type : 2 ,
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
                 // params.append('productCombinDatailModel', JSON.stringify(detailList));
                  //params.append('detailList', detailList);
                  addObj.detailList = detailList;
                  const loading = this.$loading({
                    lock: true,
                    text: 'Loading',
                    spinner: 'el-icon-loading',
                    background: 'rgba(0, 0, 0, 0.7)'
                  });
                  if (this.type === '10'){//拆装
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
                  }else {//组装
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
            this.$refs[form].validate((valid) => {
              if (valid){
                if (this.constituteList){
                  for(var i=0;i<this.constituteList.length;i++){
                    if (this.constituteList[i].unitCost === 0){
                      this.msgError("商品编号为:["+ this.constituteList[i].productId+"]的商品，单位成本不能为空！")
                      return;
                    }
                  }
                }
                let params = new URLSearchParams();
                params.append('id', this.form.id);
                params.append('warehouseId', this.form.warehouseId);
                params.append('warehouseSubId', this.form.warehouseSubId);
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
                  warehouseSubId : this.form.warehouseSubId,
                    productId : this.queryParams.productMainId,
                    stock :  this.form.constituteQty,
                    type : 2 ,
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

                //params.append('productCombinDatailModel', JSON.stringify(detailList));
                params.append('detailList', detailList);
                const loading = this.$loading({
                  lock: true,
                  text: 'Loading',
                  spinner: 'el-icon-loading',
                  background: 'rgba(0, 0, 0, 0.7)'
                });
                if (this.type === '11'){
                  updateConstitute(addObj).then(response => {
                    loading.close();
                    this.msgSuccess("修改成功");
                    this.$router.push({
                      path: '/erp/dismounting/index',
                      query: {}
                    });
                  }).catch(() => {
                    loading.close();
                  });
                }else{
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
            // params.append('productCombinDatailModel', JSON.stringify(this.constituteList));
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
            }else{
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
            //获取选择弹框返回信息
            /*setWarehouse(data){
              this.$refs.form.resetFields();
              this.constituteList = []
              this.form.warehouseType = data.type;
              this.form.warehouseName = data.name;
              this.form.warehouseId =data.id;
              this.queryParams.warehouseId = data.id;
              this.form.constituteQty = '';
              this.form.oldQty = '';
              this.form.uintId = '';
              this.form.uintName ='';
              this.form.combineName = '';
              this.queryParams.productMainId = '';
              this.warehouseQueryVisible = false;

            },*/
          //获取套装信息
          setCombin(data){
            //this.form.constituteQty = data.stock;
            this.form.oldQty = data.stock;
            this.form.uintId = data.erpUnitId;
            if (data.unitName === null){
              this.form.uintName ='';
            }else {
              this.form.uintName = data.unitName;
            }

            this.form.combineName = data.productName;
            this.$refs.form.combineName = this.form.combineName,
            this.queryParams.productMainId = data.productId;
            if (this.type >= 10){
              this.combinVisible = false;
              if (this.queryParams.productMainId){
                this.queryParams.type = 2;
                this.form.unitCost = 0;
                this.getList();
              }
            }else{
              if (this.queryParams.productMainId){
                this.queryParams.type = 1;
                this.form.unitCost = 0;
                this.getList();
              }
              this.combinQueryVisible = false;
            }
          },
          //弹出套装商品
          handleSelectCombineName(){
              if (this.form.warehouseId){
                if (this.type >= 10){
                  this.combinVisible = true;
                }else {
                  this.combinQueryVisible = true;
                }
              }else {
                this.msgError("请先选择仓库！")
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
          handleSelectWarehouse(){
              this.warehouseQueryVisible = true;
          },
          showRfidList(){
             getConstituteRfidList({constituteId : this.form.id, type: 2}).then(response => {
                this.productRfidList = response.rows;
                this.rfidListOpen =true;
              });
          },
          warehouseProductsStatusFormat(row){
            console.log('warehouseProductsStatusFormat  :  ' + row.status);
              for (const o of WarehouseProductsStatusEnum) {
                if (o.code === row.status) {
                  return o.name
                }
              }
          }
        }
    };
</script>
