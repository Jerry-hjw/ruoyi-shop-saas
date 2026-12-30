<template>
  <div>
  <el-dialog :visible.sync="open" width="1000px" append-to-body @close="openClose">
    <el-form ref="changePriceForm" :model="changePriceForm" label-position="center" label-width="100px" size="mini">
      <el-row>
        <el-col :span="12">
          <el-form-item label="改价模式:" prop="type">
            <el-radio-group v-model="changePriceForm.type"
                            :disabled="formType === 'view'">
              <el-radio :label="0">阶梯</el-radio>
              <el-radio :label="1">五等分</el-radio>
              <el-radio :label="2">手动</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="零售价:" prop="originalPrice">
            <el-input v-model="changePriceForm.originalPrice" class="input-width"
                      :disabled="formType === 'view'"></el-input>
          </el-form-item>
        </el-col>

      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="商品编号:" prop="productId">
            {{ changePriceForm.productId }}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="会员价:" prop="price">
            <el-input v-model="changePriceForm.price" @input="priceInput($event,'price')"
                      :disabled="formType === 'view'" class="input-width"></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="12">
          <el-form-item label="商品:" prop="productName">
            {{ changePriceForm.productName }}
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="changePriceForm.productType !=1 && changePriceForm.skuStockId == null ">
          <el-form-item label="原分销价:" prop="oldDpPrice">
            {{ changePriceForm.oldDpPrice || 0 }}
            <span v-if="formType === 'edit'" style="color: red">{{ dpStr1 }}</span>
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="changePriceForm.productType !=1 && changePriceForm.skuStockId == null ">
          <el-form-item label="原有效期:" prop="oldDpTime">
            {{ parseTime(changePriceForm.oldDpTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
          </el-form-item>
        </el-col>

      </el-row>


      <el-row>
        <el-col :span="12">
          <el-form-item label="规格:" prop="skuName">
            {{ changePriceForm.skuName }}
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="changePriceForm.productType !=1 && changePriceForm.skuStockId == null ">
          <el-form-item label="新分销价:" prop="dPPrice">
            <span>{{changePriceForm.dPPrice1 || 0}}<span  style="color: red">&nbsp;1%</span>
            <span v-if="changePriceForm.dPPrice2>0">&nbsp;&nbsp;/&nbsp;&nbsp;{{changePriceForm.dPPrice2 }}<span  style="color: red">{{dpStr2}}</span></span>
            </span>
          </el-form-item>
        </el-col>
        <el-col :span="6" v-if="changePriceForm.productType !=1 && changePriceForm.skuStockId == null ">
          <el-button
            size="mini"
            type="primary"
            style="margin-left: 50px;"
            @click="distributionAdjust"
          >手动调整
          </el-button>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="12">
          <el-form-item label="成本价:" prop="unitCost">
            <template>
              <span v-if="editUnitCost">{{ changePriceForm.unitCost }}</span>
              <span v-else>
                  <el-input
                    class="input-width"
                    v-model="changePriceForm.unitCost"
                    @input="priceInput($event,'unitCost')"
                    :disabled="formType === 'view'"/>
                </span>
            </template>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="初级加盟价:" prop="agentPrice">
            <el-input v-model="changePriceForm.agentPrice" class="input-width"
                      :disabled="formType === 'view'"></el-input>
          </el-form-item>
        </el-col>

      </el-row>


      <el-row>
        <el-col :span="12">
          <el-form-item label="最高进货价:" prop="inPrice">
            {{ changePriceForm.inPrice || 0 }}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="高级加盟价:" prop="secAgentPrice">
            <el-input v-model="changePriceForm.secAgentPrice" class="input-width"
                      :disabled="formType === 'view'"></el-input>
          </el-form-item>
        </el-col>

      </el-row>


      <el-row>
        <el-col :span="12">
          <el-form-item label="最新进货价:" prop="newPrice">
            {{ changePriceForm.newPrice || 0 }}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="区域加盟价:" prop="regionalAgentPrice">
            <el-input v-model="changePriceForm.regionalAgentPrice" class="input-width"
                      :disabled="formType === 'view'"></el-input>
          </el-form-item>
        </el-col>

      </el-row>


      <el-row>
        <el-col :span="12">
          <el-form-item label="当前库存数:" prop="stock">
            {{ changePriceForm.stock }}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="省级加盟价:" prop="provincialAgentPrice">
            <el-input v-model="changePriceForm.provincialAgentPrice" class="input-width"
                      :disabled="formType === 'view'"></el-input>
          </el-form-item>
        </el-col>

      </el-row>

      <el-row>
        <el-col :span="12">
          <el-form-item label="最高采购价:" prop="purchasePriceMax">
            {{changePriceForm.purchasePriceMax}}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="总部利润价:" prop="totalProfitPrice">
            <el-input
              v-model="changePriceForm.totalProfitPrice" class="input-width"
              :disabled="formType === 'view'"
              @input="priceInput($event,'totalProfitPrice')"
            />
          </el-form-item>
        </el-col>

      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="最低采购价:" prop="purchasePriceMin">
            {{changePriceForm.purchasePriceMin}}
          </el-form-item>
<!--          <p class="err-msg" v-html="'&#12288;'"></p>-->
        </el-col>
        <el-col :span="12">
          <el-form-item label="总部利润:" prop="totalProfit">
            <el-input
              v-model="changePriceForm.totalProfit" class="input-width"
              :disabled="formType === 'view'"
              @input="totalProfitInput($event,'totalProfit')"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="最新采购价:" prop="purchasePriceNew">
            {{changePriceForm.purchasePriceNew}}
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span='6'>
          <el-button type="primary" @click="skip('purchaseRecord')">采购记录</el-button>
        </el-col>
        <el-col :span='6'>
          <el-button type="primary" @click="skip('marketStatistics')">销售统计</el-button>
        </el-col>
        <el-col :span='6'>
          <el-button type="primary" @click="skip('changePriceRecord')">调价记录</el-button>
        </el-col>
        <el-col :span='6'>
          <el-button type="primary" @click="skip('marketingResearch')">市场调查</el-button>
        </el-col>
      </el-row>
      <el-row>
        <p class="err-msg" v-html="'&#12288;'"></p>
      </el-row>
      <el-row>
        <el-col :span="9">
          <p class="err-msg" v-html="'&#12288;'"></p>
        </el-col>
        <el-col :span="10">
          <template >
            <el-button type="primary" v-if="formType === 'edit'" @click="setProductInfo">保存</el-button>
            <el-button @click="openClose">取消</el-button>
          </template>
        </el-col>
        <el-col :span="5">
          <p class="err-msg" v-html="'&#12288;'"></p>
        </el-col>
      </el-row>
    </el-form>


    <el-dialog :title=dialogTitle :visible.sync="commonVisible" append-to-body width="1500px">
      <marketing-research v-if="marketing" :logo="productQueryParams"></marketing-research>
      <purchase-record v-if="purchase" :logo="productQueryParams"></purchase-record>
      <market-statistics v-if="marketStatistics" :logo="productQueryParams"></market-statistics>
      <change-price-record v-if="changePrice" :logo="productQueryParams"></change-price-record>
    </el-dialog>


<!--     手动调整分销价 -->
      <el-dialog title="手动调整分销价" :visible.sync="distributionOpen" width="400px" append-to-body>
        <el-form ref="distributionForm" :model="distributionForm" :rules="distributioRrules" label-width="80px">
          <el-form-item label="仓库类型" prop="warehouseType">
            {{formatWarehouseType(distributionForm.warehouseType)}}
          </el-form-item>
          <el-form-item label="商品" prop="productName" >
            {{distributionForm.productName}}
          </el-form-item>
          <el-form-item label="分销方式" prop="promotionType">
            <el-select v-model="distributionForm.promotionType" placeholder="请选择分销方式" @change="promotionTypeChange"
                       :disabled="formType === 'view'">
              <el-option
                v-for="dict in promotionTypeOptions"
                :key="dict.code"
                :label="dict.name"
                :value="parseInt(dict.code)"
              ></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="结束时间" prop="endTime"
          >
            <el-date-picker clearable size="small" style="width: 200px"
                            v-model="distributionForm.endTime"
                            :disabled="formType === 'view'"
                            type="datetime"
                            value-format="yyyy-MM-dd HH:mm:ss"
                            default-time="23:59:59"
                            placeholder="选择结束时间">
            </el-date-picker>
          </el-form-item>
          <el-form-item label="分成金额" prop="shareAmount" v-if="shareAmountShow"
          >
            <el-input v-model="distributionForm.shareAmount"   style="width: 200px;" placeholder="请输入分成金额" :disabled="formType === 'view'"/>
          </el-form-item>
          <el-form-item label="分成比例" prop="shareRatio" v-if="shareRatioShow"  >
            <el-input v-model="distributionForm.shareRatio"   style="width: 200px;" placeholder="请输入分成比例"  :disabled="formType === 'view'">
              <template slot="append">%</template>
            </el-input>
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer" v-if="formType !== 'view'">
          <el-button type="primary" @click="resetDistributionFormNew" >重置保存</el-button>
          <el-button type="primary" @click="saveDistributionForm" v-preventReClick>确 定</el-button>
          <el-button @click="distributionOpen = false">取 消</el-button>
        </div>
      </el-dialog>

  </el-dialog>


  </div>
</template>

<script>
import marketingResearch from "@/views/erp/components/marketingResearch";
import marketStatistics from "@/views/erp/components/marketStatistics";
import changePriceRecord from "@/views/erp/components/changePriceRecord";
import purchaseRecord from "@/views/erp/components/purchaseRecord";
import {toFixed} from "@/utils/common";
import {getChangePriceFormData} from "@/api/shop/changeProductPrice";
import {PromotionOptions} from "@/enums/shop/distributorPromotionEnum";
import Big from "big.js";

export default {
  name: "changeProductPriceInfoDialog",
  props: ['value'],
  components: {
    'marketing-research': marketingResearch,
    'market-statistics': marketStatistics,
    'change-price-record': changePriceRecord,
    'purchase-record': purchaseRecord
  },
  data() {
    return {
      open: false,
      formType: '',
      changePriceForm: {},
      dialogTitle: '',
      //是否可编辑成本价
      editUnitCost:false ,
      commonVisible: false,
      marketing: false,
      purchase: false,
      marketStatistics: false,
      changePrice: false,
      changePriceVisible: false,
      productQueryParams: {},
      queryParams: {},
      dpStr1:'',
      dpStr2:'',
      warehouseTypeOptions:[],
      //分销价手动调整弹窗
      distributionOpen:false,
      distributionForm:{
        shareAmount: null,
        shareRatio: null,
        testVal: 0
      },
      //是否设置过分销价 1--未设置 2--已设置
      dpChange:null,
      tempDistributionForm:null,
      // 分销方式字典
      promotionTypeOptions: PromotionOptions,
      shareAmountShow: false,
      shareRatioShow: false,
      distributioRrules:{
        promotionType: [
          {required: true, message:"请选择分销方式", trigger: "change"}
        ],
        endTime: [
          {required: true, trigger: "change", validator: (rule, value, callback) => {
              if (value === null || value === undefined || value === '') {
                callback(new Error("结束时间不能为空"));
              } else {
                let endTime = new Date(value).getTime()
                let beginTime = new Date().getTime()
                if (endTime < beginTime) {
                  callback(new Error("结束时间不能小于开始时间"));
                }
              }
              callback();
            }
          }
        ],
        shareAmount: [
          {required: true, trigger: "change", validator: (rule, value, callback) => {
              if (this.shareAmountShow === true) {
                if (value === null || value === undefined || value === '') {
                  callback(new Error("分成金额不能为空"));
                }else if (isNaN(value)) {
                  callback(new Error('分成金额只能输入数字'))
                } else if (value < 0) {
                  callback(new Error('分成金额不能小于0'))
                }
                callback();
              }
            }
          }
        ],
        shareRatio: [
          {required: true, trigger: "change", validator:  (rule, value, callback) => {
              if (this.shareRatioShow === true) {
                if (isNaN(value)) {
                  callback(new Error('分成比例只能输入数字'))
                }else if (value === null || value === undefined || value === '') {
                  callback(new Error("分成比例不能为空"));
                } else if (value > 100){
                  callback(new Error("分成比例不能大于100%"))
                }else if(value < 0){
                  callback(new Error('分成比例不能小于0'))
                }
                callback();
              }
            }}
        ]
      },
    }
  },
  created() {
    this.open = true
    this.getProductInfo()
  },
  watch: {
    value(val, newval) {
      //监听传输过来的值
      this.getProductInfo()
    },
  },

    methods: {
      getProductInfo() {
        this.reSetChangePriceForm()
        const row = this.value.data
        this.formType = this.value.formType
        console.log('value',this.value)
        this.changePriceForm = row;
        this.warehouseTypeOptions = this.value.warehouseOptions
       // this.dpChange = this.value.doChange
       // this.tempDistributionForm = row.tempDistributionForm
        let queryParams = {
          productId: row.productId,
          warehouseType: this.value.warehouseType,
          skuStockId: row.skuStockId
        };
        if (row.id != null) {
          queryParams.changePriceDetailId = row.id
        }
       getChangePriceFormData(queryParams).then(res => {
          let obj = res.data
         console.log('detail',obj)
          this.editUnitCost = obj.unitCost > 0 ? true : false
          this.percentage = obj.percentage
          this.changePriceForm.oldDp = obj.oldDistributorPromotion
         console.log('this.changePriceForm.tempDistributionForm',this.changePriceForm.tempDistributionForm)
         if (this.changePriceForm.tempDistributionForm == null ) {
           this.tempDistributionForm = obj.distributorPromotion;
         }else{
           this.tempDistributionForm = this.changePriceForm.tempDistributionForm
         }
          //this.changePriceForm.distributorPromotion = obj.distributorPromotion
          this.changePriceForm.unitCost = obj.unitCost == null?0:obj.unitCost
          this.changePriceForm.stock = obj.stock
          this.changePriceForm.inPrice = obj.inPrice
          this.changePriceForm.newPrice = obj.newPrice
          this.changePriceForm.oldDpPrice = obj.oldDpPrice
         this.changePriceForm.oldDpTime = obj.oldDpTime
         this.changePriceForm.purchasePriceMax = obj.purchasePriceMax
         this.changePriceForm.purchasePriceMin = obj.purchasePriceMin
         this.changePriceForm.purchasePriceNew = obj.purchasePriceNew

         this.olaDPPCal()
         this.dPPriceCal()
          this.priceRound()

        });
      },

      reSetChangePriceForm() {
        this.changePriceForm={
          type:0,
          unitCost:null,
          inPrice:null,
          newPrice:null,
          oldDpPrice:null,
          oldDpTime:null,
          productId:null,
          originalPrice:null,
          price:null,
          productName:null,
          skuName:null,
          dPPrice1:null,
          dPPrice2:null,
          agentPrice:null,
          secAgentPrice:null,
          regionalAgentPrice:null,
          stock:null,
          provincialAgentPrice:null,
          totalProfitPrice:null,
          totalProfit:null,
          distributorPromotion:null
        }
      },

      //会员价 成本价 总部利润价
      priceInput(value, name) {
        value = value.replace(/[^\d.]/g, ''); //除数字 与 . 外不能输入
        value = value.match(/^\d*(\.?\d{0,2})/g)[0] //限制两位小数
        this.changePriceSchema(Number(value), name)
      },
      //改价模式选择
      changePriceSchema(val, name) {
        if (this.changePriceForm.type == 0) {
          this.percentageCalculate(val, name)
        } else if (this.changePriceForm.type == 1) {
          this.handleEquant(val, name)
        } else {
          //手动
          //this.olaDPPCal()
          this.dPPriceCal()
          //总部利润 与总部利润价联动
          this.manualCal(val,name)
          return
        }
      },

      totalProfitInput(value) {
        const reg = new RegExp('^-?([0-9]\\d*|[0-9]\\d*\\.\\d{1,2}|0\\.\\d{1,2})$')
        if (reg.test(value)) {
          this.changePriceSchema(value, 'totalProfit')
        }


      },
      handleEquant(val, name) {
        let value = Number(val)
        let obj = this.changePriceForm
        this.priceJudge(value, name)
        if (name == 'price') {
          obj.price = value
        }
        if (obj.price > 0 && obj.totalProfitPrice >= 0) {
          let diffPrice = 0, difference = 5
          diffPrice = (Number(obj.price) - Number(obj.totalProfitPrice)) / difference
          obj.provincialAgentPrice = this.formatAmount(obj.totalProfitPrice, diffPrice)
          obj.regionalAgentPrice = this.formatAmount(obj.provincialAgentPrice, diffPrice)
          obj.secAgentPrice = this.formatAmount(obj.regionalAgentPrice, diffPrice)
          obj.agentPrice = this.formatAmount(obj.secAgentPrice, diffPrice)
          let originalPrice = this.computeAmount(obj.price, this.percentage.otherOriginalPricePercentage)
          obj.originalPrice = this.numRound(originalPrice)
        }
        //this.olaDPPCal()
        this.dPPriceCal()
        this.priceRound()
      },
      //价格判断
      priceJudge(val, name) {
        let value = Number(val);
        if (name == 'unitCost') {
          this.changePriceForm.unitCost = value;
          this.changePriceForm.totalProfitPrice = this.formatAmount(value, this.changePriceForm.totalProfit)
        } else if (name == 'totalProfitPrice') {
          this.changePriceForm.totalProfitPrice = value;
          this.changePriceForm.totalProfit = (value - this.changePriceForm.unitCost).toFixed(2)
        } else if (name == 'totalProfit') {
          this.changePriceForm.totalProfit = value;
          //总部利润价 = 成本价 + 总部利润
          this.changePriceForm.totalProfitPrice = this.formatAmount(this.changePriceForm.unitCost, value)
        }
      },

      percentageCalculate(val, name) {
        let value = Number(val);
        this.priceJudge(value, name)
        if (name == 'price') {
          this.changePriceForm.price = value;
          this.changePriceForm.totalProfitPrice = value - value * this.percentage.pricePercentage;
          this.changePriceForm.totalProfit = Number(this.toFixedPrice(this.changePriceForm.totalProfitPrice - this.changePriceForm.unitCost, 2))
        }
        //会员价
        if (name != 'price') {
          this.changePriceForm.price = this.computeAmount(this.changePriceForm.totalProfitPrice, this.percentage.pricePercentage);

        }
        this.commonCalculate()
      },

      commonCalculate() {
        //省级加盟价
        this.changePriceForm.provincialAgentPrice = this.computeAmount(this.changePriceForm.totalProfitPrice, this.percentage.provincialAgentPricePercentage);
        //区域加盟价
        this.changePriceForm.regionalAgentPrice = this.computeAmount(this.changePriceForm.totalProfitPrice, this.percentage.regionalAgentPricePercentage);

        //高级加盟价
        this.changePriceForm.secAgentPrice = this.computeAmount(this.changePriceForm.totalProfitPrice, this.percentage.secAgentPricePercentage);

        //初级加盟价
        this.changePriceForm.agentPrice = this.computeAmount(this.changePriceForm.totalProfitPrice, this.percentage.agentPricePercentage);

        //零售价
        let originalPrice = this.computeAmount(this.changePriceForm.totalProfitPrice, this.percentage.originalPricePercentage);
        this.changePriceForm.originalPrice = this.numRound(originalPrice)
        //this.olaDPPCal()
        this.dPPriceCal()
        //价格格式化 四舍五入
        this.priceRound()
      },

      manualCal(value,name) {
        if (name == 'totalProfitPrice') {
          this.changePriceForm.totalProfitPrice = value;
          this.changePriceForm.totalProfit = (value - this.changePriceForm.unitCost).toFixed(2)
        } else if (name == 'totalProfit') {
          this.changePriceForm.totalProfit = value;
          //总部利润价 = 成本价 + 总部利润
          this.changePriceForm.totalProfitPrice = this.formatAmount(this.changePriceForm.unitCost, value)
        }
      },
      //原分销价计算
      olaDPPCal(){
        let obj = this.changePriceForm.oldDp;
        if (obj != null) {
          if (obj.promotionType == 0) {
            this.dpStr1 = ` ${obj.shareAmount}`
          } else if (obj.promotionType == 1) {
            this.dpStr1 = ` ${obj.shareRatio}%`
          }
        } else {
          this.dpStr1 = ' 1%'
        }
      },

      /*olaDPPCal() {
        let obj = this.changePriceForm.oldDp;
        if (obj != null) {
          if (obj.promotionType == 0) {
            this.changePriceForm.distributionPrice = Number(new Big(this.changePriceForm.price).minus(obj.shareAmount));
            this.dpStr1 = ` ${obj.shareAmount}`
          } else if (obj.promotionType == 1) {
            this.changePriceForm.distributionPrice = Number(new Big(this.changePriceForm.price).times(new Big(1).minus(new Big(obj.shareRatio).div(100))));
            this.dpStr1 = ` ${obj.shareRatio}%`
          }
          this.changePriceForm.distributionPrice = this.toFixedPrice(this.changePriceForm.distributionPrice, 0)
          this.changePriceForm.endTime = obj.endTime
        } else {
          this.changePriceForm.oldDPPrice = this.priceCal(this.changePriceForm.price)
          this.dpStr1 = ' 1%'
        }

      },*/

      //会员*1%
      priceCal(price) {
        const percentage = 0.99;
       return  Number(new Big(this.changePriceForm.price).times(percentage)).toFixed(0)
      },



      //如果有对新分销价进行改动，则同时改动两个价格
      //dPPrice1 1%的参考价
      //dPPrice2 新分销价
      dPPriceCal() {
        const obj  =  this.useDpForm()
        this.changePriceForm.dPPrice1 = this.priceCal(this.changePriceForm.price);
        if (JSON.stringify(obj) != '{}') {
          if (obj.promotionType == 0) {
            this.changePriceForm.dPPrice2 = Number(new Big(this.changePriceForm.price).minus(obj.shareAmount));
            this.dpStr2 = ` ${obj.shareAmount}`
          } else if (obj.promotionType == 1) {
            this.changePriceForm.dPPrice2 = Number(new Big(this.changePriceForm.price).times(new Big(1).minus(new Big(obj.shareRatio).div(100))));
            this.dpStr2 = ` ${obj.shareRatio}%`
          }
          this.changePriceForm.dPPrice2 = this.toFixedPrice(this.changePriceForm.dPPrice2, 0)
        } else {
          this.changePriceForm.dPPrice2 = null
          this.dpStr2 = ''
        }
      },
      //格式化价格
      priceRound() {
        let obj = this.changePriceForm
        //总部利润价
        this.changePriceForm.totalProfitPrice = this.toFixedPrice(obj.totalProfitPrice, 0)
        //会员价
        this.changePriceForm.price = this.toFixedPrice(obj.price, 0)
        //省级加盟价
        this.changePriceForm.provincialAgentPrice = this.toFixedPrice(obj.provincialAgentPrice, 0)
        //区域加盟价
        this.changePriceForm.regionalAgentPrice = this.toFixedPrice(obj.regionalAgentPrice, 0)

        //高级加盟价
        this.changePriceForm.secAgentPrice = this.toFixedPrice(obj.secAgentPrice, 0)

        //初级加盟价
        this.changePriceForm.agentPrice = this.toFixedPrice(obj.agentPrice, 0)

      },


      //价格*(1+n%)
      computeAmount(price, percentage) {
        percentage = new Big(percentage).plus(1)
        let sum = new Big(price).times(percentage)
        return Number(sum)
      },

      //价格相加
      formatAmount(price, diffPrice) {
        return Number(new Big(price).plus(diffPrice))
      },

      //零售价个位数四舍五入
      numRound(num) {
        //对传入值进行四舍五入取整
        let num1 = new Big(num).toFixed(0)
        //对值除以10再四舍五入
        let num2 = Math.round(new Big(num1).div(10))
        //对值乘以10，不保留小数
        let num3 = new Big(num2).times(10).toFixed(0)
        return Number(num3)
      },


      toFixedPrice(value, num) {
        if (value) {
          return toFixed(value, num)
        }
        return 0;
      },


      //跳转
      skip(name) {
        this.productQueryParams = {
          productId: this.value.data.productId,
          warehouseType: this.value.warehouseType,
          skuStockId: this.value.data.skuStockId,
          isRemovable: this.value.data.isRemovable,
          purchaseType: 0
        }
        console.log(' this.productQueryParams', this.productQueryParams)
        this.commonVisible = true
        if (name == 'marketingResearch') {
          this.dialogTitle = '市场调查'
          this.marketing = true
          this.purchase = false
          this.marketStatistics = false
          this.changePrice = false
        } else if (name == 'purchaseRecord') {
          this.dialogTitle = '采购记录'
          this.marketing = false
          this.purchase = true
          this.marketStatistics = false
          this.changePrice = false
        } else if (name == 'marketStatistics') {
          this.dialogTitle = '销售统计'
          this.marketing = false
          this.purchase = false
          this.marketStatistics = true
          this.changePrice = false
        } else {
          this.dialogTitle = '调价记录'
          this.marketing = false
          this.purchase = false
          this.marketStatistics = false
          this.changePrice = true
        }
      },

      formatWarehouseType(value){
        for(let i of this.warehouseTypeOptions){
          if(value === parseInt(i.dictValue)){
            return i.dictLabel
          }
        }
      },

      //保存该改价单
      setProductInfo() {
        let messageInner = '';
        let obj = this.changePriceForm
        if (
          !obj.price || !obj.agentPrice || !obj.secAgentPrice || !obj.regionalAgentPrice ||
          !obj.provincialAgentPrice || !obj.originalPrice || !obj.totalProfitPrice
          || obj.price == 0 || obj.agentPrice == 0 || obj.secAgentPrice == 0 || obj.regionalAgentPrice == 0
          || obj.provincialAgentPrice == 0 || obj.originalPrice == 0 || obj.totalProfitPrice == 0 ||
          obj.price < 0 || obj.agentPrice < 0 || obj.secAgentPrice < 0 || obj.regionalAgentPrice < 0
          || obj.provincialAgentPrice < 0 || obj.originalPrice < 0 || obj.totalProfitPrice < 0
        ) {
          this.$message(`商品：${obj.productName},输入大于0的价钱`)
          return false
        }
        if (obj.inPrice > 0) {
          if (obj.provincialAgentPrice < obj.inPrice) {
            messageInner += `商品：${obj.productName} 的 省级加盟价小于最高进货价。</br>`
          }
        }
        if (Number(obj.originalPrice) && Number(obj.totalProfit) > 0) {
          if (Number(obj.originalPrice) < Number(obj.totalProfit)) {
            messageInner += `商品：${obj.productName} 的 零售价小于总部利润。</br>`
          }

        }

        if (messageInner) {
          this.$confirm(messageInner, '', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            dangerouslyUseHTMLString: true,
            type: 'warning'
          }).then(() => {
          }).catch(() => {
          });
        }
        this.changePriceForm.tempDistributionForm = this.tempDistributionForm
        this.tempDistributionForm = null
        this.$emit("setProductInfo",this.changePriceForm)
        this.open = true;
      },

      useDpForm() {
        let obj = {}
        if (JSON.stringify(this.tempDistributionForm != '{}')
          && this.tempDistributionForm !=null) {
          obj = this.tempDistributionForm
        }
        /*else if ((this.tempDistributionForm == null)
          && this.changePriceForm.distributorPromotion != null) {
          obj = this.changePriceForm.distributorPromotion
        }*/
        return obj
      },


      //手动调整按钮
      distributionAdjust() {
        this.resetDistributionForm()
        let distributionForm = {}
        // let obj = this.changePriceForm.distributorPromotion
        distributionForm.warehouseType = this.value.warehouseType
        distributionForm.skuStockId = this.changePriceForm.skuStockId
        distributionForm.productId = this.changePriceForm.productId
        distributionForm.productName = this.changePriceForm.productName
       const obj  =  this.useDpForm()
        distributionForm.shareAmount = obj.shareAmount
        distributionForm.shareRatio = obj.shareRatio
        // if (JSON.stringify(obj) != '{}') {
        if(Object.keys(obj).length > 0) {
          distributionForm.promotionType = obj.promotionType
          distributionForm.endTime = obj.endTime
/*          distributionForm.shareAmount = obj.shareAmount
          distributionForm.shareRatio = obj.shareRatio*/
        } else{
            let date = new Date();
            date.setFullYear(date.getFullYear()+10);
            distributionForm.endTime = date
        }
        this.distributionForm = distributionForm
        if (this.distributionForm.promotionType != null) {
          this.promotionTypeChange();
        }

        this.distributionOpen = true;
      },

      resetDistributionForm(){
        this.distributionForm = {
          id: null,
          productId: null,
          promotionType: null,
          beginTime: null,
          endTime: null,
          shareAmount: null,
          shareRatio: null,
          warehouseType: null,
          productName: null,
        };
        /*this.$nextTick(()=>{
          this.$refs.distributionForm.resetFields();
        })*/
      },
      promotionTypeChange(){

        if (this.distributionForm.promotionType === 0) {
          this.shareAmountShow = true
          this.shareRatioShow = false
          this.distributionForm.shareRatio = null
          this.$nextTick(()=>{
            this.$refs.distributionForm.clearValidate('shareRatio');
            this.$refs.distributionForm.clearValidate('shareAmount');
          })
        }else if(this.distributionForm.promotionType === 1){
          this.shareRatioShow = true
          this.shareAmountShow = false
          this.distributionForm.shareAmount = null
          this.$nextTick(()=>{
            this.$refs.distributionForm.clearValidate('shareRatio');
            this.$refs.distributionForm.clearValidate('shareAmount');
          })
        }
      },
      saveDistributionForm() {
        this.$refs['distributionForm'].validate(valid => {
          if (valid) {
      /*      if (!this.distributionForm.endTime){
              this.msgError('结束时间不能为空！')
              return
            }*/
            this.distributionForm.endTime =  this.parseTime(this.distributionForm.endTime, '{y}-{m}-{d} {h}:{i}:{s}')
          // this.changePriceForm.distributorPromotion =  this.distributionForm
            this.tempDistributionForm = this.distributionForm
            this.tempDistributionForm.deleteFlag = 2
            this.dPPriceCal()
            this.distributionOpen = false
          }
        })

      },

      resetDistributionFormNew() {
        this.resetDistributionForm()
        this.tempDistributionForm = {}
        this.tempDistributionForm.deleteFlag = 1
        // this.dPPriceCal()
        this.changePriceForm.dPPrice2 = null
        this.dpStr2 = ''
        this.$nextTick(()=>{
          this.$refs.distributionForm.resetFields();
        })
        this.distributionOpen = false
      },


      openClose() {
        this.open= false
        this.$emit("openClose")
      }
    }

  }
</script>

<style scoped>
.input-width{
  width: 300px;
}
</style>
