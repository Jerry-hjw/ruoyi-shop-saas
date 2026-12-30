<template> 
  <div>
    <el-button @click="openDialog">选择商品</el-button>
    <el-table :data="value.selectAssociateProductList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="ID" align="center">
        <template slot-scope="scope">{{scope.row.id}}</template>
      </el-table-column>
      <el-table-column label="商品名称" align="center">
        <template slot-scope="scope">{{scope.row.name}}</template>
      </el-table-column>
      <el-table-column label="商品货号" align="center">
        <template slot-scope="scope">{{scope.row.productSn}}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row,scope.$index)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="选择商品" :visible.sync="dialogVisible" width="50%">
      <div>
        <el-button
          style="float:right"
          type="primary"
          @click="getList()"
          size="small">
          查询搜索
        </el-button>
      </div>
    <div>
      <el-form :inline="true" :model="listQuery" size="small" label-width="140px">
        <el-form-item label="商品编号：">
          <el-input v-model="listQuery.id" class="input-width" placeholder="商品编号"></el-input>
        </el-form-item>
        <el-form-item label="商品名称：">
          <el-input v-model="listQuery.name" class="input-width" placeholder="商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品货号：">
          <el-input v-model="listQuery.productSn" class="input-width" placeholder="商品货号"></el-input>
        </el-form-item>
      </el-form>
    </div>
      <div class="table-container">
        <el-table ref="orderTable"
                  :data="associateProductList"
                  style="width: 100%;"
                  @selection-change="handleSelectionChange"
                  border>
          <el-table-column type="selection" align="center"></el-table-column>
          <el-table-column label="ID" align="center">
            <template slot-scope="scope">{{scope.row.id}}</template>
          </el-table-column>
          <el-table-column label="商品名称" align="center">
            <template slot-scope="scope">{{scope.row.name}}</template>
          </el-table-column>
          <el-table-column label="商品货号" align="center">
            <template slot-scope="scope">{{scope.row.productSn}}</template>
          </el-table-column>
        </el-table>
      </div>
      <div slot="footer" class="dialog-footer" style="margin-top: 10px">
        <el-button type="primary" @click="save">保 存</el-button>
        <el-button @click="dialogVisible=false">返 回</el-button>
      </div>
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          layout="total, sizes,prev, pager, next,jumper"
          :page-size="listQuery.pageSize"
          :page-sizes="[5,10,15]"
          :current-page.sync="listQuery.pageNum"
          :total="total">
        </el-pagination>
      </div>
      <div style="clear: both;"></div>
    </el-dialog>

  </div>
</template>
<script>
import ElImageViewer from 'element-ui/packages/image/src/image-viewer';
import defaultIcon from '@/assets/default_images/load_failure.jpg'
import Template from '@/views/shop/template/index'
import { productList } from '@/api/shop/product'

const defaultListQuery = {
  name: null,
  pageNum: 1,
  pageSize: 10,
  warehouseTypes:'2',
  productSn:null,
  productId:null,
  id:null
};

export default {
  name: 'associationProductSelect',
  props: {
    value: {}
  },
  components: {
    Template,
    ElImageViewer
  },
  computed: {
    warehouseTypes(){
      return this.value.warehouseTypes;
    },
  },
  data() {
    return {
      defaultImageUrl: defaultIcon,
      showViewer:false,
      imgUrl: '',
      associateProductList:[],
      listQuery: Object.assign({}, defaultListQuery),
      multipleSelection: [],
      dialogVisible: false,
      total:null,
    };
  },
  created() {

  },
  watch:{
    warehouseTypes: function(newValue) {
      console.log("this.newValue:::",newValue)
      if(this.value.id != null){
        return ;
      }
      this.value.selectAssociateProductList = [];
    },
  },
  methods: {
    getList() {
      console.log("this.listQuery:::",this.listQuery)
      console.log("this.value:::",this.value)
      console.log("this.warehouseTypes:::",this.warehouseTypes)
      this.listQuery.warehouseTypes = this.warehouseTypes;
      this.listQuery.productId = this.value.id;
      productList(this.listQuery).then(response => {
        console.log("productList:::",response)
        this.associateProductList = response.rows;
        this.total = response.total;
      });
    },
    handleSelectionChange(val){
      this.multipleSelection = val;
      console.log("this.multipleSelection:::",this.multipleSelection)
    },
    handleSizeChange(val){
      this.listQuery.pageNum = 1;
      this.listQuery.pageSize = val;
      this.getList();
    },
    handleCurrentChange(val){
      this.listQuery.pageNum = val;
      this.getList();
    },
    openDialog(){
      if(this.value.specType === 1){
        this.$message({
          message: '多规格商品不支持商品关联',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      this.dialogVisible = true;
      this.getList();
    },
    handleDelete(obj,index){
      console.log("obj::",obj);
      console.log("index::",index);
      this.value.selectAssociateProductList.splice(index,1);
    },
    save(){
      if(this.value.selectAssociateProductList == null){
        this.value.selectAssociateProductList = [];
      }
      for(var selected of this.multipleSelection){
        console.log("this.multipleSelection22:::",this.multipleSelection)
        for(var old of this.value.selectAssociateProductList){
          if(selected.id == old.id){
            this.$message({
              type: 'warning',
              message: old.name + "已存在，请勿重复添加"
            });
            return ;
          }
        }
        this.value.selectAssociateProductList.push(selected)
      }
      this.dialogVisible = false;
    }
  }
}
</script>
<style scoped>

</style>


