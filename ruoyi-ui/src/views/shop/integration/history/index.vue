<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item v-if="this.$route.params.id === undefined" label="会员名" prop="memberUsername">
        <el-input
          v-model="queryParams.memberUsername"
          placeholder="请输入会员名"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机号码" prop="phone">
        <el-input
          v-model="queryParams.phone"
          placeholder="请输入手机号码"
          clearable
          size="small"
          maxlength="60"
        />
      </el-form-item>
      <el-form-item label="积分类型" prop="sourceType"> <!-- 积分获取类型 -->
        <el-select v-model="queryParams.sourceType" filterable clearable size="small">
          <el-option
            v-for="dict in sourceTypeEnum"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <!--      <el-form-item label="积分改变类型" prop="changeType">-->
      <!--        <el-select v-model="queryParams.changeType" filterable clearable size="small">-->
      <!--          <el-option-->
      <!--            v-for="dict in changeTypeOptions"-->
      <!--            :key="dict.dictValue"-->
      <!--            :label="dict.dictLabel"-->
      <!--            :value="dict.dictValue"-->
      <!--          />-->
      <!--        </el-select>-->
      <!--      </el-form-item>-->
      <el-form-item label="时间段" prop="createTime">
        <el-date-picker
          v-model="dateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
        >导出</el-button>
      </el-col>
    </el-row>
    <el-table v-loading="loading" :data="historyList" @selection-change="handleSelectionChange">
      <el-table-column label="会员名" align="center" prop="memberUsername"/>
      <el-table-column label="手机号" align="center" prop="phone"/>
      <el-table-column label="变动前积分" align="center" prop="beforeIntegration">
        <template slot-scope="scope">
          <span>
            {{ scope.row.beforeIntegration != null ? numberFormat(scope.row.beforeIntegration) : "" }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="存入积分" align="center" prop="changeCount">
        <template slot-scope="scope">
          <span>
            {{ scope.row.changeType === 0 ? "+" + numberFormat(scope.row.changeCount) : "" }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="支出积分" align="center" prop="changeCount">
        <template slot-scope="scope">
          <span>
            {{ scope.row.changeType === 1 ? "-" + numberFormat(scope.row.changeCount) : "" }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="变动后积分" align="center" prop="changeCount">
        <template slot-scope="scope">
          <span>
            {{ scope.row.changeType === 0 ? numberFormat(scope.row.beforeIntegration + scope.row.changeCount) : numberFormat(scope.row.beforeIntegration - scope.row.changeCount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="积分类型" align="center" prop="sourceType" :formatter="sourceTypeOptionsFormat"/>
      <el-table-column label="操作管理员" align="center">
        <template slot-scope="scope">
          <span>
            {{ scope.row.operateMan ? scope.row.operateMan : '' }}
          </span>
          <!--          <span>-->
          <!--           {{ scope.row.operateNote ? '（' + scope.row.operateNote + '）' : '' }}-->
          <!--          </span>-->
        </template>
      </el-table-column>
      <el-table-column label="时间" align="center" sortable prop="createTime">
        <template slot-scope="scope">
          <span>
            {{ scope.row.createTime ? parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') : 'N/A' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column width="500" label="备注" align="left">
        <template slot-scope="scope">
          <span>
            {{ scope.row.operateNote && scope.row.operateNote !== '' ? scope.row.changeDescription + '（' + scope.row.operateNote + '）' : scope.row.changeDescription }}
          </span>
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

  </div>
</template>

<script>
  import {getIntegrationHistory,exportIntegrationHistory} from "@/api/shop/integration";
  import {IntegrationSourceType} from "@/enums/shop/integrationEnum";

  export default {
    name: "History",
    data() {
      return {

        sourceTypeEnum : IntegrationSourceType,

        // 遮罩层
        loading: true,
        // 选中数组
        ids: [],
        // 非单个禁用
        single: true,
        // 非多个禁用
        multiple: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 积分历史记录表格数据
        historyList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 积分来源：0-&gt;登录；1-&gt;评论；2-&gt;注册；-1-&gt;管理员修改字典
        idOptions: [],
        // 会员ID字典
        memberIdOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        // 改变类型：0-&gt;增加；1-&gt;减少字典
        changeTypeOptions: [],
        // 积分改变数量字典
        changeCountOptions: [],
        // 操作人员字典
        operateManOptions: [],
        // 操作备注字典
        operateNoteOptions: [],
        // 积分来源：0-&gt;登录；1-&gt;评论；2-&gt;注册；-1-&gt;管理员修改字典
        sourceTypeOptions: [],
        dateRange: [],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          memberId: null,
          phone:null,
          changeType: null,
          beforeIntegration: null,
          changeCount: null,
          operateMan: null,
          operateNote: null,
          sourceType: null,
          memberUsername: null,
          changeDescription: null,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {}
      };
    },
    beforeRouteLeave (to, from, next) {
      if (to.name === 'MemberIntegrationIndex' && this.$route.params.id) {
        to.meta.isUseCache = true;
      }
      next();
    },
    created() {
      this.getList();
      this.getDicts("shop_integration_source_type").then(response => {
        this.sourceTypeOptions = response.data;
      });
      this.getDicts("shop_integration_change_type").then(response => {
        this.changeTypeOptions = response.data;
      });
    },
    methods: {
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有商城会员数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportIntegrationHistory(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      },
      /** 查询积分历史记录列表 */
      getList() {
        const that = this;
        this.loading = true;

        if (that.$route.params.id) {
          that.queryParams.memberId = that.$route.params.id
        }

        getIntegrationHistory(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
          // console.log('response.rows', response.rows)
          this.historyList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      sourceTypeOptionsFormat(row, column) {
        for(const e of this.sourceTypeEnum) {
          if (row.sourceType === e.code) {
            return e.name;
          }
        }
        // return this.selectDictLabel(this.sourceTypeOptions, row.sourceType);
      },
      // 取消按钮
      cancel() {
        this.open = false;
        this.reset();
      },
      // 表单重置
      reset() {
        this.form = {
          id: null,
          memberId: null,
          createTime: null,
          changeType: null,
          changeCount: null,
          operateMan: null,
          operateNote: null,
          sourceType: null
        };
        this.resetForm("form");
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm("queryForm");
        this.dateRange = [];
        this.handleQuery();
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id)
        this.single = selection.length !== 1
        this.multiple = !selection.length
      }
    }
  };
</script>
