<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="85px">
      <el-form-item label="优惠券类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="请选择优惠券类型" clearable size="small">
          <el-option
            v-for="dict in typeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="赠送类型" prop="type">
        <el-select v-model="queryParams.gainType" placeholder="请选择赠送类型" clearable size="small">
          <el-option
            v-for="dict in gainTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="优惠类型" prop="type">
        <el-select v-model="queryParams.discountType" placeholder="请选择优惠类型" clearable size="small">
          <el-option
            v-for="dict in discountTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="优惠券名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入优惠券名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审核状态" prop="auditStatus">
        <el-select v-model="queryParams.auditStatus" placeholder="请选择审核状态" clearable size="small">
          <el-option
            v-for="dict in auditStatusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="是否已过期" prop="dueTimeStatus">
        <el-select v-model="queryParams.dueTimeStatus" placeholder="全部" clearable size="small">
          <el-option
            v-for="dict in dueTimeStatusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="type">
        <el-select v-model="queryParams.status" placeholder="请选择优惠券状态" clearable size="small">
          <el-option
            v-for="dict in couponStatusEnum"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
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
          v-hasPermi="['shop:coupon:add']"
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
      <!--          v-hasPermi="['shop:coupon:edit']"-->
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
      <!--          v-hasPermi="['shop:coupon:remove']"-->
      <!--        >删除-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="warning"-->
      <!--          icon="el-icon-download"-->
      <!--          size="mini"-->
      <!--          @click="handleExport"-->
      <!--          v-hasPermi="['shop:coupon:export']"-->
      <!--        >导出</el-button>-->
      <!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="couponList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center"/>-->
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="优惠券类型" align="center" prop="type" :formatter="typeFormat" width="90px"/>
      <el-table-column label="赠送类型" align="center" prop="type" :formatter="gainTypeFormat"/>
      <el-table-column label="优惠券名称" align="center" prop="name"/>
      <el-table-column label="可用商品" align="center" prop="useType" :formatter="useTypeFormat"/>
      <el-table-column label="优惠类型" align="center" prop="discountType">
        <template slot-scope="scope">
          <span v-if="scope.row.type === 0">{{ discountTypeFormat(scope.row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="使用门槛" align="center" prop="minPoint" width="140px">
        <template slot-scope="scope">
          <span v-if="scope.row.type === 0">
            <span v-if="scope.row.discountType === 0 || scope.row.discountType === 2">
              {{ '满 ' + scope.row.minPoint + ' ' + getShopCurrencyName() + '可用' }}
            </span>
            <span v-if="scope.row.discountType === 1">
              {{ '满 ' + scope.row.minPoint + ' 件可用' }}
            </span>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="面值" align="center" prop="amount" width="90px">
        <template slot-scope="scope">
          <span>{{(scope.row.type === 0 && scope.row.discountType === 0) || scope.row.type === 1 ? scope.row.amount + getShopCurrencyName() : scope.row.amount + '折' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="适用平台" align="center" prop="platform" :formatter="platformFormat" width="90px"/>

      <el-table-column label="开始时间" align="center" prop="startTime" width="150px">
        <template slot-scope="scope">
          <span>
            {{ parseTime(scope.row.startTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="结束时间" align="center" prop="endTime" width="150px">
        <template slot-scope="scope">
          <span>
             {{ parseTime(scope.row.endTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="是否已过期" align="center">
        <template slot-scope="scope">{{ parseTime(scope.row.endTime, '{y}-{m}-{d} {h}:{i}:{s}') | formatStatus }}</template>
      </el-table-column>
      <el-table-column label="审核" align="center" prop="auditStatus">
        <template slot-scope="scope">
          <span>
            {{ scope.row.auditStatus | auditStatusFormat }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="50">
        <template slot-scope="scope">
          <span>{{ scope.row.status | couponStatusFormat }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row,1)"
            v-if="scope.row.auditStatus === 0"
            v-hasPermi="['shop:coupon:audit']"
          >审核
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleStopCoupon(scope.row)"
            v-if="scope.row.auditStatus === 1 && scope.row.status === 1"
            v-hasPermi="['shop:coupon:edit']"
          >停用
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="toDetails(scope.row)"
            v-has-permi="['shop:coupon:detail']"
          >{{ $t('tablecol.common_detail') }}
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row,0)"
            v-if="scope.row.auditStatus == 0"
            v-hasPermi="['shop:coupon:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleUpdate(scope.row,2)"
            v-if="scope.row.auditStatus == 1 || scope.row.auditStatus == 2"
            v-hasPermi="['shop:coupon:edit']"
          >查看
          </el-button>
                    <el-button
                      v-if="scope.row.auditStatus == 0"
                      size="mini"
                      type="text"
                      icon="el-icon-delete"
                      @click="handleDelete(scope.row)"
                      v-hasPermi="['shop:coupon:remove']"
                    >删除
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

    <!-- 添加或修改優惠券对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="650px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="auto">
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type" @change="$forceUpdate()" :disabled="form.auditStatus == 1 || audit == 1">
            <el-radio
              v-for="dict in typeOptions"
              :label="parseInt(dict.dictValue)"
            >{{ dict.dictLabel }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 0" label="优惠类型" prop="discountType">
          <el-radio-group v-model="form.discountType" @change="$forceUpdate()"
                          :disabled="form.auditStatus == 1 || audit == 1">
            <el-radio
              v-for="dict in discountTypeOptions"
              :label="parseInt(dict.dictValue)"
            >{{ dict.dictLabel }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入优惠券名称" class="input-width"
                    :disabled="form.auditStatus == 1 || audit == 1"/>
        </el-form-item>
        <el-form-item label="适用平台" prop="platform">
          <el-select v-model="form.platform" placeholder="请选择适用平台" :disabled="form.auditStatus == 1 || audit == 1">
            <el-option
              v-for="dict in platformOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="赠送类型" prop="gainType">
          <el-select @change="$forceUpdate()" v-model="form.gainType" placeholder="请选择优惠券赠送类型"
                     :disabled="form.auditStatus == 1 || audit == 1">
            <el-option
              v-for="dict in gainTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="发行总量" prop="publishCount">
          <el-input v-model="form.publishCount" placeholder="只能输入正整数" class="input-width"
                    :disabled="form.auditStatus == 1 || audit == 1"/>
        </el-form-item>
        <el-form-item label="面额" prop="amount" v-if="form.discountType == 0 || form.type == 1">
          <el-input v-model="form.amount" placeholder="只能是数值，限2位小數" class="input-width"
                    :disabled="form.auditStatus == 1 || audit == 1">
            <template slot="append">{{ getShopCurrencyName() }}</template>
          </el-input>
        </el-form-item>
        <el-form-item label="折扣" prop="amount"
                      v-if="(form.discountType ==1 && form.type == 0) || (form.discountType ==2 && form.type == 0)">
          <el-input v-model="form.amount" placeholder="只能是数值，限2位小數" class="input-width"
                    :disabled="form.auditStatus == 1 || audit == 1">
            <template slot="append">折</template>
          </el-input>
        </el-form-item>
        <el-form-item label="每人限领" prop="perLimit">
          <el-input v-model="form.perLimit" placeholder="只能输入正整数" class="input-width"
                    :disabled="form.auditStatus == 1 || audit == 1">
            <template slot="append">张</template>
          </el-input>
        </el-form-item>


        <el-form-item v-if="form.type === 0" label="使用门槛" prop="minPoint">
          <el-input v-if="this.form.discountType === 0 || this.form.discountType === 2" v-model="form.minPoint"
                    placeholder="只能输入正整数"
                    class="input-width" :disabled="form.auditStatus == 1 || audit == 1">
            <template slot="prepend">满</template>
            <template slot="append">{{ getShopCurrencyName() }}可用</template>
          </el-input>
          <el-input v-else v-model="form.minPoint" placeholder="只能输入正整数" class="input-width"
                    :disabled="form.auditStatus == 1 || audit == 1">
            <template slot="prepend">满</template>
            <template slot="append">件可用</template>
          </el-input>
        </el-form-item>

        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            clearable
            size="small"
            style="width: 200px"
            v-model="form.startTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择开始时间"
            :disabled="form.auditStatus == 1 || audit == 1"
          >
          </el-date-picker>
        </el-form-item>

        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            clearable
            size="small"
            style="width: 200px"
            v-model="form.endTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择结束时间"
            default-time="23:59:59"
            :disabled="form.auditStatus == 1 || audit == 1"
          >
          </el-date-picker>
        </el-form-item>

<!--        <el-form-item label="有效期" prop="timeArr">-->
<!--          <el-date-picker type="daterange" v-model="form.timeArr" format="yyyy-MM-dd"-->
<!--                          value-format="yyyy-MM-dd" :style="{width: '60%'}"-->
<!--                          start-placeholder="开始日期"-->
<!--                          end-placeholder="结束日期"-->
<!--                          range-separator="至" clearable :disabled="form.auditStatus == 1 || audit == 1"/>-->
<!--        </el-form-item>-->

        <el-form-item v-if="form.type === 0" label="可使用商品" prop="useType">
          <el-radio-group v-model="form.useType" :disabled="form.auditStatus == 1 || audit == 1">
            <el-radio-button :label="enums.useType.all">全场通用</el-radio-button>
            <el-radio-button :label="enums.useType.category">指定分类</el-radio-button>
            <el-radio-button :label="enums.useType.product">指定商品</el-radio-button>
            <el-radio-button :label="enums.useType.brand">指定品牌</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <!-- 指定分类 -->
        <el-form-item v-if="form.type === 0" v-show="form.useType === enums.useType.category">
          <!-- <el-cascader> 使用方法： https://blog.csdn.net/weixin_43837268/article/details/94588718 -->
          <el-cascader
            :options="productCategory.fetchedChildrenList"
            :props="productCategory.optionProps"
            v-model="productCategory.selected">
          </el-cascader>
          <el-button @click="handleAddProductCategoryRelation()" :disabled="form.auditStatus == 1 || audit == 1">添加
          </el-button>
          <el-table ref="productCateRelationTable"
                    :data="coupon.productCategoryRelationList"
                    style="width: 100%;margin-top: 20px"
                    border>
            <el-table-column label="分类名称" align="center" :sortable=false>
              <template slot-scope="scope">
                {{ scope.row.parentCategoryName }}>{{ scope.row.productCategoryName }}
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="150" :sortable=false>
              <template slot-scope="scope">
                <el-button size="mini"
                           type="text"
                           @click="handleDeleteProductCateRelation(scope.$index, scope.row)"
                           :disabled="form.auditStatus == 1 || audit == 1">删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>

        <!-- 指定商品 -->
        <el-form-item v-if="form.type === 0" v-show="form.useType === enums.useType.product">
          <el-select
            v-model="product.selected"
            filterable
            remote
            reserve-keyword
            placeholder="商品名称/商品货号"
            :remote-method="searchProductMethod"
            :loading="product.selectLoading">
            <el-option
              v-for="item in product.list"
              :key="item.productId"
              :label="item.productName"
              :value="item.productId">
              <span style="float: left">{{ item.productName }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ item.productSn }}</span>
            </el-option>
          </el-select>
          <el-button @click="handleAddProductRelation()" :disabled="form.auditStatus == 1 || audit == 1">添加</el-button>
          <el-table ref="productRelationTable"
                    :data="coupon.productRelationList"
                    style="width: 100%;margin-top: 20px"
                    border>
            <el-table-column label="商品名称" align="center" :sortable=false>
              <template slot-scope="scope">{{ scope.row.productName }}</template>
            </el-table-column>
            <el-table-column label="货号" align="center" width="120" :sortable=false>
              <template slot-scope="scope">{{ scope.row.productSn }}</template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="100" :sortable=false>
              <template slot-scope="scope">
                <el-button size="mini"
                           type="text"
                           @click="handleDeleteProductRelation(scope.$index, scope.row)"
                           :disabled="form.auditStatus == 1 || audit == 1">删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>

        <!-- 指定品牌 -->
        <el-form-item v-if="form.type === 0" v-show="form.useType === enums.useType.brand">
          <el-select
            placeholder="请选择品牌"
            filterable
            @change="$forceUpdate()"
            v-model="brand.selected"
            :loading="brand.selectLoading"
          >
            <el-option
              v-for="obj in shopBrandList"
              :key="obj.id"
              :label="obj.name"
              :value="obj.id"
            />
          </el-select>
          <el-button @click="handleAddBrandRelation()" :disabled="form.auditStatus == 1 || audit == 1">添加</el-button>
          <el-table ref="brandRelationTable"
                    :data="coupon.brandRelationList"
                    style="width: 100%;margin-top: 20px"
                    border>
            <el-table-column label="品牌名称" align="center" :sortable=false>
              <template slot-scope="scope">
                {{ scope.row.name }}
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="150" :sortable=false>
              <template slot-scope="scope">
                <el-button size="mini"
                           type="text"
                           @click="handleDeleteBrandCateRelation(scope.$index, scope.row)"
                           :disabled="form.auditStatus == 1 || audit == 1">删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>

        <el-form-item label="备注" prop="note">
          <el-input
            class="input-width"
            :disabled="audit == 1"
            type="textarea"
            :rows="5"
            placeholder="请输入内容"
            v-model="form.note">
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer" v-if="audit == 0">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" class="dialog-footer" v-if="audit == 1">
        <el-button type="primary" @click="approve(1)" v-preventReClick :disabled="view == 1">通 过</el-button>
        <el-button @click="approve(2)" :disabled="view == 1">拒 绝</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listCoupon,
  getCoupon,
  delCoupon,
  addCoupon,
  updateCoupon,
  exportCoupon,
  auditCoupon,
  changeCouponStatus
} from "@/api/shop/coupon";
import {listCategory} from "@/api/shop/category";
import {fetchSimpleList} from "@/api/shop/product";
import {Message} from "element-ui";
import Template from "../template/index";
import {getShopBrand} from "@/api/shop/advertisement";
import {CouponStatusEnum, AuditStatusOptions, DueTimeStatusOptions} from "@/enums/shop/couponEnum"

export default {
  name: "Coupon",
  components: {Template},
  data() {

    // 有效期校驗 start_time
    const validateStartTime = (rule, value, callback) => {
      const that = this

      if (!value) {
        return callback(new Error('请输入开始时间'));
      }

      const inputDate = that.getDate(value)

      setTimeout(() => {
        if (that.form.endTime) {
          console.log(that.form.endTime)
          if (that.form.endTime === value) {
            callback(new Error('开始时间不能等于结束时间'))
          }

          if (inputDate.getTime() > that.getDate(that.form.endTime).getTime()) {
            callback(new Error('开始时间不能大于结束时间'))
          }
        }

        // if (inputDate.getTime() < new Date().getTime()) {
        //   callback(new Error('开始时间不能小於當前時間'));
        // }

        callback()

      }, 0);
    };

    // 有效期校驗 start_time
    const validateEndTime = (rule, value, callback) => {
      const that = this
      console.log('开始时间：', value)

      if (!value) {
        return callback(new Error('请输入结束时间'));
      }

      const inputDate = this.getDate(value)

      setTimeout(() => {
        if (that.form.startTime) {
          if (that.form.startTime === value) {
            callback(new Error('结束时间不能等于开始时间'))
          }

          console.log(that.form.startTime)
          if (inputDate.getTime() < that.getDate(that.form.startTime).getTime()) {
            callback(new Error('结束时间不能小于开始时间'))
          }
        }

        // if (inputDate.getTime() < new Date().getTime()) {
        //   callback(new Error('结束时间不能小於當前時間'))
        // }

        callback()

      }, 0)
    };

    // 面額校驗（保留兩位小數）
    const validateAmount = (rule, value, callback) => {
      if ((this.form.type == 0 && this.form.discountType == 1) || (this.form.type == 0 && this.form.discountType == 2)) {
        if (value < 1) {
          return callback(new Error('不能小于1'));
        }
        if (value > 10) {
          return callback(new Error('不能大于10'));
        }
      }
      if (!value) {
        return callback(new Error('只能是数值，限2位小数'));
      }
      setTimeout(() => {
        if (!Number(value)) {
          callback(new Error('只能是数值，限2位小数'));
        } else {
          const re = /^((0{1}\.\d{1,2})|([1-9]\d*\.{1}\d{1,2})|([1-9]+\d*))$/;
          const rsCheck = re.test(value);
          if (!rsCheck) {
            callback(new Error('只能是数值，限2位小数'));
          } else if (Number(value) > 100000000) {
            callback(new Error('面额不能超过 100,000,000 ' + this.getShopCurrencyName()));
          } else {
            callback();
          }
        }
      }, 0);
    };

    // 发行总量校验
    const validatePublishCount = (rule, value, callback) => {
      const perLimit = this.form.perLimit;
      // console.log('发行总量 ：' + Number(value), +',   每人限领：' + perLimit)
      if (!value) {
        return callback(new Error('只能输入正整数'));
      }
      setTimeout(() => {
        if (!Number(value)) {
          callback(new Error('只能输入正整数'));
        } else {
          const re = /^[0-9]*[1-9][0-9]*$/;
          const rsCheck = re.test(value);
          if (!rsCheck) {
            callback(new Error('只能输入正整数'));
          } else if (Number(value) > 99999999) {
            callback(new Error('发行总量不能超过 99,999,999 张'));
          } else {
            callback();
          }
        }
      }, 0);
    };

    // 每人限领校验
    const validatePerLimit = (rule, value, callback) => {
      const publishCount = this.form.publishCount;
      // console.log('发行总量 ：' + publishCount, +',   每人限领：' + Number(value))
      if (!value) {
        return callback(new Error('只能输入正整数'));
      }
      setTimeout(() => {
        if (!Number(value)) {
          callback(new Error('只能输入正整数'));
        } else {
          const re = /^[0-9]*[1-9][0-9]*$/;
          const rsCheck = re.test(value);
          if (!rsCheck) {
            callback(new Error('只能输入正整数'));
          } else if (Number(value) > 100) {
            callback(new Error('每人限领不能超过 100 张'));
          } else {
            callback();
          }
        }
      }, 0);
    };

    // 使用门槛校验
    const validateMinPoint = (rule, value, callback) => {
      if (!value) {
        return callback(new Error('只能输入正整数'));
      }
      setTimeout(() => {
        if (!Number(value)) {
          callback(new Error('只能输入正整数'));
        } else {
          const re = /^[0-9]*[1-9][0-9]*$/;
          const rsCheck = re.test(value);
          if (!rsCheck) {
            callback(new Error('只能输入正整数'));
          } else if (Number(value) > 100000000) {
            callback(new Error('使用门槛不能超过 100,000,000 元'));
          } else {
            callback();
          }
        }
      }, 0);
    };
    return {
      shopBrandList: [],
      audit: 0,
      view: 0,
      enums: {
        useType: {
          all: 0,
          category: 1,
          product: 2,
          brand: 3
        }
      },
      coupon: {
        productCategoryRelationList: [],
        productRelationList: [],
        brandRelationList: []
      },
      product: {
        list: [],
        selected: null,
        selectLoading: false
      },
      brand: {
        list: [],
        selected: null,
        selectLoading: false
      },
      productCategory: {
        originalList: [],
        fetchedChildrenList: [],
        optionProps: {
          value: 'id',
          label: 'name',
          children: 'children'
        },
        selected: null
      },
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      name: [],
      nameList: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 優惠券表格数据
      couponList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 可领取的会员类型：0->无限时字典
      idOptions: [],
      // 优惠券类型；0->全场赠券；1->会员赠券；2->购物赠券；3->注册赠券字典
      typeOptions: [],
      gainTypeOptions: [],
      discountTypeOptions: [],
      auditStatusOptions: AuditStatusOptions,
      dueTimeStatusOptions: DueTimeStatusOptions,
      couponStatusEnum: CouponStatusEnum,
      // 优惠券类型；0->全场赠券；1->会员赠券；2->购物赠券；3->注册赠券字典
      nameOptions: [],
      // 使用平台：0->全部；1->移动；2->PC字典
      platformOptions: [],
      // 数量字典
      countOptions: [],
      // 金额字典
      amountOptions: [],
      // 每人限领张数字典
      perLimitOptions: [],
      // 使用门槛；0表示无门槛字典
      minPointOptions: [],
      // 使用门槛；0表示无门槛字典
      startTimeOptions: [],
      // 使用门槛；0表示无门槛字典
      endTimeOptions: [],
      // 使用类型：0->全场通用；1->指定分类；2->指定商品字典
      useTypeOptions: [],
      // 备注字典
      noteOptions: [],
      // 发行数量字典
      publishCountOptions: [],
      // 已使用数量字典
      useCountOptions: [],
      // 领取数量字典
      receiveCountOptions: [],
      // 可以领取的日期字典
      enableTimeOptions: [],
      // 优惠码字典
      codeOptions: [],
      // 可领取的会员类型：0->无限时字典
      memberLevelOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        type: null,
        gainType: null,
        discountType: null,
        name: null,
        platform: null,
        count: null, // 优惠券剩余数量
        amount: null,
        perLimit: null,
        minPoint: null,
        startTime: null,
        endTime: null,
        useType: null,
        note: null,
        publishCount: null,
        useCount: null,
        receiveCount: null,
        enableTime: null,
        code: null,
        memberLevel: null,
        auditStatus: null,
        status: null,
        dueTimeStatus: null
      },
      // 表单参数
      form: {
        useType: null,
        type: null,
        gainType: null,
        discountType: null,
        platform: null,
        startTime: null,
        endTime: null,
        timeArr: [],
        publishCount: null,
        amount: null,
        minPoint: null,
        perLimit: null,
      },
      // 表单校验
      rules: {
        name: [
          {required: true, message: '请输入优惠券名称', trigger: 'change'},
          {min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'change'}
        ],
        publishCount: [
          {
            required: true,
            validator: validatePublishCount,
            trigger: 'change'
          },
        ],
        amount: [
          {
            required: true,
            validator: validateAmount,
            trigger: 'change'
          },
        ],
        minPoint: [
          {
            required: true,
            validator: validateMinPoint,
            trigger: 'change'
          },
        ],
        perLimit: [
          {
            required: true,
            validator: validatePerLimit,
            trigger: 'change'
          },
        ],
        // timeArr: [
        //   {
        //     validator: validateTime,
        //     trigger: 'change'
        //   },
        // ],
        startTime: [
          {
            required: true,
            validator: validateStartTime,
            trigger: 'change'
          },
        ],
        endTime: [
          {
            required: true,
            validator: validateEndTime,
            trigger: 'change'
          },
        ],
        note: [
          {
            max: 200,
            message: '备注不能超过 200 个字符',
            trigger: 'blur'
          },
        ]
      }
    };
  },
  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getList();
      this.getDicts("coupon_type").then(response => {
        this.typeOptions = response.data;
      });
      this.getDicts("coupon_gain_type").then(response => {
        this.gainTypeOptions = response.data;
      });
      this.getDicts("coupon_use_platform").then(response => {
        for(var i=0;i<response.data.length;i++) {
          if(response.data[i].dictLabel=='全平台') {
            this.platformOptions.push(response.data[i])
          }
        }
      });
      this.getDicts("coupon_use_type").then(response => {
        this.useTypeOptions = response.data;
      });
      this.getDicts("coupon_discount_type").then(response => {
        this.discountTypeOptions = response.data;
      });
      getShopBrand().then(response => {
        this.shopBrandList = response.data;
      });

      this.resetQuery();
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'Coupon') {
      from.meta.isUseCache = false;
    }
    next();
  },
  created() {
    // this.getList();
    // this.getDicts("coupon_type").then(response => {
    //   this.typeOptions = response.data;
    // });
    // this.getDicts("coupon_gain_type").then(response => {
    //   this.gainTypeOptions = response.data;
    // });
    // this.getDicts("coupon_use_platform").then(response => {
    //   this.platformOptions = response.data;
    // });
    // this.getDicts("coupon_use_type").then(response => {
    //   this.useTypeOptions = response.data;
    // });
    // this.getDicts("coupon_discount_type").then(response => {
    //   this.discountTypeOptions = response.data;
    // });
    // getShopBrand().then(response => {
    //   this.shopBrandList = response.data;
    // });
  },
  filters: {
    formatStatus(endTime) {
      const dateStringArray = endTime.split(' ')

      const yearMonthDayArray = dateStringArray[0].split('-')
      const hourMinuteSecondArray = dateStringArray[1].split(':')

      const year = Number(yearMonthDayArray[0])
      const month = Number(yearMonthDayArray[1]) - 1
      const day = Number(yearMonthDayArray[2])

      const hour = Number(hourMinuteSecondArray[0])
      const minute = Number(hourMinuteSecondArray[1])
      const second = Number(hourMinuteSecondArray[2])

      const endDate = new Date(year, month, day, hour, minute, second)
      if (endDate.getTime() > new Date().getTime()) {
        return '未过期'
      } else {
        return '已过期';
      }
    },
    auditStatusFormat(code) {
      for (const o of AuditStatusOptions) {
        if (code === o.dictValue) {
          return o.dictLabel;
        }
      }
    },
    couponStatusFormat(code) {
      for (const o of CouponStatusEnum) {
        if (code === o.code) {
          return o.name;
        }
      }
    }
  },
  methods: {
    getDate(dateString) {
      const dateStringArray = dateString.split(' ')

      const yearMonthDayArray = dateStringArray[0].split('-')
      const hourMinuteSecondArray = dateStringArray[1].split(':')

      const year = Number(yearMonthDayArray[0])
      const month = Number(yearMonthDayArray[1]) - 1
      const day = Number(yearMonthDayArray[2])

      const hour = Number(hourMinuteSecondArray[0])
      const minute = Number(hourMinuteSecondArray[1])
      const second = Number(hourMinuteSecondArray[2])

      return new Date(year, month, day, hour, minute, second)
    },
    /** 查询優惠券列表 */
    getList() {
      this.loading = true;
      listCoupon(this.queryParams).then(response => {
        this.couponList = response.rows;
        this.total = response.total;
      });
      listCategory(this.queryParams).then(response => {
        let originalList = response.data;
        this.productCategory.originalList = originalList;
        this.productCategory.fetchedChildrenList = this.handleTree(originalList, "id", "parentId");
      });
      this.loading = false;
    },
    // 优惠券类型；0->全场赠券；1->会员赠券；2->购物赠券；3->注册赠券字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.type);
    },
    gainTypeFormat(row, column) {
      return this.selectDictLabel(this.gainTypeOptions, row.gainType);
    },
    // 使用平台：0->全部；1->移动；2->PC字典翻译
    platformFormat(row, column) {


        return this.selectDictLabel(this.platformOptions, row.platform);

    },
    // 使用类型：0->全场通用；1->指定分类；2->指定商品字典翻译
    useTypeFormat(row, column) {
      return this.selectDictLabel(this.useTypeOptions, row.useType);
    },
    discountTypeFormat(row, column) {
      return this.selectDictLabel(this.discountTypeOptions, row.discountType);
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
        type: null,
        discountType: null,
        name: null,
        platform: null,
        count: null,
        amount: null,
        perLimit: null,
        minPoint: null,
        startTime: null,
        endTime: null,
        useType: null,
        note: null,
        publishCount: null,
        useCount: null,
        receiveCount: null,
        enableTime: null,
        code: null,
        memberLevel: null
      };
      this.resetForm("form");
      this.product.list = [];
      this.productCategory.selected = [];
      this.coupon.productRelationList = [];
      this.coupon.productCategoryRelationList = [];
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.status = null;
      this.queryParams.discountType = null;
      this.queryParams.gainType = null;
      this.queryParams.type = null;
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.nameList = selection.map(item => item.name);
      this.single = selection.length !== 1;
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.audit = 0;
      this.view = 0;
      this.reset();
      this.form.useType = this.enums.useType.all; // 新增优惠券默认选中：全场通用
      this.form.platform = 0;
      this.form.type = 0;
      this.form.discountType = 0;
      this.form.gainType = 0;
      this.open = true;
      this.title = "添加优惠券";
    },
    /** 修改按钮操作 */
    handleUpdate(row, type) {
      //审核
      if (type == 1) {
        this.audit = 1;
        this.view = 0;
        this.title = "审核优惠券";
      } else if (type == 2) { //查看
        this.audit = 1;
        this.view = 1;
        this.title = "查看优惠券";
      } else {
        this.audit = 0; //修改
        this.view = 0;
        this.title = "修改优惠券";
      }
      this.reset();
      const id = row.id || this.ids;
      getCoupon(id).then(response => {
        this.form = response.data.coupon;

        this.open = true;

        // 指定分類
        if (response.data.coupon.useType === this.enums.useType.category) {
          this.coupon.productCategoryRelationList = response.data.productCategoryRelationList;
        }
        // 指定商品
        if (response.data.coupon.useType === this.enums.useType.product) {
          this.coupon.productRelationList = response.data.productRelationList;
        }
        //指定品牌
        if (response.data.coupon.useType === this.enums.useType.brand) {
          const brandRelationList = [];
          const data = response.data.brandRelationList
          for (let i = 0; i < data.length; i++) {
            brandRelationList.push({id: data[i].brandId, name: data[i].brandName})
          }
          this.coupon.brandRelationList = brandRelationList;
        }
      });
    },
    approve(auditStatus) {
      this.form.auditStatus = auditStatus;
      auditCoupon(this.form).then(response => {
        this.msgSuccess("操作成功")
        this.open = false;
        this.getList();
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        const that = this;
        const currentUseType = that.form.useType;
        const productCategoryRelationList = that.coupon.productCategoryRelationList;
        const productRelationList = that.coupon.productRelationList;
        const brandRelationList = that.coupon.brandRelationList;
        const type = that.form.type;
        if (valid) {
          if (that.enums.useType.category === currentUseType && productCategoryRelationList.length < 1 && type === 0) {
            Message({
              message: '指定分类不能为空',
              type: 'warning'
            });
          } else if (that.enums.useType.product === currentUseType && productRelationList.length < 1 && type === 0) {
            Message({
              message: '指定商品不能为空',
              type: 'warning'
            });
          } else if (that.enums.useType.brand === currentUseType && brandRelationList.length < 1 && type === 0) {
            Message({
              message: '指定品牌不能为空',
              type: 'warning'
            });
          } else {
            let ids = [];
            if (that.form.type === 1) { // 0普通優惠券 1運費券
              that.form.useType = that.enums.useType.all;
            }
            if (that.form.useType === that.enums.useType.category) {
              for (let i = 0; i < that.coupon.productCategoryRelationList.length; i++) {
                ids.push(that.coupon.productCategoryRelationList[i].productCategoryId);
              }
            }
            if (that.form.useType === that.enums.useType.product) {
              for (let i = 0; i < that.coupon.productRelationList.length; i++) {
                ids.push(that.coupon.productRelationList[i].productId);
              }
            }
            if (that.form.useType === that.enums.useType.brand) {
              for (let i = 0; i < that.coupon.brandRelationList.length; i++) {
                ids.push(that.coupon.brandRelationList[i].id);
              }
            }
            if (that.form.id != null) {
              updateCoupon(that.form, ids).then(response => {
                that.msgSuccess("修改成功");
                that.open = false;
                that.getList();
              });
            } else {
              addCoupon(that.form, ids).then(response => {
                that.msgSuccess("新增成功");
                that.open = false;
                that.getList();
              });
            }
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const name = row.name || this.nameList;
      const ids = row.id || this.ids;
      console.log(ids)
      this.$confirm('是否确认删除优惠券名称为 "' + name + '" 的数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function () {
        return delCoupon(ids);
      }).then(() => {
        this.getList();
        this.msgSuccess("删除成功");
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有優惠券数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function () {
        return exportCoupon(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
    },
    // ------------------------------------------------------------------------------------------------ up auto create
    handleStopCoupon(o) {
      console.log(o)
      this.$confirm('优惠券停用后无法再开启，是否继续？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        changeCouponStatus({
          id: o.id,
          status: 0
        }).then(response => {
          o.status = 0;
          this.$message({
            type: 'success',
            message: '优惠券停用成功'
          });
        });
      }).catch(() => {
      });
    },
    handleAddProductCategoryRelation() {
      if (this.productCategory.selected === null || this.productCategory.selected.length === 0) {
        Message({
          message: '请先选择商品分类',
          type: 'warning'
        })
        return;
      }
      for (let i = 0; i < this.coupon.productCategoryRelationList.length; i++) {
        if (this.productCategory.selected[1] === this.coupon.productCategoryRelationList[i].productCategoryId) {
          Message({
            message: '改分类已添加',
            type: 'warning'
          });
          return
        }
      }
      this.coupon.productCategoryRelationList.push(this.getProductCateByIds(this.productCategory.selected));
      this.productCategory.selected = [];
    },
    handleAddProductRelation() {
      if (this.product.selected === null) {
        Message({
          message: '请先选择商品',
          type: 'warning'
        });
        return
      }
      for (let i = 0; i < this.coupon.productRelationList.length; i++) {
        if (this.product.selected === this.coupon.productRelationList[i].productId) {
          Message({
            message: '该商品已添加',
            type: 'warning'
          });
          return
        }
      }
      this.coupon.productRelationList.push(this.getProductById(this.product.selected));
      this.product.selected = null;
    },
    handleAddBrandRelation() {
      if (this.brand.selected === null) {
        Message({
          message: '请先选择品牌',
          type: 'warning'
        });
        return
      }
      for (let i = 0; i < this.coupon.brandRelationList.length; i++) {
        if (this.brand.selected === this.coupon.brandRelationList[i].id) {
          Message({
            message: '该品牌已添加',
            type: 'warning'
          });
          return
        }
      }
      this.coupon.brandRelationList.push(this.getBrandById(this.brand.selected));
      this.brand.selected = null;
    },
    handleDeleteProductCateRelation(index, row) {
      this.coupon.productCategoryRelationList.splice(index, 1);
    },
    handleDeleteBrandCateRelation(index, row) {
      this.coupon.brandRelationList.splice(index, 1);
    },
    handleDeleteProductRelation(index, row) {
      this.coupon.productRelationList.splice(index, 1);
    },
    getProductCateByIds(ids) {
      let name;
      let parentName;
      let productCateOptions = this.productCategory.fetchedChildrenList;
      for (let i = 0; i < productCateOptions.length; i++) {
        if (productCateOptions[i].id === ids[0]) {
          parentName = productCateOptions[i].name;
          for (let j = 0; j < productCateOptions[i].children.length; j++) {
            if (productCateOptions[i].children[j].id === ids[1]) {
              name = productCateOptions[i].children[j].name;
            }
          }
        }
      }
      return {
        productCategoryId: ids[1],
        productCategoryName: name,
        parentCategoryName: parentName
      };
    },
    getProductById(id) {
      for (let i = 0; i < this.product.list.length; i++) {
        if (id === this.product.list[i].productId) {
          return this.product.list[i];
        }
      }
      return null;
    },
    getBrandById(id) {
      for (let i = 0; i < this.shopBrandList.length; i++) {
        if (id === this.shopBrandList[i].id) {
          return this.shopBrandList[i];
        }
      }
      return null;
    },
    searchProductMethod(query) {
      if (query !== '') {
        this.product.selectLoading = true;
        fetchSimpleList({keyword: query}).then(response => {
          this.loading = false;
          let productList = response.data;
          this.product.list = []; // 清空
          for (let i = 0; i < productList.length; i++) {
            let item = productList[i];
            this.product.list.push({  // 添加
              productId: item.id,
              productName: item.name,
              productSn: item.productSn
            });
          }
        });
        this.product.selectLoading = false;
      } else {
        this.product.list = [];
      }
    },
    toDetails(row) {
      let id = row.id;
      this.$router.push({
        path: `/shop/coupon/details/${id}`
      });
    },
    getShopCurrencyName() {
      if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
        return process.env.VUE_APP_BASE_CURRENCY;
      } else {
        return "元"
      }
    }
  }
};
</script>
<style scoped>
.input-width {
  width: 60%;
}
</style>
