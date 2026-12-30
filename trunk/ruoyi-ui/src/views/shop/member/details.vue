<template>
  <div class="app-container">
    <el-row>
      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>会员详细</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tr v-if="false">
                <td><div class="cell">ID:</div></td>
                <td><div class="cell">{{memberData.id}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">用户头像:</div></td>
                <td>
                  <div class="cell">
                    <el-image style="width:180px;height:100px;" :src="getFilePath(memberData.icon)">
                      <div slot="error" class="image-slot">
                        <img style="height: 80px;width: 80px" :src="defaultImageUrl">
                      </div>
                    </el-image>
                    <img >
                  </div>
                </td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">用户名:</div>
                </td><td><div class="cell">{{memberData.username}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">昵称:</div>
                </td><td><div class="cell">{{memberData.nickname}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">性别:</div>
                <td>
                  <div class="cell">
                    <el-radio   v-model="gender" :label="0">未知</el-radio>
                    <el-radio   v-model="gender" :label="1">男</el-radio>
                    <el-radio   v-model="gender" :label="2">女</el-radio>
                  </div>
                </td>
              </tr>
<!--              <tr>-->
<!--                <td width="180px"><div class="cell">会员等级:</div>-->
<!--                </td><td><div class="cell"><span v-model="memberLevelId"></span>{{memberLevelIdFormat(memberData.memberLevelId)}}</div></td>-->
<!--              </tr>-->
              <tr>
                <td width="180px"><div class="cell">状态:</div></td>
                <td>
                  <div class="cell">
                    <el-radio   v-model="radio" :label="1">启用</el-radio>
                    <el-radio   v-model="radio" :label="0">禁用</el-radio>
                  </div>
                </td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">区号:</div>
                </td><td><div class="cell">{{memberData.areaCode}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">手机号码:</div>
                </td><td><div class="cell">{{memberData.phone}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">生日:</div>
                </td><td><div class="cell">{{memberData.birthday}}</div></td>
              </tr>
<!--              <tr>-->
<!--                <td width="180px"><div class="cell">所做城市:</div>-->
<!--                </td><td><div class="cell">{{memberData.city}}</div></td>-->
<!--              </tr>-->
<!--              <tr>-->
<!--                <td width="180px"><div class="cell">职业:</div>-->
<!--                </td><td><div class="cell">{{memberData.job}}</div></td>-->
<!--              </tr>-->
<!--              <tr>-->
<!--                <td width="180px"><div class="cell">个性签名:</div>-->
<!--                </td><td><div class="cell">{{memberData.personalizedSignature}}</div></td>-->
<!--              </tr>-->
<!--              <tr>-->
<!--                <td width="180px"><div class="cell">用户来源:</div>-->
<!--                </td><td><div class="cell">{{memberData.sourceType}}</div></td>-->
<!--              </tr>-->
              <tr>
                <td width="180px"><div class="cell">积分:</div>
                </td><td><div class="cell">{{memberData.integration}}</div></td>
              </tr>
<!--              <tr>-->
<!--                <td width="180px"><div class="cell">成长值:</div>-->
<!--                </td><td><div class="cell">{{memberData.growth}}</div></td>-->
<!--              </tr>-->
<!--              <tr>-->
<!--                <td width="180px"><div class="cell">剩余抽奖次数:</div>-->
<!--                </td><td><div class="cell">{{memberData.luckeyCount}}</div></td>-->
<!--              </tr>-->
              <tr>
                <td width="180px"><div class="cell">历史积分数量:</div>
                </td><td><div class="cell">{{memberData.historyIntegration}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">姓名:</div>
                </td><td><div class="cell">{{memberData.realName}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">证件类型:</div>
                </td><td><div class="cell">{{cardTypeFormat(memberData.cardType)}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">证件号码:</div>
                </td><td><div class="cell">{{(memberData.cardNumber != null && memberData.cardNumber != undefined )? "*******" + memberData.cardNumber .toString().substring(memberData.cardNumber.toString().length - 4,memberData.cardNumber.toString().length ) : ''}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">推荐码:</div>
                </td><td><div class="cell">{{memberData.referralCode}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">所属分销商:</div>
                </td><td><div class="cell">{{memberData.distributorName ||'无'}}</div></td>
              </tr>
              <tr v-if="memberData.promoterName">
                <td width="180px"><div class="cell">销售员:</div>
                </td><td><div class="cell">{{memberData.promoterName}}</div></td>
              </tr>
<!--              <tr>
                <td width="180px"><div class="cell">证件号码:</div>
                </td><td><div class="cell">{{memberData.cardNumber}}</div></td>
              </tr>-->
            </table>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
  import { getMemberDetailsData,memberLevel } from "@/api/shop/member";
  import defaultIcon from '@/assets/default_images/load_failure.jpg'

  export default {
    name: "MemberDetails",
    data() {
      return {
        memberData:{},
        radio:0,
        gender:0,
        memberLevelId:"",
        defaultImageUrl: defaultIcon,
      };
    },

    beforeRouteLeave (to, from, next) {
      if (to.name === 'MemberIndex') {
        to.meta.isUseCache = true;
      }
      next();
    },


    created() {
      const id = this.$route.params.id;
      this.openLoading();
      this.getList(id);
    },
    methods: {
      cardTypeFormat(value){
        console.log("value:" + value);
        //0身份证 1护照 2港澳台居民身份证 3港澳居民往来大陆通行证 4台湾居民往来大陆通行证 5外国人永久居留身份证 6港澳居民居住证 7台湾居民居住证 8内地居民港澳通行证 9军官证 10警官证 11士兵证
        if (value == 0){
          return '身份证';
        }else if (value == 1){
          return '护照'
        }else if (value == 2){
          return '港澳居民往来大陆通行证'
        }else if (value == 3){
          return '港澳居民往来大陆通行证（香港）'
        }else if (value == 4){
          return '台湾居民往来大陆通行证'
        }else if (value == 5){
          return '外国人永久居留身份证'
        }else if (value == 6){
          return '港澳居民居住证'
        }else if (value == 7){
          return '台湾居民居住证'
        }else if (value == 8){
          return '内地居民港澳通行证'
        }else if (value == 9){
          return '军官证'
        }else if (value == 10){
          return  '警官证'
        }else if (value == 11){
          return '士兵证'
        }else if(value == 12){
          return '港澳居民往来大陆通行证（澳门）'
        }
        else {
          return '未知类型'
        }
      },
      /** 查询服务器信息 */
      getList(id) {
        getMemberDetailsData(id).then(response => {
          this.memberData = response.data;
          this.radio = this.memberData.status;
          this.gender = this.memberData.gender;
          this.loading.close();
        });
      },
      // 打开加载层
      openLoading() {
        this.loading = this.$loading({
          lock: true,
          text: "拼命读取中",
          spinner: "el-icon-loading",
          background: "rgba(0, 0, 0, 0.7)"
        });
      }, getFilePath(data){
        return data?process.env.VUE_APP_BASE_API + data:null;
      },memberLevelIdFormat(id) {
        memberLevel().then(response => {
          for (var i = 0; i < response.data.length; i++) {
            if (response.data[i].dictValue == id){
              this.memberLevelId = response.data[i].dictLabel
            }
          }
        })
        return this.memberLevelId;
      },
    }
  };
</script>
