<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="等级名称 " prop="name">
              <el-input
                v-model="queryParams.name"
                placeholder="请输入等级名称"
                clearable
                size="small"
                @keyup.enter.native="handleQuery"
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
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['shop:level:add']"
        >新增
        </el-button>
      </el-col>
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="success"-->
      <!--          icon="el-icon-edit"-->
      <!--          size="mini"-->
      <!--          :disabled="single"-->
      <!--          @click="handleUpdate"-->
      <!--          v-hasPermi="['shop:level:edit']"-->
      <!--        >修改-->
      <!--        </el-button>-->
      <!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:level:remove']"-->
<!--        >删除-->
<!--        </el-button>-->
<!--      </el-col>-->
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="warning"-->
      <!--          icon="el-icon-download"-->
      <!--          size="mini"-->
      <!--          @click="handleExport"-->
      <!--          v-hasPermi="['shop:level:export']"-->
      <!--        >导出-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="levelList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="主键" align="center" prop="id" v-if="false"/>
      <el-table-column label="会员等级" align="center" prop="name">
        <template slot-scope="scope">
          <span>{{ 'VIP' + (Number(scope.$index) + 1) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="等级名称" align="center" prop="name"/>
      <el-table-column label="所需累计积分" align="center" prop="growthPoint"/>
      <el-table-column label="等级权益 " align="center" prop="returnTimes">
        <template slot-scope="scope">
          <span>{{scope | getRightString}}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:level:edit']"
            v-if="scope.row.growthPoint > 0 "
          >修改
          </el-button>
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-delete"-->
<!--            @click="handleDelete(scope.row)"-->
<!--            v-hasPermi="['shop:level:remove']"-->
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

    <!-- 添加或修改会员等级对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="auto">
        <el-row>
          <el-card class="filter-container" style="border: none" shadow="never">
            <div slot="header">
              <h4>基础信息</h4>
            </div>
            <div>
              <el-form-item label="等级名称" prop="name">
                <el-input v-model="form.name" placeholder="请输入等级名称"/>
              </el-form-item>
              <el-form-item label="等级说明" prop="note">
                <el-input
                  type="textarea"
                  :rows="5"
                  v-model="form.note"
                  placeholder="请输入注释"/>
              </el-form-item>
              <el-form-item label="所需累计积分" prop="growthPoint">
                <el-input v-model="form.growthPoint" placeholder="请输入所需累计积分"/>
                <div class="ns-word-aux">修改等级所需积分后，部分客户会因无法达到该积分要求而发生会员等级的变化</div>
              </el-form-item>
            </div>
          </el-card>
        </el-row>
        <el-row>
          <el-card class="filter-container" style="border: none" shadow="never">
            <div slot="header">
              <h4>权益</h4>
            </div>
            <div>
              <!--              <el-form-item label="免运费标准" prop="freeFreightPoint">-->
              <!--                <el-input v-model="form.freeFreightPoint" placeholder="请输入免运费标准"/>-->
              <!--              </el-form-item>-->
              <!--              <el-form-item label="是否包邮" prop="privilegeFreeFreight">-->
              <!--                <el-input v-model="form.privilegeFreeFreight" placeholder="请输入是否有免邮特权"/>-->
              <!--              </el-form-item>-->
              <!--              <el-form-item label="每次评价获取的成长值" prop="commentGrowthPoint">-->
              <!--                <el-input v-model="form.commentGrowthPoint" placeholder="请输入每次评价获取的成长值"/>-->
              <!--              </el-form-item>-->
              <el-form-item label="消费折扣" prop="discountRate">
                <el-input v-model="form.discountRate" placeholder="请输入消费折扣">
                  <template slot="append">%</template>
                </el-input>
                <div class="ns-word-aux">例：10% = 9折</div>
              </el-form-item>
              <el-form-item label="积分回馈倍率 " prop="returnTimes">
                <el-input v-model="form.returnTimes" placeholder="请输入积分回馈倍率 ">
                  <template slot="append">倍</template>
                </el-input>
                <div class="ns-word-aux">回馈积分 = 消费金额 * 积分回馈倍率</div>
              </el-form-item>
            </div>
          </el-card>
        </el-row>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {listLevel, getLevel, delLevel, addLevel, updateLevel, exportLevel} from "@/api/shop/memberLevel";

  const validateDiscountRate = (rule, value, callback) => {
    if (value == null) {
      return callback(new Error('只能输入数字'));
    }
    setTimeout(() => {
      // const re = /^[0-9]*[1-9][0-9]*$/;
      const re = /^[+-]?(0|([1-9]\d*))(\.\d+)?$/g;
      // const re = /^((0{2}\.\d{1,2})|([1-9]\d*\.{1}\d{1,2})|([1-9]+\d*))$/;
      const rsCheck = re.test(value);
      if (!rsCheck) {
        callback(new Error('只能输入数字'));
      } else if (Number(value) > 99) {
        callback(new Error('消费折扣不能超过 99%'));
      } else {
        callback();
      }
    }, 0);
  };

  const validateReturnTimes = (rule, value, callback) => {
    if (!value) {
      callback();
    }
    setTimeout(() => {
        const re = /^((0{1}\.\d{1,2})|([0-9]\d*\.{1}\d{1,2})|([0-9]+\d*))$/;
        const rsCheck = re.test(value);
        if (!rsCheck) {
          callback(new Error('只能是数值，限2位小数'));
        } else if (Number(value) > 10000) {
          callback(new Error('积分回馈倍率不能超过 10000倍'));
        } else {
          callback();
        }
    }, 0);
  };

  const validateGrowthPoint = (rule, value, callback) => {
    if (value == null) {
      return callback(new Error('只能输入整数'));
    }
    setTimeout(() => {
        const re = /^[0-9]*[1-9][0-9]*$/;
        const rsCheck = re.test(value);
        if (!rsCheck) {
          callback(new Error('只能输入正整数'));
        } else if (Number(value) > 99999999) {
          callback(new Error('所需累计积分不能超过 99999999'));
        } else {
          callback();
        }
    }, 0);
  };

  const validateName = (rule, value, callback) => {
    if (!value || value.trim().length === 0) {
      return callback(new Error('等级名称不能为空'));
    }
    setTimeout(() => {
      const nameLength = value.length;
      if (nameLength > 20 || nameLength < 2) {
        callback(new Error('长度在 2 到 20 个字符'));
      } else {
        callback();
      }
    }, 0);
  };

  export default {
    name: "Level",
    components: {},
    filters: {
      getRightString(scope) {
        const obj = scope.row;
        if (obj) {
          let resultString = '';
          if (obj.discountRate > 0) {
            resultString += '购物享 ' + ((100 - scope.row.discountRate) / 10) + ' 折优惠';
          } else {
            resultString += '购物不享受折扣优惠';
          }
          if (obj.returnTimes) {
            resultString += '，购物享 ' + obj.returnTimes + ' 倍积分回馈'
          }
          return resultString;
        }
      }
    },
    data() {
      return {
        // 遮罩层
        loading: true,
        // 选中数组
        ids: [],
        names: [],
        // 非单个禁用
        single: true,
        // 非多个禁用
        multiple: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 会员等级表格数据
        levelList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 主键字典
        idOptions: [],
        // 名称字典
        nameOptions: [],
        // 增长点字典
        growthPointOptions: [],
        // 是否为默认等级：0-&gt;不是；1-&gt;是字典
        defaultStatusOptions: [],
        // 免运费标准字典
        freeFreightPointOptions: [],
        // 每次评价获取的成长值字典
        commentGrowthPointOptions: [],
        // 是否有免邮特权字典
        privilegeFreeFreightOptions: [],
        // 是否有签到特权字典
        privilegeSignInOptions: [],
        // 是否有评论获奖励特权字典
        privilegeCommentOptions: [],
        // 是否有专享活动特权字典
        privilegePromotionOptions: [],
        // 是否有会员价格特权字典
        privilegeMemberPriceOptions: [],
        // 是否有生日特权字典
        privilegeBirthdayOptions: [],
        // 注释字典
        noteOptions: [],
        // 消费折扣%字典
        discountRateOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        // 积分回馈倍率 字典
        returnTimesOptions: [],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          name: null
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          name: [
            {
              required: true,
              validator: validateName,
              trigger: 'change'
            },
          ],
          note: [ // 说明
            {
              max: 100,
              message: '会员等级说明不能超过 100 个字符',
              trigger: 'change'
            }
          ],
          growthPoint: [// 所需累计积分
            {
              required: true,
              validator: validateGrowthPoint,
            }
          ],
          discountRate: [ // 消费折扣
            {
              required: true,
              validator: validateDiscountRate,
              trigger: 'change'
            },
          ],
          returnTimes: [ // 积分回馈倍率
            {
              validator: validateReturnTimes,
              trigger: 'change'
            },
          ],
        }
      };
    },
    created() {
      this.getList();
    },
    methods: {
      /** 查询会员等级列表 */
      getList() {
        this.loading = true;
        listLevel(this.queryParams).then(response => {
          this.levelList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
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
          name: null,
          growthPoint: null,
          defaultStatus: 0,
          freeFreightPoint: null,
          commentGrowthPoint: null,
          privilegeFreeFreight: null,
          privilegeSignIn: null,
          privilegeComment: null,
          privilegePromotion: null,
          privilegeMemberPrice: null,
          privilegeBirthday: null,
          note: null,
          discountRate: null,
          createTime: null,
          returnTimes: null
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
        this.handleQuery();
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id);
        this.names = selection.map(item => item.name);
        this.single = selection.length !== 1;
        this.multiple = !selection.length
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加会员等级";
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        const id = row.id || this.ids;
        getLevel(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改会员等级";
        });
      },
      /** 提交按钮 */
      submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != null) {
              updateLevel(this.form).then(response => {
                this.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addLevel(this.form).then(response => {
                this.msgSuccess("新增成功");
                this.open = false;
                this.getList();
              });
            }
          }
        });
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const ids = row.id || this.ids;
        const names = row.name || this.names;
        this.$confirm('是否确认删除会员等级名称为 "' + names + '" 的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return delLevel(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有会员等级数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return exportLevel(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      }
    }
  };
</script>

<style scoped>
  .ns-word-aux {
    margin-right: auto;
    display: block;
    margin-top: 5px;
    color: #B2B2B2;
    font-size: 12px;
    line-height: 1.6;
  }
</style>
