<template>
  <div class="user">
    <div class="layout">
      <div class="user_main changePassword">
        <h1 class="h1">发票</h1>
        <div class="changePassword_form">
          <el-form ref="invoice" :model="invoice" :rules="rules" label-width="120px">
            <el-form-item v-if="!billStatus" label="状态：">
              <span class="amount-red">{{ invoice.bill_status | billStatusFormat }}</span>
            </el-form-item>
            <el-form-item v-if="invoice.bill_remark" label="备注：">
              <div>{{ invoice.bill_remark || '-' }}</div>
            </el-form-item>
            <el-form-item label="发票类型">
              <div v-if="billStatus">
                <el-input value="电子普通发票" readonly />
              </div>
              <div v-else>{{ invoice.bill_type | billTypeFormat }}</div>
            </el-form-item>
            <el-form-item label="抬头类型" prop="bill_header_type">
              <div v-if="billStatus">
                <el-radio v-model="invoice.bill_header_type" label="个人">个人</el-radio>
                <el-radio v-model="invoice.bill_header_type" label="企业">企业</el-radio>
              </div>
              <div v-else>{{ invoice.bill_header_type }}</div>
            </el-form-item>
            <el-form-item label="发票抬头" prop="bill_header_content">
              <div v-if="billStatus">
                <el-input v-model="invoice.bill_header_content" />
              </div>
              <div v-else>{{ invoice.bill_header_content }}</div>
            </el-form-item>
            <el-form-item label="手机号码" prop="bill_receiver_phone">
              <div v-if="billStatus">
                <el-input v-model="invoice.bill_receiver_phone" />
              </div>
              <div v-else>{{ invoice.bill_receiver_phone }}</div>
            </el-form-item>
            <el-form-item label="邮箱" prop="bill_receiver_email">
              <div v-if="billStatus">
                <el-input v-model="invoice.bill_receiver_email" />
              </div>
              <div v-else>{{ invoice.bill_receiver_email }}</div>
            </el-form-item>
            <div v-if="invoice.bill_header_type === '企业'">
              <el-form-item label="税号" prop="bill_tax">
                <div v-if="billStatus">
                  <el-input v-model="invoice.bill_tax" />
                </div>
                <div v-else>{{ invoice.bill_tax }}</div>
              </el-form-item>
              <el-form-item label="开户银行" prop="bill_deposit_bank">
                <div v-if="billStatus">
                  <el-input v-model="invoice.bill_deposit_bank" />
                </div>
                <div v-else>{{ invoice.bill_deposit_bank }}</div>
              </el-form-item>
              <el-form-item label="银行账号" prop="bill_deposit_account">

                <div v-if="billStatus">
                  <el-input v-model="invoice.bill_deposit_account" />
                </div>
                <div v-else>{{ invoice.bill_deposit_account }}</div>
              </el-form-item>
              <el-form-item label="企业地址" prop="bill_enterprise_address">

                <div v-if="billStatus">
                  <el-input v-model="invoice.bill_enterprise_address" />
                </div>
                <div v-else>{{ invoice.bill_enterprise_address }}</div>
              </el-form-item>
              <el-form-item label="企业电话" prop="bill_enterprise_telephone">

                <div v-if="billStatus">
                  <el-input v-model="invoice.bill_enterprise_telephone" />
                </div>
                <div v-else>{{ invoice.bill_enterprise_telephone }}</div>
              </el-form-item>
            </div>
            <el-form-item v-if="invoice.bill_time" label="申请时间">
              <div>{{ invoice.bill_time }}</div>
            </el-form-item>
            <el-form-item>

              <el-button v-if="!billStatus && invoice.bill_status == 0" type="primary" @click="toggleEdit">修改发票</el-button>
              <div v-if="billStatus">
                <el-button v-if="invoice.bill_status == 0" type="primary" @click="onEdit">确定修改</el-button>
                <el-button v-if="newStatus" type="primary" @click="onSubmit">开票</el-button>
              </div>

            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions } from 'vuex'
import { saveInvoice, editInvoice, getInvoice } from '@/api/shop/takeInvoice'

export default {
  name: 'TakeInvoice',
  components: {
  },
  filters: {
    billStatusFormat(value) {
      if (value === 0) {
        return '未开票'
      } else {
        return '已开票'
      }
    },
    billTypeFormat(value) {
      if (value === 1) {
        return '电子发票'
      } else {
        return '未开票'
      }
    }
  },
  props: [],
  data() {
    const validatePass1 = (rule, value, callback) => {
      const reg = /^((\d{11})|^((\d{6,8}))$)$/
      if (!value) {
        callback(new Error('手机号码不能为空'))
      } else if (!reg.test(value)) {
        callback(new Error('手机号码格式不正确'))
      } else {
        callback()
      }
    }
    const validatePass2 = (rule, value, callback) => {
      const emailReg = new RegExp('^[a-z0-9]+([._\\-]*[a-z0-9])*@([a-z0-9]+[-a-z0-9]*[a-z0-9]+.){1,63}[a-z0-9]+$')
      if (!value) {
        callback(new Error('邮箱不能为空'))
      } else if (!emailReg.test(value)) {
        callback(new Error('邮箱格式不正确'))
      } else {
        callback()
      }
    }
    return {
      billStatus: 1,
      newStatus: 0,
      invoice: {
        id: null,
        bill_type: 1,
        bill_header_type: '个人',
        bill_header_content: null,
        bill_receiver_phone: null,
        bill_receiver_email: null,
        bill_enterprise_address: null,
        bill_enterprise_telephone: null,
        bill_deposit_bank: null,
        bill_deposit_account: null,
        bill_tax: null
      },
      id: null,
      rules: {
        bill_header_type: [
          { required: true, trigger: 'blur' }
        ],
        bill_header_content: [
          { required: true, trigger: 'blur', message: '发票抬头不能为空' }
        ],
        bill_receiver_phone: [
          { required: true, trigger: 'blur', validator: validatePass1 }
        ],
        bill_receiver_email: [
          { required: true, trigger: 'blur', validator: validatePass2 }
        ],
        bill_tax: [
          { required: true, trigger: 'blur', message: '税号不能为空' }
        ]
      }
    }
  },
  computed: {
  },
  async mounted() {
    await this.reset()
  },
  methods: {
    ...mapActions([
      'loadingOpen',
      'loadingStop',
      'loadingHide'
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    async reset() {
      this.invoice.id = this.$route.query.id
      const response = await getInvoice(this.invoice.id)
      if (response.body.bill_type === 1) {
        this.invoice = response.body
        this.billStatus = 0
      } else {
        this.newStatus = 1
      }
    },
    async init() {
      this.billStatus = 1
      this.newStatus = 0
      this.invoice = {
        id: null,
        bill_type: 1,
        bill_header_type: '个人',
        bill_header_content: null,
        bill_receiver_phone: null,
        bill_receiver_email: null,
        bill_enterprise_address: null,
        bill_enterprise_telephone: null,
        bill_deposit_bank: null,
        bill_deposit_account: null,
        bill_tax: null
      }
    },
    toggleEdit() {
      this.billStatus = 1
    },
    async onSubmit() {
      this.$refs['invoice'].validate(async(valid) => {
        if (valid) {
          if (this.invoice.bill_header_type === '个人') {
            this.invoice.bill_tax = null
            this.invoice.bill_deposit_bank = null
            this.invoice.bill_deposit_account = null
            this.invoice.bill_enterprise_address = null
            this.invoice.bill_enterprise_telephone = null
          }
          const response = await saveInvoice(this.invoice)
          if (response.body.success) {
            this.$notify({ type: 'success', message: '开发票成功!' })
            this.$router.back()
          } else {
            this.$notify({ type: 'warning', message: '开发票失败!' })
            this.$router.back()
          }
          return true
        } else {
          return false
        }
      })
    },
    async onEdit() {
      this.$refs['invoice'].validate(async(valid) => {
        if (valid) {
          if (this.invoice.bill_header_type === '个人') {
            this.invoice.bill_tax = null
            this.invoice.bill_deposit_bank = null
            this.invoice.bill_deposit_account = null
            this.invoice.bill_enterprise_address = null
            this.invoice.bill_enterprise_telephone = null
          }
          const response = await editInvoice(this.invoice)
          if (response.body.success) {
            this.$notify({ type: 'success', message: '修改发票成功!' })
            // this.$router.back()
            await this.init()
            await this.reset()
          } else {
            this.$notify({ type: 'warning', message: '修改发票失败!' })
            //  this.$router.back()
            await this.init()
            await this.reset()
          }
          return true
        } else {
          return false
        }
      })
    }
  }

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
    }
  }
}
.changePassword::v-deep{
  .changePassword_form{
    padding-top: 20px;
    width: 100%;
    max-width: 500px;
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
  }

}

</style>
