<template>
  <div style="margin-top: 50px">
    <el-form :model="value" ref="productSaleForm" :rules="rules" label-width="120px" style="width: 600px" size="small">
      <el-form-item label="参数选择：" prop="selectedAttrParamIdsArr" :rules="{ required: true, message: '请选择商品参数', trigger: 'blur' }">
        <el-checkbox-group v-model="selectedAttrParamIdsArr" size="medium">
          <el-checkbox v-for="(item, index) in selectProductParamCate" :key="index" :label="item.id" :disabled="value.alcoholStatus == '1' && (item.name == '年份' ||item.name == '容量')"
          >{{item.name}}</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="商品参数：" :rules="{ required: true, message: '请选择商品参数', trigger: 'blur' }">
        <el-card shadow="never" class="cardBg">
          <div v-for="(item,index) in selectProductParam" :key="index" :class="{littleMarginTop:index!==0}">
            <div class="paramInputLabel">{{item.name}}:</div>
            <el-select v-if="item.inputType===1" class="paramInput" v-model="selectProductParam[index].value" @change="changeProductTitle" :placeholder="'请选择' + item.name" filterable>
              <!-- <el-option
                v-for="item in getParamInputList(item.inputList)"
                :key="item"
                :label="item"
                :value="item">
              </el-option> -->
              <el-option
              v-for="(item2,index) in getParamInputList(item.inputList)"
              :key="index"
              :label="item2"
              :value="item2"
              ></el-option>
            </el-select>
            <el-input v-else class="paramInput" @change="changeProductTitle"  v-model="selectProductParam[index].value"></el-input>
          </div>
        </el-card>
      </el-form-item>

      <el-form-item label="生产酒庄：" v-if="value.alcoholStatus == '1'" prop="codeOriginWineryId" :rules="{ required: true, message: '请选择生产酒庄', trigger: 'blur' }">
        <el-select
          v-model="codeOriginWineryId"
          @change="handleCodeOriginWineryChange"
          filterable
          placeholder="请选择生产酒庄">
          <el-option
            @click.native="changeProductTitle"
            v-for="item in codeOriginWineryOptions"
            :key="item.id"
            :label="item.name+'-'+item.code"
            :value="item.id">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="自定义编码" v-if="codeOriginWineryLevel === 1 && value.alcoholStatus == '1'" :rules="{ required: true, message: '请输入自定义编码', trigger: 'blur' }">
        <el-input v-model="codeOriginWineryCode" @change="changeProductTitle"  placeholder="请輸入2位数字或英文自定义代号"></el-input>
      </el-form-item>
      <el-form-item label="自定义编码" v-if="codeOriginWineryLevel === 2 && value.alcoholStatus == '1'" :rules="{ required: true, message: '请选择自定义编码', trigger: 'blur' }">
        <el-select
          v-model="codeOriginWineryCode"
          filterable
          @change="handleCodeOriginWineryCodeChange"
          placeholder="请选择自定义编码">
          <el-option
            @click.native="changeProductTitle"
            v-for="item in codeOriginWineryCoptions"
            :key="item.code"
            :label="item.name+'-'+item.code"
            :value="item.code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="商品名称"   :rules="{ required: true, message: '请输入商品名称', trigger: 'blur' }">
        <el-input v-model="value.name" @change="changeTitle" placeholder="请输入商品名称"></el-input>
      </el-form-item>
      <el-form-item label="副标题"  :rules="{ required: true, message: '请输入商品副标题', trigger: 'blur' }">
        <el-input v-model="value.subTitle" @change="changeSubTitle" placeholder="请输入商品副标题"></el-input>
      </el-form-item>
<!--      <el-form-item label="赠送积分：" prop="giftPoint">-->
<!--        <el-input v-model="value.giftPoint" onkeypress='return( /[\d]/.test(String.fromCharCode(event.keyCode)))'></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="赠送成长值：">-->
<!--        <el-input v-model="value.giftGrowth"></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="积分购买限制：">-->
<!--        <el-input v-model="value.usePointLimit"></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="预告商品：">-->
<!--        <el-switch-->
<!--          v-model="value.previewStatus"-->
<!--          :active-value="1"-->
<!--          :inactive-value="0">-->
<!--        </el-switch>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="商品上架：">-->
<!--        <el-switch-->
<!--          v-model="value.publishStatus"-->
<!--          :active-value="1"-->
<!--          :inactive-value="0">-->
<!--        </el-switch>-->
<!--  </el-form-item>-->
<!--      <el-form-item label="商品推荐：">-->
<!--        <span style="margin-right: 10px">新品</span>-->
<!--        <el-switch-->
<!--          v-model="value.newStatus"-->
<!--          :active-value="1"-->
<!--          :inactive-value="0">-->
<!--        </el-switch>-->
<!--        <span style="margin-left: 10px;margin-right: 10px">推荐</span>-->
<!--        <el-switch-->
<!--          v-model="value.recommandStatus"-->
<!--          :active-value="1"-->
<!--          :inactive-value="0">-->
<!--        </el-switch>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="服务保证：">-->
<!--        <el-checkbox-group v-model="selectServiceList">-->
<!--          <el-checkbox :label="1">无忧退货</el-checkbox>-->
<!--          <el-checkbox :label="2">快速退款</el-checkbox>-->
<!--          <el-checkbox :label="3">正品保证</el-checkbox>-->
<!--        </el-checkbox-group>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="详细页标题：" prop="detailTitle">-->
<!--        <el-input v-model="value.detailTitle"></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="详细页描述：" prop="detailDesc">-->
<!--        <el-input v-model="value.detailDesc"></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="商品关键字：" prop="keywords">-->
<!--        <el-input v-model="value.keywords"></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="商品备注：" prop="note">-->
<!--        <el-input v-model="value.note" type="textarea" :autoSize="true"></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="选择优惠方式：">-->
<!--        <el-radio-group v-model="value.promotionType" size="small" @change="promotionTypeChange">-->
<!--          <el-radio-button :label="0">无优惠</el-radio-button>-->
<!--          <el-radio-button :label="1">特惠促销</el-radio-button>-->
<!--          <el-radio-button :label="2">会员价格</el-radio-button>-->
<!--          <el-radio-button :label="3">阶梯价格</el-radio-button>-->
<!--          <el-radio-button :label="4">满减价格</el-radio-button>-->
<!--        </el-radio-group>-->
<!--      </el-form-item>-->
<!--      <el-form-item v-show="value.promotionType===1">-->
<!--        <div>-->
<!--          开始时间：-->
<!--          <el-date-picker-->
<!--            v-model="value.promotionStartTime"-->
<!--            value-format="yyyy-MM-dd HH:mm:ss"-->
<!--            format="yyyy-MM-dd HH:mm:ss"-->
<!--            type="datetime"-->
<!--            :picker-options="pickerOptions1"-->
<!--            placeholder="选择开始时间">-->
<!--          </el-date-picker>-->
<!--        </div>-->
<!--        <div class="littleMargin">-->
<!--          结束时间：-->
<!--          <el-date-picker-->
<!--            v-model="value.promotionEndTime"-->
<!--            value-format="yyyy-MM-dd HH:mm:ss"-->
<!--            format="yyyy-MM-dd HH:mm:ss"-->
<!--            type="datetime"-->
<!--            :picker-options="pickerOptions1"-->
<!--            placeholder="选择结束时间">-->
<!--          </el-date-picker>-->
<!--        </div>-->
<!--        <div class="littleMargin">-->
<!--          促销价格：-->
<!--          <el-input style="width: 220px" v-model="value.promotionPrice" placeholder="输入促销价格"></el-input>-->
<!--        </div>-->

<!--      </el-form-item>-->
<!--      <el-form-item v-show="value.promotionType===2">-->
<!--        <div v-for="(item, index) in value.memberPriceList" :class="{littleMargin:index!==0}">-->
<!--          {{item.memberLevelName}}：-->
<!--          <el-input v-model="item.memberPrice" style="width: 200px"></el-input>-->
<!--        </div>-->
<!--      </el-form-item>-->
<!--      <el-form-item v-show="value.promotionType===3">-->
<!--        <el-table :data="value.productLadderList"-->
<!--                  style="width: 80%" border>-->
<!--          <el-table-column-->
<!--            label="数量"-->
<!--            align="center"-->
<!--            width="120">-->
<!--            <template slot-scope="scope">-->
<!--              <el-input v-model="scope.row.count"></el-input>-->
<!--            </template>-->
<!--          </el-table-column>-->
<!--          <el-table-column-->
<!--            label="折扣"-->
<!--            align="center"-->
<!--            width="120">-->
<!--            <template slot-scope="scope">-->
<!--              <el-input v-model="scope.row.discount"></el-input>-->
<!--            </template>-->
<!--          </el-table-column>-->
<!--          <el-table-column-->
<!--            align="center"-->
<!--            label="操作">-->
<!--            <template slot-scope="scope">-->
<!--              <el-button type="text" @click="handleRemoveProductLadder(scope.$index, scope.row)">删除</el-button>-->
<!--              <el-button type="text" @click="handleAddProductLadder(scope.$index, scope.row)">添加</el-button>-->
<!--            </template>-->
<!--          </el-table-column>-->
<!--        </el-table>-->
<!--      </el-form-item>-->
<!--      <el-form-item v-show="value.promotionType===4">-->
<!--        <el-table :data="value.productFullReductionList"-->
<!--                  style="width: 80%" border>-->
<!--          <el-table-column-->
<!--            label="满"-->
<!--            align="center"-->
<!--            width="120">-->
<!--            <template slot-scope="scope">-->
<!--              <el-input v-model="scope.row.fullPrice"></el-input>-->
<!--            </template>-->
<!--          </el-table-column>-->
<!--          <el-table-column-->
<!--            label="立减"-->
<!--            align="center"-->
<!--            width="120">-->
<!--            <template slot-scope="scope">-->
<!--              <el-input v-model="scope.row.reducePrice"></el-input>-->
<!--            </template>-->
<!--          </el-table-column>-->
<!--          <el-table-column-->
<!--            align="center"-->
<!--            label="操作">-->
<!--            <template slot-scope="scope">-->
<!--              <el-button type="text" @click="handleRemoveFullReduction(scope.$index, scope.row)">删除</el-button>-->
<!--              <el-button type="text" @click="handleAddFullReduction(scope.$index, scope.row)">添加</el-button>-->
<!--            </template>-->
<!--          </el-table-column>-->
<!--        </el-table>-->
<!--      </el-form-item>-->
      <el-form-item style="text-align: center">
        <el-button size="medium" @click="handlePrev">上一步</el-button>
        <el-button type="primary" size="medium" @click="handleNext" v-preventReClick>完成</el-button>
<!--        <el-button type="primary" size="medium" @click="handleNext" v-preventReClick>下一步，填写商品关联</el-button>-->
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
  import {listLevel as fetchMemberLevelList} from '@/api/shop/memberLevel'
  import { getSpecAndParamList, getSpecAndParamListByCid } from '@/api/shop/productAttr'
  import { fetchCodeOriginWineryTreeList,fetchCodeOriginWineryListAll } from '@/api/shop/codeOriginWinery'

  export default {
    name: "ProductSaleDetail",
    props: {
      value: Object,
      isEdit: {
        type: Boolean,
        default: false
      }
    },
    data() {
      return {
        //日期选择器配置
        pickerOptions1: {
          disabledDate(time) {
            return time.getTime() < Date.now()-3600 * 1000 * 24;
          }
        },
        //选中的商品参数
        selectProductParam: [],
        //全部的商品参数
        selectProductParamCate: [],
        //参数选择
        selectedAttrParamIdsArr:[],
        //生产酒庄
        codeOriginWineryOptions:[],
        //自定义编码
        codeOriginWineryCoptions:[],
        //生产酒庄Id
        codeOriginWineryId:null,
        //自定义编码
        codeOriginWineryCode:null,
        codeOriginWineryLevel:1,

        rules:{
          giftPoint:[
            // {max: 8, message: '长度在 0 到 80 个字符', trigger: 'blur'}
          ],
          detailTitle:[
            {max: 250, message: '长度在 0 到 250 个字符', trigger: 'blur'}
          ],
          detailDesc:[
            {max: 500, message: '长度在 0 到 500 个字符', trigger: 'blur'}
          ],
          keywords:[
            {max: 250, message: '长度在 0 到 250 个字符', trigger: 'blur'}
          ],
          note:[
            {max: 250, message: '长度在 0 到 250 个字符', trigger: 'blur'}
          ],
        }
      }
    },
    created() {
      if (this.isEdit) {
        // this.handleEditCreated();
      } else {
        fetchMemberLevelList({defaultStatus: 0}).then(response => {
          let memberPriceList = [];
          for (let i = 0; i < response.rows.length; i++) {
            let item = response.rows[i];
            memberPriceList.push({memberLevelId: item.id, memberLevelName: item.name})
          }
          this.value.memberPriceList = memberPriceList;
        });
      }
      this.getCodeOriginWineryList();
    },
    computed: {
      productId(){
        return this.value.id;
      },
      productAttributeCategoryId(){
        return this.value.productAttributeCategoryId;
      },
      //选中的服务保证
      selectServiceList: {
        get() {
          let list = [];
          if (this.value.serviceIds === undefined || this.value.serviceIds == null || this.value.serviceIds === '') return list;
          let ids = this.value.serviceIds.split(',');
          for (let i = 0; i < ids.length; i++) {
            list.push(Number(ids[i]));
          }
          return list;
        },
        set(newValue) {
          let serviceIds = '';
          if (newValue != null && newValue.length > 0) {
            for (let i = 0; i < newValue.length; i++) {
              serviceIds += newValue[i] + ',';
            }
            if (serviceIds.endsWith(',')) {
              serviceIds = serviceIds.substr(0, serviceIds.length - 1)
            }
            this.value.serviceIds = serviceIds;
          } else {
            this.value.serviceIds = null;
          }
          console.log("this.value.serviceIds:",this.value.serviceIds)
        }
      },
      //商品的编号
      selectedAttrParamIds(){
        return this.value.selectedAttrParamIds;
      },
    },
    watch:{
      productId: function(newValue) {
        if (!this.isEdit) return;
        // if (this.hasEditCreated) return;
        if (newValue === undefined || newValue == null || newValue === 0)
          return;
        this.getProductAttrListCate(this.value.productAttributeCategoryId);
        this.initEditCodeOriginWinery();
      },
      productAttributeCategoryId: function(newValue) {
        if (newValue === undefined || newValue == null || newValue === 0)
          return;
        this.selectProductParam = [];
        this.value.selectedAttrParamIds = null;
        if(!this.isEdit){
          this.selectedAttrParamIdsArr = [];
        }
        this.getProductAttrListCate(this.value.productAttributeCategoryId);
      },
      selectedAttrParamIds:function (newValue) {
        if(newValue == null || !newValue || newValue == ''){
          return ;
        }
        this.getProductAttrList(newValue);
        console.log("this.value.selectedAttrParamIds:",newValue)
      },
      selectedAttrParamIdsArr:function (newValue) {
        if(newValue == null || !newValue || newValue.length == 0){
          return ;
        }
        this.value.selectedAttrParamIds = newValue;
      },
    },
    methods: {
      handleEditCreated() {
        let ids = this.value.serviceIds.split(',');
        console.log('handleEditCreated', ids);
        for (let i = 0; i < ids.length; i++) {
          this.selectServiceList.push(Number(ids[i]));
        }
      },
      getProductAttrListCate(cid) {
        // this.getProductAttrList(cid);
        if(this.oldProductAttributeCategoryId == null){
          this.oldProductAttributeCategoryId = cid
        }
        getSpecAndParamListByCid(cid).then(response => {
          let map = response.data;
          this.selectProductParamCate = [];
          for (let i = 0; i < map.selectProductParam.length; i++) {
            this.selectProductParamCate.push({id: map.selectProductParam[i].id, name: map.selectProductParam[i].name});
            if(map.selectProductParam[i].name == "容量" || map.selectProductParam[i].name == "年份"){
              if(this.selectedAttrParamIdsArr.indexOf(parseInt(map.selectProductParam[i].id)) == -1) {
                this.selectedAttrParamIdsArr.push(parseInt(map.selectProductParam[i].id))
              }
            }
          }
          console.log("map:",map)
          console.log("this.selectProductParamCate:",this.selectProductParamCate)
        });
        var ids = this.value.selectedAttrParamIds;
        if(ids == null || ids == ''){
          return ;
        }
        var a = ids.split(",");
        for(var i=0;i<a.length;i++){
          console.log("aaaa:",a[i])
          if(this.selectedAttrParamIdsArr.indexOf(parseInt(a[i]) == -1)){
            this.selectedAttrParamIdsArr.push(parseInt(a[i]))
          }
        }
      },
      handleRemoveProductLadder(index, row) {
        let productLadderList = this.value.productLadderList;
        if (productLadderList.length === 1) {
          productLadderList.pop();
          productLadderList.push({
            count: 0,
            discount: 0,
            price: 0
          })
        } else {
          productLadderList.splice(index, 1);
        }
      },
      handleAddProductLadder(index, row) {
        let productLadderList = this.value.productLadderList;
        if (productLadderList.length < 3) {
          productLadderList.push({
            count: 0,
            discount: 0,
            price: 0
          })
        } else {
          this.$message({
            message: '最多只能添加三条',
            type: 'warning'
          });
        }
      },
      handleRemoveFullReduction(index, row) {
        let fullReductionList = this.value.productFullReductionList;
        if (fullReductionList.length === 1) {
          fullReductionList.pop();
          fullReductionList.push({
            fullPrice: 0,
            reducePrice: 0
          });
        } else {
          fullReductionList.splice(index, 1);
        }
      },
      handleAddFullReduction(index, row) {
        let fullReductionList = this.value.productFullReductionList;
        if (fullReductionList.length < 3) {
          fullReductionList.push({
            fullPrice: 0,
            reducePrice: 0
          });
        } else {
          this.$message({
            message: '最多只能添加三条',
            type: 'warning'
          });
        }
      },
      promotionTypeChange() {
        if(this.value.promotionType === 4){
          if(!this.value.productFullReductionList || this.value.productFullReductionList.length < 1){
            this.value.productFullReductionList = [{fullPrice: 0, reducePrice: 0}];
          }
        }
      },
      getProductAttrList(ids) {
        if(ids == null){
          return ;
        }
        getSpecAndParamList(ids).then(response => {
          let list = response.data;
          var oldSelectProductParam = this.selectProductParam;
          this.selectProductParam = [];
          for (let i = 0; i < list.length; i++) {
            if(list[i] == null || list[i].id == null){
              continue;
            }
            let value=null;
            if(this.isEdit){
              //编辑模式下获取参数属性
              value= this.getEditParamValue(list[i].id);
            }
            //将已编辑的数据给重新设置到商品参数中
            for(var j = 0;j<oldSelectProductParam.length;j++){
              if(list[i].id == oldSelectProductParam[j].id && oldSelectProductParam[j].value && oldSelectProductParam[j].value != null){
                value = oldSelectProductParam[j].value;
              }
            }
            this.selectProductParam.push({
              id: list[i].id,
              name: list[i].name,
              value: value,
              inputType: list[i].inputType,
              inputList: list[i].inputList
            });
          }
          console.log("value.getSpecAndParamList:",this.selectProductParam)
        });
      },
      mergeProductParam() {
        this.value.productAttributeValueBondedList = [];
        this.value.productAttributeValueOverseasList = [];
        this.value.productAttributeValueDomesticList = [];
        console.log("this.selectProductParam:",this.selectProductParam)
        for (let i = 0; i < this.selectProductParam.length; i++) {
          let param = this.selectProductParam[i];
          if(this.value.warehouseTypes.indexOf("0") != -1){
            this.value.productAttributeValueBondedList.push({
              productAttributeId: param.id,
              value: param.value
            });
          }
          if(this.value.warehouseTypes.indexOf("1") != -1){
            this.value.productAttributeValueDomesticList.push({
              productAttributeId: param.id,
              value: param.value
            });
          }
          if(this.value.warehouseTypes.indexOf("2") != -1){
            this.value.productAttributeValueOverseasList.push({
              productAttributeId: param.id,
              value: param.value
            });
          }

        }
      },
      //获取属性的值
      getEditParamValue(id){
        let list = [];
        if(this.value.productAttributeValueBondedList && this.value.productAttributeValueBondedList.length > 0 && list.length == 0){
          list = this.value.productAttributeValueBondedList;
        }
        if(this.value.productAttributeValueDomesticList && this.value.productAttributeValueDomesticList.length > 0 && list.length == 0){
          list = this.value.productAttributeValueDomesticList;
        }
        if(this.value.productAttributeValueOverseasList && this.value.productAttributeValueOverseasList.length > 0 && list.length == 0){
          list = this.value.productAttributeValueOverseasList;
        }
        for(let i=0;i<list.length;i++){
          if(id===list[i].productAttributeId){
            return list[i].value;
          }
        }
      },
      getCodeOriginWineryList() {
        fetchCodeOriginWineryTreeList().then(response => {
          this.codeOriginWineryOptions = response.data;

          console.log("fetchCodeOriginWineryTreeList::::::::::::",response)

          this.initEditCodeOriginWinery();
        });
      },
      handleCodeOriginWineryChange(val) {
        for (let i = 0; i < this.codeOriginWineryOptions.length; i++) {
          if (this.codeOriginWineryOptions[i].id === val) {
            var obj = this.codeOriginWineryOptions[i];
            this.codeOriginWineryId = val;
            if(obj.shopCodeOriginWineryModelList != null && obj.shopCodeOriginWineryModelList.length>0){
              this.codeOriginWineryLevel = 2;
              this.codeOriginWineryCoptions = obj.shopCodeOriginWineryModelList;
              this.codeOriginWineryCode = null;
            }else{
              this.codeOriginWineryCode = val;
              this.codeOriginWineryLevel = 1;
              this.codeOriginWineryCode = null;
            }
            break;
          }
        }
        // this.changeProductTitle()
      },
      //选择的酒庄、自定义编码、容量、年份自动生成商品名称
      handleCodeOriginWineryCodeChange(val) {
        this.codeOriginWineryCode = val;
        // this.changeProductTitle()
      },
      initEditCodeOriginWinery(){
        var codeOriginWineryId = this.value.codeOriginWineryId;
        fetchCodeOriginWineryListAll().then(response => {
          var codeOriginWineryOptions = response.data;
          console.log("fetchCodeOriginWineryListAll::::::::::::",response)
          for (let i = 0; i < codeOriginWineryOptions.length; i++) {
            if (codeOriginWineryOptions[i].id === codeOriginWineryId) {
              this.handleCodeOriginWineryChange(codeOriginWineryId);
              break;
            }
          }
          this.codeOriginWineryId = codeOriginWineryId;
          this.codeOriginWineryCode = this.value.codeOriginWineryCode

        });

      },

      // 设置商品标题
      changeProductTitle() {

          let prodParam = '',chateauChineseName = '',chateauEnglishName = '',codeName = '';
          // 年份容量处理
          if(this.selectProductParam && this.selectProductParam.length != 0) {
            this.selectProductParam[0].value = this.selectProductParam[0].value ? this.selectProductParam[0].value : ''
            this.selectProductParam[1].value = this.selectProductParam[1].value ? this.selectProductParam[1].value : ''

            prodParam = this.selectProductParam[1].value + ' ' + this.selectProductParam[0].value + ' '
          }else{
            const [ param1, param2 ] = this.value.productAttributeValueList
            param1.value = param1.value ? param1.value : ''
            param2.value = param2.value ? param2.value : ''

            prodParam = param2.value + ' ' + param1.value
          }

          const chateauObj = this.codeOriginWineryOptions.filter(v => v.id === this.codeOriginWineryId)[0]
          // chateau = chateauObj ? chateauObj.name + '-' + chateauObj.code : '';
          // 酒庄中文名
          chateauChineseName = chateauObj && chateauObj.name ? chateauObj.name+' ': ''
          // 酒庄英文名
          chateauEnglishName = chateauObj && chateauObj.englishName ? chateauObj.englishName+' ': ''

          // 自定义编号名称
          /*const codeObj = this.codeOriginWineryCoptions.filter(v => v.code === this.codeOriginWineryCode)[0]
          codeName = codeObj ? codeObj.name : ''*/
        if (this.codeOriginWineryCode) {
          if(this.codeOriginWineryLevel == 2){
            const codeObj = this.codeOriginWineryCoptions.filter(v => v.code === this.codeOriginWineryCode)[0];
            codeName = codeObj && codeObj.name ?  codeObj.name : '';
          }
        }

          /* const productTitle = `${chateauChineseName} ${codeName} ${chateauEnglishName ? chateauEnglishName + ' ' : ''}${prodParam}`
          const productSubTitle = `${chateauChineseName} ${codeName} ${chateauEnglishName ? chateauEnglishName + ' ' : ''}${prodParam}` */
          const productTitle = chateauChineseName+codeName+' '+chateauEnglishName+' '+prodParam
          const productSubTitle = chateauChineseName+codeName+' '+chateauEnglishName+' '+prodParam

          this.value.name = productTitle
          this.value.subTitle = productSubTitle
      },
      // 标题修改内容
      changeTitle(val) {
        this.value.name = val
      },
      // 副标题修改内容
      changeSubTitle(val) {
        this.value.subTitle = val
      },
      getParamInputList(inputList) {
        return inputList.split(',');
      },
      handlePrev() {
        this.value.codeOriginWineryId = this.codeOriginWineryId;
        this.value.codeOriginWineryCode = this.codeOriginWineryCode;
        this.mergeProductParam();
        this.$emit('prevStep')
      },
      handleNext() {
        if((this.selectedAttrParamIdsArr == null || this.selectedAttrParamIdsArr.length < 1) && !this.isEdit){
          this.$message({
            type: 'warning',
            message: "请选择商品参数"
          });
          return ;
        }
        if(this.value.alcoholStatus == '1'){
          if(this.codeOriginWineryCode == null){
            this.$message({
              type: 'warning',
              message: "请输入或选择自定义编码"
            });
            return ;
          }
          if(this.codeOriginWineryCode.length > 2 ){
            this.$message({
              type: 'warning',
              message: "自定义编码最多两位字符"
            });
            return ;
          }
          var reg =  /^\d+$|^\d+[.]?\d+$/;
          if(!this.codeOriginWineryCode.match(reg)){
            this.$message({
              type: 'warning',
              message: "自定义编码只能输入数字"
            });
            return ;
          }
          this.value.codeOriginWineryId = this.codeOriginWineryId;
          this.value.codeOriginWineryCode = this.codeOriginWineryCode;

          for (let i = 0; i < this.selectProductParam.length; i++) {
            if (this.selectProductParam[i].name == "年份" || this.selectProductParam[i].name == "容量") {
              if (!this.selectProductParam[i].value || this.selectProductParam[i].value == null) {
                this.$message({
                  message: this.selectProductParam[i].name + '不能为空',
                  type: 'warning'
                });
                return false;
              }
            }
          }
        }
        this.mergeProductParam();
        this.$emit('finishCommit')
        // this.$emit('nextStep')
      }
    }
  }
</script>

<style scoped>
  .littleMargin {
    margin-top: 10px;
  }
</style>
