<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="会员名" prop="username">
        <el-input
          v-model="queryParams.username"
          placeholder="请输入会员名"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname">
        <el-input
          v-model="queryParams.nickname"
          placeholder="请输入昵称"
          clearable
          size="small"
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
      <el-form-item label="会员注册时间" prop="dateRange">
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
          type="success"
          icon="el-icon-edit"
          size="mini"
          @click="handleIntegrationModify"
          v-hasPermi="['shop:attributeType:edit']"
        >积分管理
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:attributeType:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="memberList" @selection-change="handleSelectionChange">
      <el-table-column label="会员名" align="center" prop="username"/>
      <el-table-column label="手机号" align="center" prop="phone"/>
      <el-table-column label="可用积分" align="center">
        <template slot-scope="scope">
          <span>
            {{ scope.row.integration ? numberFormat(scope.row.integration) : scope.row.integration }}
          </span>
        </template>
      </el-table-column>
      <!--      <el-table-column label="会员等级" align="center" prop="memberLevelId" :formatter="memberLevelIdFormat"/>-->
      <el-table-column label="累计获取积分" align="center">
        <template slot-scope="scope">
          <span>
            {{
              scope.row.historyIntegration ? numberFormat(scope.row.historyIntegration) : scope.row.historyIntegration
            }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="会员注册时间" align="center">
        <template slot-scope="scope">
          <span>
            {{ scope.row.createTime ? parseTime(scope.row.createTime, '{y}-{m}-{d}') : 'N/A' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" :sortable=false>
        <template slot-scope="scope">
          <el-button size="mini"
                     type="text"
                     @click="toCouponHistory(scope.$index, scope.row)">查看明细
          </el-button>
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

    <el-dialog :title="title" :visible.sync="open" width="30%" append-to-body>
      <el-card class="box-card" shadow="never">
        <el-form ref="form" :model="form" :rules="rules" label-width="auto">
          <el-form-item label="会员" prop="memberId">
            <el-select
              v-model="form.memberId"
              style="width:92%"
              filterable
              remote
              reserve-keyword
              placeholder="用户名/手机号"
              :remote-method="searchMember"
              :loading="member.selectLoading">
              <el-option
                v-for="item in member.list"
                :key="item.memberId"
                :label="item.memberUsername + ' - ' + item.memberPhone + '（当前积分：' + numberFormat(item.memberIntegration) + '）'"
                :value="item.memberId">
                <span style="float: left">{{ item.memberUsername }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">{{ item.memberPhone }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="操作积分" prop="changeCount">
            <el-col :span="6">
              <el-select v-model="form.changeType">
                <el-option
                  v-for="dict in changeTypeOptions"
                  :key="dict.dictValue"
                  :label="dict.dictLabel"
                  :value="parseInt(dict.dictValue)"
                />
              </el-select>
            </el-col>
            <el-col :span="16">
              <el-input
                placeholder="请输入积分"
                v-model="form.changeCount">
                <template slot="append">分</template>
              </el-input>
            </el-col>
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              type="textarea"
              style="width:92%"
              :autosize="{ minRows: 5, maxRows: 10}"
              v-model="form.operateNote">
            </el-input>
          </el-form-item>
        </el-form>
      </el-card>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="confirm('form')">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
  import {listMember, getMember, changeMemberStatus, memberLevel, fetchSimpleList,exportIntegration} from "@/api/shop/member";
  import {changeIntegration} from "@/api/shop/integration";
  import {getSysConfigByConfigKey} from "@/api/system/config";

  const validateIntegrationInteger = (rule, value, callback) => {
    if (!value) {
      return callback(new Error('积分不能为空'));
    }
    setTimeout(() => {
      if (!Number(value)) {
        callback(new Error('只能输入正整数'));
      } else {
        const re = /^[0-9]*[1-9][0-9]*$/;
        const rsCheck = re.test(value);
        if (!rsCheck) {
          callback(new Error('只能输入正整数'));
        } else if (Number(value) > 999999990) {
          callback(new Error('积分不能超过 1,000,000,000'));
        } else {
          callback();
        }
      }
    }, 0);
  };

  export default {
    name: "MemberIntegrationIndex",
    data() {
      return {
        isReadOnly: false,
        iconImg: undefined,
        iconFiles: null,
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
        // 商城会员表格数据
        memberList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // ID字典
        idOptions: [],
        // 会员等级字典
        memberLevelIdOptions: [],
        // 用户名字典
        usernameOptions: [],
        // 密码字典
        passwordOptions: [],
        // 昵称字典
        nicknameOptions: [],
        // 手机号码字典
        phoneOptions: [],
        // 性别字典
        genderOptions: [],
        // 帐号启用状态:0-&gt;禁用；1-&gt;启用字典
        statusOptions: [],
        // 注册时间字典
        createTimeOptions: [],
        // 更新时间字典
        updateTimeOptions: [],
        // 头像字典
        iconOptions: [],
        // 生日字典
        birthdayOptions: [],
        // 所做城市字典
        cityOptions: [],
        // 职业字典
        jobOptions: [],
        // 个性签名字典
        personalizedSignatureOptions: [],
        // 用户来源字典
        sourceTypeOptions: [],
        // 积分字典
        integrationOptions: [],
        // 成长值字典
        growthOptions: [],
        // 剩余抽奖次数字典
        luckeyCountOptions: [],
        // 历史积分数量字典
        historyIntegrationOptions: [],
        changeTypeOptions: [],
        dateRange: [],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          username: null,
          nickname: null,
          phone:null
        },
        // 表单参数
        form: {
          memberId: null,
          changeType: 0,
          changeCount: null,
          operateNote: null,
        },
        // 表单校验
        rules: {
          memberId: [
            {
              required: true,
              message: "用户不能为空",
              trigger: "change"
            },
          ],
          changeCount: [
            {
              required: true,
              validator: validateIntegrationInteger,
              trigger: "change"
            },
          ],
        },
        fileMaxSize: 1,

        member: {
          list: [],
          selected: null,
          selectLoading: false
        },
      };
    },
    beforeRouteLeave(to, from, next) {
      to.meta.isUseCache = false;
      from.meta.isUseCache = false;
      next();
    },
    activated() {
      console.log(this.$route)
      if (!this.$route.meta.isUseCache) {
        this.getDicts("shop_integration_change_type").then(response => {
          this.changeTypeOptions = response.data;
        });
        this.getDicts("shop_member_gender").then(response => {
          this.genderOptions = response.data;
        });
        memberLevel().then(response => {
          this.memberLevelIdOptions = response.data;
        })
        this.getDicts("shop_member_status").then(response => {
          this.statusOptions = response.data;
        });
        this.getSysConfigByConfigKey({"configType": "file.config", "configKey": "file.max.size"});

        this.resetQuery(); // 重置并搜索
      }
    },
    created() {
    },
    methods: {
      confirm(formName) {
        this.$refs[formName].validate((valid) => {
          if (valid) {
            this.$confirm('是否确认修改积分该用户的积分?', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              changeIntegration(this.form).then(response => {
                this.open = false;
                this.$message({
                  type: 'success',
                  message: '修改成功!',
                  duration: 1000
                })
                this.getList()
              })
            })
          } else {
            // this.$message({
            //   message: '请正确填写信息',
            //   type: 'warning'
            // });
            return false;
          }
        });
      },
      searchMember(query) {
        if (query !== '') {
          this.member.selectLoading = true;
          fetchSimpleList({keyword: query}).then(response => {
            this.loading = false;
            let memberList = response.data;
            this.member.list = []; // 清空
            for (let i = 0; i < memberList.length; i++) {
              let item = memberList[i];
              this.member.list.push({  // 添加
                memberId: item.id,
                memberUsername: item.username,
                memberPhone: item.phone,
                memberIntegration: item.integration
              });
            }
          });
          this.member.selectLoading = false;
        } else {
          this.member.list = [];
        }
      },
      /** 积分管理確認按钮 */
      handleIntegrationModify() {
        // reset
        this.form.changeCount = null;
        this.form.changeType = 0;
        this.form.memberId = null;
        this.form.operateNote = null;
        this.member.list = [];

        this.title = '积分管理';
        this.open = true;
      },
      // 积分管理取消按钮
      cancel() {
        this.open = false;
      },
      openLoading() {
        this.loadingImg = this.$loading({
          lock: true,
          text: '拼命读取中',
          spinner: "el-icon-loading",
          background: "rgba(0, 0, 0, 0.7)"
        });
      },
      getFilePath(data) {
        return data?process.env.VUE_APP_BASE_API + data:null;
      },
      requestUploadIconImg(file) {
        this.iconFiles = file.file;
      },
      handleStatusChange(row) {
        let text = row.status === "1" ? '启用' : '禁用';
        this.$confirm('确认要' + text + row.username + '会员吗?', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: "warning"
        }).then(function () {
          return changeMemberStatus(row.id, row.status);
        }).then(() => {
          this.msgSuccess(text + '成功');
        }).catch(function () {
          row.status = row.status === "1" ? "0" : "1";
        });
      },
      handleDetails(row) {
        const id = row.id;
        this.$router.push({
          path: `/member/details/${id}`
        })
      },
      /** 查询商城会员列表 */
      getList() {
        this.loading = true;
        listMember(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
          this.memberList = response.rows;
          for (let i = 0; i < this.memberList.length; i++) {
            this.memberList[i].status = this.memberList[i].status.toString();
          }
          this.total = response.total;
          this.loading = false;
        });
      },
      // ID字典翻译
      idFormat(row, column) {
        return this.selectDictLabel(this.idOptions, row.id);
      },
      // 会员等级字典翻译
      memberLevelIdFormat(row, column) {
        return this.selectDictLabel(this.memberLevelIdOptions, row.memberLevelId);
      },
      // 用户名字典翻译
      usernameFormat(row, column) {
        return this.selectDictLabel(this.usernameOptions, row.username);
      },
      // 密码字典翻译
      passwordFormat(row, column) {
        return this.selectDictLabel(this.passwordOptions, row.password);
      },
      // 昵称字典翻译
      nicknameFormat(row, column) {
        return this.selectDictLabel(this.nicknameOptions, row.nickname);
      },
      // 手机号码字典翻译
      phoneFormat(row, column) {
        return this.selectDictLabel(this.phoneOptions, row.phone);
      },
      // 性别字典翻译
      genderFormat(row, column) {
        return this.selectDictLabel(this.genderOptions, row.gender);
      },
      // 帐号启用状态:0-&gt;禁用；1-&gt;启用字典翻译
      statusFormat(row, column) {
        return this.selectDictLabel(this.statusOptions, row.status);
      },
      // 注册时间字典翻译
      createTimeFormat(row, column) {
        return this.selectDictLabel(this.createTimeOptions, row.createTime);
      },
      // 更新时间字典翻译
      updateTimeFormat(row, column) {
        return this.selectDictLabel(this.updateTimeOptions, row.updateTime);
      },
      // 头像字典翻译
      iconFormat(row, column) {
        return this.selectDictLabel(this.iconOptions, row.icon);
      },
      // 生日字典翻译
      birthdayFormat(row, column) {
        return this.selectDictLabel(this.birthdayOptions, row.birthday);
      },
      // 所做城市字典翻译
      cityFormat(row, column) {
        return this.selectDictLabel(this.cityOptions, row.city);
      },
      // 职业字典翻译
      jobFormat(row, column) {
        return this.selectDictLabel(this.jobOptions, row.job);
      },
      // 个性签名字典翻译
      personalizedSignatureFormat(row, column) {
        return this.selectDictLabel(this.personalizedSignatureOptions, row.personalizedSignature);
      },
      // 用户来源字典翻译
      sourceTypeFormat(row, column) {
        return this.selectDictLabel(this.sourceTypeOptions, row.sourceType);
      },
      // 积分字典翻译
      integrationFormat(row, column) {
        return this.selectDictLabel(this.integrationOptions, row.integration);
      },
      // 成长值字典翻译
      growthFormat(row, column) {
        return this.selectDictLabel(this.growthOptions, row.growth);
      },
      // 剩余抽奖次数字典翻译
      luckeyCountFormat(row, column) {
        return this.selectDictLabel(this.luckeyCountOptions, row.luckeyCount);
      },
      // 历史积分数量字典翻译
      historyIntegrationFormat(row, column) {
        return this.selectDictLabel(this.historyIntegrationOptions, row.historyIntegration);
      },
      // 表单重置
      reset() {
        this.form = {
          id: null,
          memberLevelId: null,
          username: null,
          password: null,
          nickname: null,
          phone: null,
          gender: null,
          status: "1",
          createTime: null,
          updateTime: null,
          icon: null,
          birthday: null,
          city: null,
          job: null,
          personalizedSignature: null,
          sourceType: null,
          integration: null,
          growth: null,
          luckeyCount: null,
          historyIntegration: null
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
        this.queryParams.username = '';
        this.queryParams.nickname = '';
        this.queryParams.phone = null;
        this.dateRange = [];
        this.handleQuery();
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id)
        this.single = selection.length !== 1
        this.multiple = !selection.length
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.iconImg = undefined;
        this.isReadOnly = false;
        this.iconFiles = undefined;
        this.open = true;
        this.title = "添加商城会员";
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        this.isReadOnly = true;
        this.iconImg = undefined;
        this.iconFiles = undefined;
        const id = row.id || this.ids
        getMember(id).then(response => {
          this.form = response.data;
          this.form.status = this.form.status.toString();
          this.open = true;
          this.iconImg = process.env.VUE_APP_BASE_API + response.data.icon;
          this.title = "修改商城会员";
        });
      },
      getSysConfigByConfigKey(query) {
        getSysConfigByConfigKey(query).then(response => {
            if (response.msg != "") {
              this.fileMaxSize = response.msg
            }
          }
        );
      },
      toCouponHistory(index, row) {
        this.$router.push({
          path: `/shop/integration/history/${row.id}`
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有会员积分数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportIntegration(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      }
    }
  };
</script>
