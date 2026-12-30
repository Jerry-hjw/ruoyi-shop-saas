<!--
  *@name index.vue
  *@author ligenlin
  *@date 2022/6/10:15:23
  *@description 商品调价设定
-->
<template>
  <el-card class="form-container" shadow="always" >
    <el-form :model="percentage" ref="percentageForm" class="myForm" label-width="200px" :rules="rules" >
        <el-col :span="12">
          阶梯百分比
          <el-form-item label="零售价百分比：" prop="originalPricePercentage">
            <el-input-number
              controls-position="right"
              :max=100
              v-model.number="percentage.originalPricePercentage"
              class="input"  >
            </el-input-number>
            <span class="note-margin">%</span>
          </el-form-item>
          <el-form-item label="会员价百分比：" prop="pricePercentage">
            <el-input-number
              controls-position="right"
              :max=100
              v-model.number="percentage.pricePercentage" class="input">
            </el-input-number>
            <span class="note-margin">%</span>
          </el-form-item>
          <el-form-item label="初级加盟价百分比：" prop="agentPricePercentage">
            <el-input-number
              controls-position="right"
              :max=100
              v-model.number="percentage.agentPricePercentage" class="input">
            </el-input-number>
            <span class="note-margin">%</span>
          </el-form-item>
          <el-form-item label="高级加盟价百分比：" prop="secAgentPricePercentage">
            <el-input-number
              controls-position="right"
              :max=100
              v-model.number="percentage.secAgentPricePercentage" class="input">
            </el-input-number>
            <span class="note-margin">%</span>
          </el-form-item>
          <el-form-item label="区域加盟价百分比：" prop="regionalAgentPricePercentage">
            <el-input-number
              controls-position="right"
              :max=100
              v-model.number="percentage.regionalAgentPricePercentage"
              class="input" >
            </el-input-number>
            <span class="note-margin">%</span>
          </el-form-item>
          <el-form-item label="省级加盟价百分比：" prop="provincialAgentPricePercentage">
            <el-input-number
              controls-position="right"
              :max=100
              v-model.number="percentage.provincialAgentPricePercentage"
              class="input" >
            </el-input-number>
            <span class="note-margin">%</span>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          五等分百分比
          <el-form-item label="零售价百分比：" prop="originalPricePercentage">
            <el-input-number
              controls-position="right"
              :max=100
              v-model.number="percentage.otherOriginalPricePercentage"
              class="input"  >
            </el-input-number>
            <span class="note-margin">%</span>
          </el-form-item>
        </el-col>

      <el-col :span="12">
        汇率变更及自动调价百分比
        <el-form-item label="最低百分比：" prop="exchangeFloatingRatio">
          <strong class="text-label">-</strong>
          <el-input-number
            controls-position="right"
            :max=100
            :min="1"
            v-model.number="percentage.exchangeFloatingRatio" class="input">
          </el-input-number>
          <span class="note-margin">%</span>
        </el-form-item>
        <el-form-item label="最高百分比：" prop="exchangeMaxFloatingRatio">
          <strong class="text-label">+</strong>
          <el-input-number
            controls-position="right"
            :max=100
            :min="1"
            v-model.number="percentage.exchangeMaxFloatingRatio" class="input">
          </el-input-number>
          <span class="note-margin">%</span>
        </el-form-item>

        <el-form-item label="最低利润金额：" prop="exchangeMinProfit">
          <el-input v-model="percentage.exchangeMinProfit" style="width: 180px" placeholder="请输入最低利润"
                    @input="handleInput($event)">
            <template slot="append">{{getCurrency()}}</template>
          </el-input>
        </el-form-item>
      </el-col>
    </el-form>
    <div style="" class="submit">
      <el-button type="primary" @click="submitForm('percentageForm')">提交</el-button>
    </div>
  </el-card>
</template>


<script>
import {getProductPricePercentage,
  addProductPricePercentage ,
} from '@/api/shop/percentage'
import Template from "@/views/shop/template";
import {toFixed} from "@/utils/common";

const validateOrderConfig = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('不能为空'));
  }
  setTimeout(() => {
    if (!Number(value)) {
      callback(new Error('只能输入正整数'));
    } else {
      const re = /^[0-9]*[1-9]*$/;
      const rsCheck = re.test(value);
      if (!rsCheck) {
        callback(new Error('只能输入正整数'));
      } else if (Number(value) > 100) {
        callback(new Error('不能超过 100'));
      }else {
        callback();
      }
    }
  }, 0);
};

export default {
  name: "index",
  components: {Template},
  data() {
    return {
      rules:{
        otherOriginalPricePercentage: [
          {
            required: true,
            validator: validateOrderConfig,
            trigger: 'change'
          }
        ],
        originalPricePercentage: [
          {
            required: true,
            validator: validateOrderConfig,
            trigger: 'change'
          }
        ],
        pricePercentage: [
          {
            required: true,
            validator: validateOrderConfig,
            trigger: 'change'
          }
        ],
        agentPricePercentage: [
          {
            required: true,
            validator: validateOrderConfig,
            trigger: 'change'
          }
        ],
        secAgentPricePercentage: [
          {
            required: true,
            validator: validateOrderConfig,
            trigger: 'change'
          }
        ],
        regionalAgentPricePercentage: [
          {
            required: true,
            validator: validateOrderConfig,
            trigger: 'change'
          }
        ],
        provincialAgentPricePercentage: [
          {
            required: true,
            validator: validateOrderConfig,
            trigger: 'change'
          }
        ],
        exchangeFloatingRatio: [
          {required: true, message: '请输入汇率最低浮动比例', trigger: 'blur'}
        ],
        exchangeMaxFloatingRatio: [
          {required: true, message: '请输入汇率最高浮动比例', trigger: 'blur'}
        ],
        exchangeMinProfit: [
          {required: true, message: '请输入最低利润', trigger: 'blur'}
        ],
      },
      percentage:{
        otherOriginalPricePercentage:0,
        originalPricePercentage:0,
        pricePercentage:0,
        agentPricePercentage:0,
        secAgentPricePercentage:0,
        regionalAgentPricePercentage:0,
        provincialAgentPricePercentage:0,
        exchangeFloatingRatio:0,
        exchangeMaxFloatingRatio:0,
        exchangeMinProfit:0,
      }
    }
  },
  created() {
    this.getPercentage()
  },
  methods: {
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    handleInput(value){
      let str = (value && value.split("")) || [];
      let reg1 = /\d/;
      let reg2 = /\./;
      // let reg3 = /^-?\d/;
      var btn = true
      var val = ''
      // 第一个字符不能为小数点
      if (str[0] == ".") {
        val = "";
        btn = false
      }
      if(btn){
//        isNan
        // 过滤掉除数字和小数点外的字符
        value = str.filter((e) => reg1.test(e) || reg2.test(e));
        // 匹配小数点后只能有两位小数
        let valJoin = value.join("");
        val = valJoin.match(/^\d*(\.?\d{0,2})/g)[0] || null;
      }
      this.percentage.exchangeMinProfit = val
    },
    getPercentage(){
      getProductPricePercentage().then(response=>{
      this.percentage = this.handleMultiply(response.rows[0])
        console.log('this.percentage',this.percentage)
      })
    },
    submitForm(formName) {
      this.$refs[formName].validate((valid) => {
        if (valid) {
          this.$confirm('是否要提交修改?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {

           // let obj = this.handleDivide(this.percentage)
            console.log('this.percentage',this.percentage)
            addProductPricePercentage(this.percentage).then(response => {
              console.log('response',response)
              this.$message({
                type: 'success',
                message: '提交成功!',
                duration: 1000
              });
              this.getPercentage();
            })
          });
        } else {
          this.$message({
            message: '请正确填写信息',
            type: 'warning'
          });
          return false;
        }
      });
    },
/*    resetForm(percentageForm) {
      this.$refs[percentageForm].resetFields();
    },*/
    //乘100
    handleMultiply(obj){
      console.log('obj',obj)
      this.percentage.originalPricePercentage=this.toFixedPrice(obj.originalPricePercentage*100,0)
      this.percentage.otherOriginalPricePercentage=this.toFixedPrice(obj.otherOriginalPricePercentage*100,0)
      console.log('originalPricePercentage',this.percentage.originalPricePercentage,typeof this.percentage.originalPricePercentage)
      this.percentage.pricePercentage=this.toFixedPrice(obj.pricePercentage*100,0)
      this.percentage.agentPricePercentage=this.toFixedPrice(obj.agentPricePercentage*100,0)
      this.percentage.secAgentPricePercentage=this.toFixedPrice(obj.secAgentPricePercentage*100,0)
      this.percentage.regionalAgentPricePercentage=this.toFixedPrice(obj.regionalAgentPricePercentage*100,0)
      this.percentage.provincialAgentPricePercentage=this.toFixedPrice(obj.provincialAgentPricePercentage*100,0)
      this.percentage.exchangeFloatingRatio=this.toFixedPrice(obj.exchangeFloatingRatio*100,0)
      this.percentage.exchangeMaxFloatingRatio=this.toFixedPrice(obj.exchangeMaxFloatingRatio*100,0)
      this.percentage.exchangeMinProfit=obj.exchangeMinProfit
      return this.percentage
      console.log('this.percentage',this.percentage)
    },
    //除以100
    handleDivide(obj) {
      console.log('obj',obj)
      this.percentage.originalPricePercentage=obj.originalPricePercentage/100
      console.log('originalPricePercentage',this.percentage.originalPricePercentage,typeof this.percentage.originalPricePercentage)
      this.percentage.pricePercentage=obj.pricePercentage/100
      this.percentage.agentPricePercentage=obj.agentPricePercentage/100
      this.percentage.secAgentPricePercentage=obj.secAgentPricePercentage/100
      this.percentage.regionalAgentPricePercentage=obj.regionalAgentPricePercentage/100
      this.percentage.provincialAgentPricePercentage=obj.provincialAgentPricePercentage/100
      return this.percentage;
      console.log('this.percentage',this.percentage)
    },

    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },
  }
}
</script>

<style scoped>
  /*el-input{

  }*/
  .text-label {
    margin-right: 6px;
  }
  .note-margin {
    margin-left: 15px;
  }
  .input{
    width:100px
  }
  .form-container {
    margin-left: 20%;
    margin-top: 2%;
    width: 60%;
  }
  .myForm {
    height: fit-content;
    overflow: hidden;
  }
  .submit{
    clear: both;
    vertical-align:middle;
    text-align: center;
    line-height: 23px;
    width: 100%;
    height: fit-content;
  }
</style>
