<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="仓库" prop="warehouseId">
        <!-- <el-select v-model="queryParams.warehouseId" filterable="" placeholder="请选择仓库">
          <el-option
            v-for="(value, key) in warehouseIdOptions"
            :key="key"
            :label="value"
            :value="parseInt(key)"
          ></el-option>
        </el-select> -->
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" filterable>
          <el-option
            v-for="item in warehouseIdOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)"
          >
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="盘点状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择盘点状态">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="盘点时间" prop="indateRange">
        <el-date-picker
          v-model="indateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item label="子仓库" prop="warehouseSubId">
        <el-select v-model="queryParams.warehouseSubId" placeholder="请选择子仓库" filterable clearable>
          <el-option
            v-for="item in warehouseSubOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)">
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
          </el-option>
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" v-hasPermi="['erp:check:list']" @click="handleQuery">
          搜索
        </el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="primary"-->
      <!--          icon="el-icon-plus"-->
      <!--          size="mini"-->
      <!--          @click="handleAdd"-->
      <!--          v-hasPermi="['erp:check:add']"-->
      <!--          v-preventReClick-->
      <!--        >新增-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="success"-->
      <!--          icon="el-icon-edit"-->
      <!--          size="mini"-->
      <!--          :disabled="single"-->
      <!--          @click="handleUpdate"-->
      <!--          v-hasPermi="['erp:check:edit']"-->
      <!--        >修改</el-button>-->
      <!--      </el-col>-->
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          v-if="status === '0'"-->
      <!--          type="danger"-->
      <!--          icon="el-icon-delete"-->
      <!--          size="mini"-->
      <!--          :disabled="multiple"-->
      <!--          @click="handleDelete"-->
      <!--          v-hasPermi="['erp:check:remove']"-->
      <!--        >删除</el-button>-->
      <!--      </el-col>-->
      <!-- <el-col :span="1.5">
         <el-button
           type="warning"
           icon="el-icon-download"
           size="mini"
           @click="handleExport"
           v-hasPermi="['erp:check:export']"
         >导出</el-button>
       </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="checkList" @selection-change="handleSelectionChange">
      <!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="盘点编号" align="center" prop="id" v-if="true"/>
      <el-table-column label="仓库" align="center" prop="warehouseName"/>
      <el-table-column label="子仓库" align="center" prop="warehouseSubName"/>
      <el-table-column label="盘点时间" align="center" prop="checkTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.checkTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="盘点人" align="center" prop="operatorName"/>
      <el-table-column label="盘点状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatStockCheckStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="approverName"/>
      <el-table-column label="拒绝理由" align="center" prop="rejectReason"/>
      <el-table-column label="备注" align="center" prop="remark"/>
      <!--      <el-table-column label="调节单id" align="center" prop="adjustId" :formatter="adjustIdFormat" />-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <!--          <el-button-->
          <!--            v-if="scope.row.status === 0"-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            icon="el-icon-edit"-->
          <!--            @click="handleUpdate(scope.row)"-->
          <!--            v-hasPermi="['erp:check:edit']"-->
          <!--            v-preventReClick-->
          <!--          >修改-->
          <!--          </el-button>-->
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:check:edit']"
            v-preventReClick
          >查看
          </el-button>
          <el-button
            v-if="scope.row.status === 4"
            size="mini"
            type="text"
            icon="el-icon-upload"
            @click="handleApprove(scope.row)"
            v-hasPermi="['erp:check:approve']"
            v-preventReClick
          >审核
          </el-button>
          <!--          <el-button-->
          <!--            v-if="scope.row.status === 0"-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            icon="el-icon-delete"-->
          <!--            @click="handleDelete(scope.row)"-->
          <!--            v-hasPermi="['erp:check:remove']"-->
          <!--            v-preventReClick-->
          <!--          >删除-->
          <!--          </el-button>-->
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改盘点单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <!--      <el-dialog title="选择库存" :visible.sync="selectDialogVisible"  append-to-body width="50%">-->
      <!--        <inventoryComponents-dialog   @setInventory="setInventory" :logo="myid.id"  ref="detailDialog"></inventoryComponents-dialog>-->
      <!--      </el-dialog>-->
      <el-dialog title="选择仓库" :visible.sync="selectDialogVisible" append-to-body width="50%">
        <warehouseQuery-dialog @setWarehouse="setWarehouse" v-bind:z-index="1" ref="warehouseQuery"
        ></warehouseQuery-dialog>
      </el-dialog>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px" v-lo>
        <!--        <el-form-item label="仓库" v-if="!form.warehouseId" prop="warehouseId">-->
        <!--          <el-input  @focus="handleSelectWarehouse()" v-model="form.warehouseId" placeholder="请选择仓库" >-->
        <!--            <i slot="suffix"  @click="handleSelectWarehouse()" class="el-input__icon el-icon-search"></i>-->
        <!--          </el-input>-->
        <!--        </el-form-item>-->
        <el-form-item label="仓库" prop="warehouseId">
          <!-- <el-input  @focus="handleSelectWarehouse()" v-model="form.warehouseName" placeholder="请选择仓库" >
            <i slot="suffix"  @click="handleSelectWarehouse()" class="el-input__icon el-icon-search"></i>
          </el-input> -->
          <el-select v-model="form.warehouseId" placeholder="请选择仓库" filterable @change="warehouseChange">
            <el-option
              v-for="item in enableWarehouseIdOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)"
            >
              <span style="float: left">{{ item.value }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            type="textarea"
            :autosize="{ minRows: 2, maxRows: 4}"
            placeholder="请输入备注"
            v-model="form.remark"
          >
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>创 建</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCheck, delCheck, addCheck, exportCheck } from '@/api/erp/check'
import warehouseQuery from '@/views/erp/components/WarehouseQuery.vue'
import { listWarehouse } from '@/api/erp/warehouse'
import { ErpStockCheckStatusEnum } from '@/enums/erp/ErpStockCheckEnum'
import {listWarehouseSub } from "@/api/erp/warehouseSub"

export default {
  name: 'Check',
  components: {
    'warehouseQuery-dialog': warehouseQuery
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      //仓库id
      myid: { id: '' },
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 盘点单表格数据
      checkList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 盘点单ID字典
      idOptions: [],
      isHaveSubmitCreate: false,
      //用户字典
      userOptions: [],
      indateRange: [],
      enableWarehouseIdOptions: [],
      //控制库存弹框
      selectDialogVisible: false,
      // 仓库ID字典
      warehouseIdOptions: [],
      // 盘点时间字典
      checkTimeOptions: [],
      // 操作人字典
      creatorOptions: [],
      // 审核时间字典
      approveTimeOptions: [],
      // 审核人字典
      approverOptions: [],
      // 状态：0->创建；1->已批准；2->拒绝；字典
      statusOptions: ErpStockCheckStatusEnum,
      // 拒绝理由字典
      rejectReasonOptions: [],
      // 附言字典
      remarkOptions: [],
      // 调节单id字典
      adjustIdOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseId: null,
        checkTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        status: null,
        rejectReason: null,
        adjustId: null,
        warehouseSubId: null,
      },
      operatorList: [],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        warehouseName: [
          { required: true, message: '仓库不能为空', trigger: 'change' }
        ]
      },
      //子仓库字典
      warehouseSubOptions: [],

    }
  },
  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getList()
      //获取仓库类型
      this.getDicts('sys_warehouse_type').then(response => {
        this.warehouseTypeOptions = response.data
        //获取仓库列表
        this.getWarehouseOptions(this.warehouseTypeOptions)
      })
      this.resetQuery()
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'Check') {
      from.meta.isUseCache = false
    }
    next()
  },
  created() {
  },
  filters: {
    formatStockCheckStatus(code) {
      for (const o of ErpStockCheckStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    /** 查询盘点单列表 */
    getList() {
      this.loading = true
      listCheck(this.addDateRange(this.queryParams, this.indateRange)).then(response => {
        this.checkList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    //控制盘点表新增
    handleSelectWarehouse() {
      this.selectDialogVisible = true
    },
    setWarehouse(data) {
      console.log(data)
      this.form.warehouseId = data.id
      this.form.warehouseName = data.name
      this.selectDialogVisible = false
    },
    // 盘点单ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id)
    },
    // 仓库ID字典翻译
    warehouseIdFormat(row, column) {
      if (this.warehouseIdOptions) {
        let len = this.warehouseIdOptions.length
        for (let i = 0; i < len; i++) {
          if (this.warehouseIdOptions[i].key == row.warehouseId) {
            row.warehouseName = this.warehouseIdOptions[i].value
            return this.warehouseIdOptions[i].value
          }
        }
        return row.warehouseId
      }

      return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId)
    },
    // 盘点时间字典翻译
    checkTimeFormat(row, column) {
      return this.selectDictLabel(this.checkTimeOptions, row.checkTime)
    },
    // 操作人字典翻译
    creatorFormat(row, column) {
      if (this.operatorList && this.operatorList.length > 0) {
        for (const o of this.operatorList) {
          if (o.id === row.creator) {
            return o.operatorName
          }
        }
        return ''
      }
    },
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return this.selectDictLabel(this.approveTimeOptions, row.approveTime)
    },
    // 审核人字典翻译
    approverFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id == row.approver) {
            row.approverName = this.userOptions[i].userName
            return this.userOptions[i].userName
          }
        }
        return row.approver
      }
    },
    // 状态：0->创建；1->已批准；2->拒绝；字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status)
    },
    addDateRange(params, dateRange) {
      var search = params
      search.inBeginTime = ''
      search.inEndTime = ''
      if (null != dateRange && '' != dateRange) {
        search.inBeginTime = dateRange[0]
        search.inEndTime = dateRange[1]
      }
      return search
    },
    // 拒绝理由字典翻译
    rejectReasonFormat(row, column) {
      return this.selectDictLabel(this.rejectReasonOptions, row.rejectReason)
    },
    // 附言字典翻译
    remarkFormat(row, column) {
      return this.selectDictLabel(this.remarkOptions, row.remark)
    },
    // 调节单id字典翻译
    adjustIdFormat(row, column) {
      return this.selectDictLabel(this.adjustIdOptions, row.adjustId)
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        warehouseId: null,
        warehouseName: null,
        checkTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        status: 0,
        rejectReason: null,
        remark: '',
        adjustId: null
      }
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.indateRange = []
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '创建盘点单'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      this.$router.push({
        path: '/erp/check/details',
        query: {
          id: id,
          status: row.status,
          approve: 0,
          warehouseId: row.warehouseId,
          warehouseSubId: row.warehouseSubId,
          warehouseName: row.warehouseName,
          warehouseSubName: row.warehouseSubName,
          remark: row.remark,
          creatorName: row.creatorName,
          checkTime: row.checkTime,
          approverName: row.approverName,
          approveTime: row.approveTime,
          rejectReason: row.rejectReason
        }
      })
    },
    //审核
    handleApprove(row) {
      this.reset()
      const id = row.id || this.ids
      this.$router.push({
        path: '/erp/check/details',
        query: {
          id: id,
          status: row.status,
          approve: 1,
          warehouseId: row.warehouseId,
          warehouseSubId: row.warehouseSubId,
          warehouseName: row.warehouseName,
          warehouseSubName: row.warehouseSubName,
          remark: row.remark,
          creatorName: row.creatorName,
          checkTime: row.checkTime,
          approverName: row.approverName,
          approveTime: row.approveTime,
          rejectReason: row.rejectReason
        }
      })
    },
    /** 提交按钮 */
    submitForm() {

      this.$refs['form'].validate(valid => {
        if (valid) {
          let params = new URLSearchParams()
          params.append('id', this.form.warehouseId)
          params.append('remark', this.form.remark)

          const loading = this.$loading({
            lock: true,
            text: 'Loading',
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          })
          addCheck(params).then(response => {

            loading.close()
            this.msgSuccess('新增成功')
            this.open = false
            // this.getList();
            console.log('create ', this.form.warehouseName)
            this.$router.push({
              path: '/erp/check/details',
              query: {
                id: response.data,
                status: 0,
                approve: 0,
                warehouseId: this.form.warehouseId,
                warehouseName: this.form.warehouseName,
                remark: this.form.remark,
                creatorName: this.form.creatorName,
                checkTime: this.form.checkTime,
                approverName: this.form.approverName,
                approveTime: this.form.approveTime,
                rejectReason: this.form.rejectReason
              }
            })
          }).catch(() => {
            loading.close()
          })
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除盘点单编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delCheck(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有盘点单数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportCheck(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    getWarehouseOptions(warehouseTypeOptions) {

      var warehouseQueryParams = { pageNum: 0, pageSize: 99999999 }
      listWarehouse(warehouseQueryParams).then(response => {
        var warehouseList = response.rows
        var len = warehouseList.length
        var optionObj = null
        var optionArr = []
        var enableArr = []
        for (var i = 0; i < len; i++) {
          optionObj = {}
          optionObj.key = warehouseList[i].id
          optionObj.value = warehouseList[i].name
          optionObj.type = warehouseList[i].type
          for (var a = 0; a < warehouseTypeOptions.length; a++) {
            if (warehouseTypeOptions[a].dictValue == optionObj.type) {
              optionObj.typeName = warehouseTypeOptions[a].dictLabel
            }
          }
          if (warehouseList[i].status == 1) {//有效
            enableArr.push(optionObj)
          }
          optionArr.push(optionObj)
        }
        this.enableWarehouseIdOptions = enableArr
        this.warehouseIdOptions = optionArr
        this.getWarehouseSubOptions(this.warehouseIdOptions);
      })
    },
    warehouseChange(value) {
      var len = this.warehouseIdOptions.length
      for (var i = 0; i < len; i++) {
        if (value == this.warehouseIdOptions[i].key) {
          this.form.warehouseType = this.warehouseIdOptions[i].type
          this.form.warehouseName = this.warehouseIdOptions[i].value
          break
        }
      }
    },
    getWarehouseSubOptions(warehouseIdOptions) {
      listWarehouseSub().then(response => {
        const warehouseSubList = response.rows;
        const len = warehouseSubList.length;
        let optionObj = null;
        const optionArr = [];
        this.warehouseSubOptions = [];
        if (len > 0) {
          for (let i = 0; i < len; i++) {
            optionObj = {};
            optionObj.key = warehouseSubList[i].id;
            optionObj.value = warehouseSubList[i].name;
            for (let a = 0; a < warehouseIdOptions.length; a++) {
              if (warehouseIdOptions[a].key === warehouseSubList[i].warehouseId) {
                optionObj.typeName = warehouseIdOptions[a].value
              }
            }
            optionArr.push(optionObj);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },
  }
}
</script>
