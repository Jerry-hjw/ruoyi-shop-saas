<template> 
  <el-dialog title="上传材料" :visible.sync="open" width="600px" append-to-body>
    <el-form ref="form" :model="form" :rules="rules" label-width="auto">
      <el-row>
        <el-card class="filter-container" style="border: none" shadow="never">
          <div slot="header">
            <h4>上传材料</h4>
          </div>
          <div>
            <el-form-item label="实际到账金额" prop="actualReceivedAmount">
              <el-input v-model="form.actualReceivedAmount" placeholder="请输入实际到账金额"/>
            </el-form-item>
          </div>
        </el-card>
      </el-row>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <el-button type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="cancel">取 消</el-button>
    </div>
  </el-dialog>
</template>

<script>
  export default {
    name: 'UploadMaterialDialog',
    props: {
      orderId: String
    },
    computed: {
      visible: {
        get() {
          return this.value;
        },
        set(visible) {
          this.value = visible;
        }
      }
    },
    data() {
      return {
        open: false,
        loading: true,
        form: {
          actualReceivedAmount: null,
          receipt_voucher: null
        },
        rules: {},
      }
    },
    methods: {
      /** 提交按钮 */
      submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            alert('提交' + this.orderId)
          }
        });
      },
      cancel() {
        this.open = false;
        this.reset();
      },
    }
  }
</script>

<style scoped></style>


