<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu/>
      </div>
      <div class="user_main withdrawal">
        <h1 class="h1">
          佣金提现
          <span>
            <el-button type="primary" size="small" @click="addBankCard">添加银行卡</el-button>
            <el-button type="primary" size="small" @click="openEditBankDrawer">修改银行卡</el-button>
          </span>
        </h1>
        <div class="withdrawal_form">
          <el-form ref="form" :model="form" label-width="120px">
            <el-form-item label="选择银行卡">
              <el-select v-model="form.bankId" placeholder="请选择">
                <el-option
                  v-for="item in bankCard"
                  :key="item.id"
                  :label="`${item.bank_name}${item.account_no}`"
                  :value="item.id"
                  >
                  {{item.account_name}}({{item.bank_name}}{{item.account_no}})
                </el-option>
              </el-select>

            </el-form-item>
            <el-form-item label="提现金额">
              <el-input type="number" v-model="form.withdrawalAmount" :disabled="withdrawalData.withdrawal_total_amount <= 0" >
                <template slot="append">{{getCurrency()}}</template>
              </el-input>
              <el-input-number style="display:none" v-model="form.withdrawalAmount" :min="0" :max="withdrawalData.withdrawal_total_amount"></el-input-number>
              <p class="withdrawal_form_p"><i class="el-icon-warning-outline"></i>分提现会在5个工作日内到账。</p>
              <p class="p">
                可提现金额 <span class="span1">{{withdrawalData.withdrawal_total_amount}}</span> {{getCurrency()}}  <span class="span2" @click="withdrawalAll()" v-if="withdrawalData.withdrawal_total_amount > 0">全部提现</span>
              </p>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="onSubmit">提 现</el-button>
              <el-button type="info" @click="back">返 回</el-button>

            </el-form-item>
          </el-form>
        </div>
        <div class="withdrawal_list">
          <h1 class="h1">提现记录</h1>
          <div class="el-tabs">
            <el-tabs v-model="page.status" @tab-click="handleClick">
              <el-tab-pane
                v-for="(item) in withdrawRecordOptions"
                :key="item.label"
                :label="item.label"
                :name="item.status"
              ></el-tab-pane>
            </el-tabs>
            <el-date-picker
              size="small"
              class="el-tabs-date"
              v-model="date"
              type="daterange"
              format="yyyy-MM-dd"
              value-format="yyyy-MM-dd"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              :picker-options="pickerOptions"
              @change="getWithdrawalList"
              >
            </el-date-picker>
          </div>
          <el-table
            :data="tableData"
            style="width: 100%">
            <el-table-column
              prop="withdraw_time"
              label="日期"
              align="center">
            </el-table-column>
            <el-table-column
              prop="project"
              label="状态"
              width="100">
              <template slot-scope="scope">
                <span >
                  <template v-if="scope.row.status==0">待审核</template>
                  <template v-else-if="scope.row.status==1">待转账</template>
                  <template v-else-if="scope.row.status==2">已转账</template>
                  <template v-else>已拒绝</template>
                </span>
              </template>
            </el-table-column>
            <el-table-column
              prop="deposited_amount"
              label="金额"
              align="center">
              <template slot-scope="scope">
                <span :class="scope.row.status!=3?'red':'green'" >
                  <template v-if="scope.row.status!=3">-</template>
                  <template v-else>+</template>
                  {{scope.row.withdraw_amount}}
                </span>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page.sync="page.currentPage"
            :page-size="page.pageSize"
            :total="page.total"
            @current-change="changePage"
            v-show="page.total > page.pageSize"
            >
          </el-pagination>
        </div>
      </div>

      <el-dialog title="选择银行卡" :visible.sync="chooseBankIdVisible"  width="20%">
        <el-form ref="chooseBankForm" :model="chooseBankForm" label-width="auto" >
        <el-form-item label="银行卡" prop="bankId">
          <el-select v-model="chooseBankForm.bankId" placeholder="请选择">
            <el-option
              v-for="item in bankCard"
              :key="item.id"
              :label="`${item.bank_name}${item.account_no}`"
              :value="item.id"
            >
              {{item.account_name}}({{item.bank_name}}{{item.account_no}})
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleNext">确 认</el-button>
          <el-button type="info" @click="chooseBankIdVisible = false">返 回</el-button>
        </el-form-item>
        </el-form>
      </el-dialog>


      <el-drawer
        :title="editBankTitle"
        :visible.sync="editBankDrawer"
        direction="rtl"
        :before-close="handleClose">
        <el-form class="editBank" ref="form" :model="editBankCard" label-width="90px">
          <el-form-item label="真实姓名">
            <el-input v-model="editBankCard.account_name" placeholder="请输入您的真实姓名" :disabled="action == 'edit'"/>
          </el-form-item>
          <el-form-item label="身份证号">
            <el-input v-model="editBankCard.identity_card" placeholder="请输入您的身份证号码"/>
          </el-form-item>
          <el-form-item label="开户银行">
            <el-input v-model="editBankCard.bank_name" placeholder="请输入您的开户银行"/>
          </el-form-item>
          <el-form-item label="银行卡卡号">
            <el-input v-model="editBankCard.account_no" placeholder="请输入您的银行卡卡号"/>
          </el-form-item>
          <el-form-item label="预留手机号">
            <el-input v-model="editBankCard.phone" placeholder="请输入您的预留手机号"/>
          </el-form-item>
          <el-form-item>
            <el-button type="primary"  @click="onSave">保存</el-button>
          </el-form-item>
        </el-form>
      </el-drawer>
    </div>
  </div>
</template>

<script>
import {getBankAccountList,saveBankAccount,editBankAccount,deleteBankAccount } from "@/api/shop/bank.js"
import { getWithdrawalData,saveWithdrawalData, getWithdrawalList } from "@/api/shop/withdrawal.js"
import {getCurrency, getShopType} from "@/api/api"
import { mapState, mapActions, store } from "vuex";
import UserMenu from "@/components/userMenu";

export default {
  name: 'userWithdrawal',
  props: [],
  components: {
    UserMenu
  },
  computed: {
  },
  data() {
    return {
      form:{
        bankId:null,
        withdrawalAmount:null,
      },
      page:{
        currentPage: 1,
        pageSize:10,
        total:0,
        status:'-1',
      },
      withdrawRecordOptions:[
        {status:'-1',label:'全部'},
        {status:'0',label:'待审核'},
        {status:'1',label:'待转账'},
        {status:'2',label:'已转账'},
        {status:'3',label:'已拒绝'}
      ],
      action:null,
      bankCard:{},
      withdrawalData:{},
      tableData:[],
      editBankDrawer:false,
      chooseBankIdVisible:false,
      chooseBankForm:{},
      editBankTitle:'',
      editBankCard:{},
      editBankCardList:[],
      date:'',
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() > Date.now();
        },
      }
    }
  },
  async mounted() {
    this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    getCurrency(){
      return getCurrency()
    },
    handleClick(tab, event) {
      this.page.status = tab.name;
      this.getWithdrawalList()
    },
    async init(){
      this.getBankAccountList()
      this.getWithdrawalData()
      this.getWithdrawalList()
    },
    async getBankAccountList(){
      this.loadingOpen();
      const params = {
      };
      var response = await getBankAccountList()
      this.loadingStop();
      if (response.head.code == '00') {
        this.bankCard = response.body.get_bank_account_list_models;
        this.editBankCardList = JSON.parse(JSON.stringify(this.bankCard))
       // this.editBankCard = this.editBankCardList[0]
      }
    },
    async getWithdrawalData(){
      this.loadingOpen();
      const params = {
        id:this.withdrawalData.id
      };
      var response = await getWithdrawalData(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.withdrawalData = response.body
        this.form.bankId = this.withdrawalData.id
      }
    },
    onSubmit(){
      var btn = true
      var amount = this.form.withdrawalAmount
      var message = ''
      if(amount<=0 || amount == null || amount == undefined){
        message='提取金额不能为空'
        btn = false
      }
      if(this.withdrawal_total_amount < amount){
        message = '提取金额超过可提取金额'
        btn = false
      }
      if (amount.toString().split(".")[1]){
        if (amount.toString().split(".")[1].length > 2){
          message = '提现余额不能超过两位小数,请重新输入'
          btn = false
        }
      }
      if(btn){
        this.saveWithdrawalData()
      }else{
        this.$notify({
          message: message,
          type: 'warning'
        });
      }

    },
    async saveWithdrawalData(){
      this.loadingOpen();
      const params = {
        id: this.form.bankId,
        withdrawal_amount: this.form.withdrawalAmount,
      };
      var response = await saveWithdrawalData(params)
      this.loadingStop();
      if (response.head.code == '00') {
        if (response.body.success) {
          this.$notify({
            message: '提现成功，请等待审核',
            type: 'success'
          });

        } else {
          if (response.head.message) {
            this.$notify.error({
              message: response.head.message
            });
          }else {
            this.$notify.error({
              message: '提现失败'
            });
          }
        }
        this.init();
      }
    },
    async getWithdrawalList(){
      this.loadingOpen();
      const params = {
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
        status: Number(this.page.status),
      };
      if(this.date){
        params.start = this.date[0]
        params.end = this.date[1]
      }
      var response = await getWithdrawalList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.tableData = response.body.get_withdraw_lists_model_list;
        this.page.total = response.body.total;
      }
    },
    withdrawalAll(){
      this.form.withdrawalAmount = this.withdrawalData.withdrawal_total_amount
    },
    changePage(){
      this.getWithdrawalList()
    },
    openEditBankDrawer(){
      //选择修改哪一张银行卡
      this.getBankAccountList()
      if (this.editBankCardList && this.editBankCardList.length > 1) {
        this.chooseBankIdVisible = true;
      }else if (this.editBankCardList.length === 1) {
        this.editBankCard = this.editBankCardList[0]
         this.editBankDrawer = true
        this.editBankTitle = '修改银行卡信息'
        this.action = 'edit'
      }else{
        this.$message({
          message:'请添加银行卡',
          type:'error'
        })
        return
      }

     // this.editBankDrawer = true
    },
    handleNext() {
      if (this.chooseBankForm.bankId == null) {
        this.$message({
          message: '请选择需要修改的银行卡',
          type: 'error'
        })
        return
      }
      this.action = 'edit'
      this.editBankTitle = '修改银行卡信息'
      this.chooseBankIdVisible = false;
      this.editBankCard = this.editBankCardList.filter(item => this.chooseBankForm.bankId === item.id)[0];
      this.editBankDrawer = true

    },

    addBankCard(){
      this.action = 'add'
      this.editBankTitle = '添加银行卡信息'
      this.editBankDrawer = true
      this.editBankCard = {}
    },

    handleClose(){
      this.editBankDrawer = false
    },
    async onSave(){
      var btn = true
      var message = ''
      this.editBankCard
      if(this.editBankCard.account_name == null || this.editBankCard.account_name.trim() == ""){
        message = '真实姓名不能为空'
        btn = false;
      }
      if (this.editBankCard.identity_card == null || this.editBankCard.identity_card.trim() == ""){
        message = '身份证号不能为空';
        btn = false;
      }
      if (this.editBankCard.bank_name == null || this.editBankCard.bank_name.trim() == ""){
        message = '开户银行不能为空';
        btn = false;
      }
      if (this.editBankCard.account_no == null || this.editBankCard.account_no.trim() == ""){
        message = '银行卡卡号不能为空';
        btn = false;
      }
      if (this.editBankCard.phone == null || this.editBankCard.phone.trim() == ""){
        message = '预留手机号不能为空';
        btn = false;
      }
      if(btn){
        this.loadingOpen();
        const params = this.editBankCard;
        if (this.editBankCard.id == null){
          var response = await saveBankAccount(params)
          this.loadingStop();
          if (response.head.code == '00') {
          }
        }else{
          var response = await editBankAccount(params)
          this.loadingStop();
          if (response.head.code == '00') {
          }
        }
        this.editBankDrawer = false
        this.init()
      }else{
        this.$notify({
          message: message,
          type: 'warning'
        });
      }
    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .h1{
      height: 40px;
      border-bottom: 1px solid #ddd;
      font-size: 18px;
      color: #000;
      text-indent: 10px;
      display: flex;
      justify-content: space-between;
    }
  }
}
.withdrawal::v-deep{
  .withdrawal_form{
    padding-top: 20px;
    width: 100%;
    max-width: 500px;
    .withdrawal_form_p{
      font-size: 14px;
      margin-top: 10px;
      line-height:22px;
      color:#888;
      i{
        color: $redColor;
        font-size: 18px;
        margin-right: 5px;
      }
    }
    .el-form-item__label{
      font-weight: normal;
      padding-right: 20px;
    }
    .el-form-item{
      margin-bottom: 5px;
    }
    .el-button{
      margin-top: 15px;
      padding: 15px 45px;
    }
    .el-form-item__error{
      position: initial;
    }
    .el-select{
      width: 100%;
      max-width: 500px;
    }
    .p{
      .span1{
        color:$redColor;
        margin: 0 5px;
      }
      .span2{
        cursor: pointer;
        text-decoration: underline;
      }
    }
  }
  .withdrawal_list{
    .el-tabs{
      position: relative;
    }
    .el-tabs-date{
      position: absolute;
      right: 5px;
      top: 3.5px;
    }
    .el-tabs__header{
      margin: 0px;
    }
    .el-tabs__nav-wrap::after{
      height: 1px;
    }
    .el-tabs__active-bar{
      background-color:$redColor
    }
    .el-tabs__item.is-active{
      color:$redColor;
    }
    .el-tabs__item:hover{
      color:$redColor;
    }
    .el-tabs__item{
      font-size: 18px;
      padding: 0 20px;
    }
    .el-table{
      .span1{
        text-decoration: underline;
        cursor: pointer;
      }
      .red{
        color: #ff0000;
      }
      .green{
        color: #449745;
      }
      // th{
      //   text-align: center;
      // }
      // td{
      //   text-align: center;
      // }

    }
  }

}
.editBank::v-deep{
  padding: 10px;
  .el-form-item__label{
    font-weight: normal;
  }
}
</style>
