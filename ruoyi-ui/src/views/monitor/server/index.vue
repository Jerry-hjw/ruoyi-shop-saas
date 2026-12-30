<template>
  <div class="app-container">
    <el-row>
      <el-col :span="12" class="card-box">
        <el-card>
          <div slot="header"><span>CPU</span></div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <thead>
                <tr>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_attribute')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_value')}}</div></th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_coreNumber')}}</div></td>
                  <td><div class="cell" v-if="server.cpu">{{ server.cpu.cpuNum }}</div></td>
                </tr>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_userUsed')}}</div></td>
                  <td><div class="cell" v-if="server.cpu">{{ server.cpu.used }}%</div></td>
                </tr>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_systemUsed')}}</div></td>
                  <td><div class="cell" v-if="server.cpu">{{ server.cpu.sys }}%</div></td>
                </tr>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_freeUsed')}}</div></td>
                  <td><div class="cell" v-if="server.cpu">{{ server.cpu.free }}%</div></td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12" class="card-box">
        <el-card>
          <div slot="header"><span>{{$t('tablecol.monitor_server_memory')}}</span></div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <thead>
                <tr>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_attribute')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_memory')}}</div></th>
                  <th class="is-leaf"><div class="cell">JVM</div></th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_totalMemory')}}</div></td>
                  <td><div class="cell" v-if="server.mem">{{ server.mem.total }}G</div></td>
                  <td><div class="cell" v-if="server.jvm">{{ server.jvm.total }}M</div></td>
                </tr>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_usedMemory')}}</div></td>
                  <td><div class="cell" v-if="server.mem">{{ server.mem.used}}G</div></td>
                  <td><div class="cell" v-if="server.jvm">{{ server.jvm.used}}M</div></td>
                </tr>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_surplusMemory')}}</div></td>
                  <td><div class="cell" v-if="server.mem">{{ server.mem.free }}G</div></td>
                  <td><div class="cell" v-if="server.jvm">{{ server.jvm.free }}M</div></td>
                </tr>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_usedRadio')}}</div></td>
                  <td><div class="cell" v-if="server.mem" :class="{'text-danger': server.mem.usage > 80}">{{ server.mem.usage }}%</div></td>
                  <td><div class="cell" v-if="server.jvm" :class="{'text-danger': server.jvm.usage > 80}">{{ server.jvm.usage }}%</div></td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-card>
      </el-col>

      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>{{$t('tablecol.monitor_server_serverMessage')}}</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tbody>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_serverName')}}</div></td>
                  <td><div class="cell" v-if="server.sys">{{ server.sys.computerName }}</div></td>
                  <td><div class="cell">{{$t('tablecol.monitor_server_operatingSystem')}}</div></td>
                  <td><div class="cell" v-if="server.sys">{{ server.sys.osName }}</div></td>
                </tr>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_serverIp')}}</div></td>
                  <td><div class="cell" v-if="server.sys">{{ server.sys.computerIp }}</div></td>
                  <td><div class="cell">{{$t('tablecol.monitor_server_systemArchitecture')}}</div></td>
                  <td><div class="cell" v-if="server.sys">{{ server.sys.osArch }}</div></td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-card>
      </el-col>

      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>{{$t('tablecol.monitor_server_JavaVirtualMachine')}}</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tbody>
                <tr>
                  <td><div class="cell">{{$t('tablecol.monitor_server_JavaName')}}</div></td>
                  <td><div class="cell" v-if="server.jvm">{{ server.jvm.name }}</div></td>
                  <td><div class="cell">{{$t('tablecol.monitor_server_JavaVersion')}}</div></td>
                  <td><div class="cell" v-if="server.jvm">{{ server.jvm.version }}</div></td>
                </tr>
<!--                <tr>-->
<!--                  <td><div class="cell">{{$t('tablecol.monitor_server_JavaOpenTime')}}</div></td>-->
<!--                  <td><div class="cell" v-if="server.jvm">{{ server.jvm.startTime }}</div></td>-->
<!--                  <td><div class="cell">{{$t('tablecol.monitor_server_JavaRunTime')}}</div></td>-->
<!--                  <td><div class="cell" v-if="server.jvm">{{ server.jvm.runTime }}</div></td>-->
<!--                </tr>-->
                <tr>
                  <td colspan="1"><div class="cell">{{$t('tablecol.monitor_server_JavaInstall')}}</div></td>
                  <td colspan="3"><div class="cell" v-if="server.jvm">{{ server.jvm.home }}</div></td>
                </tr>
                <tr>
                  <td colspan="1"><div class="cell">{{$t('tablecol.monitor_server_JavaProject')}}</div></td>
                  <td colspan="3"><div class="cell" v-if="server.sys">{{ server.sys.userDir }}</div></td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-card>
      </el-col>

      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>{{$t('tablecol.monitor_server_driveStatus')}}</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <thead>
                <tr>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_driveAddress')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_driveFile')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_driveType')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_driveTotal')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_driveAvailable')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_driveUsed')}}</div></th>
                  <th class="is-leaf"><div class="cell">{{$t('tablecol.monitor_server_driveRadio')}}</div></th>
                </tr>
              </thead>
              <tbody v-if="server.sysFiles">
                <tr v-for="sysFile in server.sysFiles">
                  <td><div class="cell">{{ sysFile.dirName }}</div></td>
                  <td><div class="cell">{{ sysFile.sysTypeName }}</div></td>
                  <td><div class="cell">{{ sysFile.typeName }}</div></td>
                  <td><div class="cell">{{ sysFile.total }}</div></td>
                  <td><div class="cell">{{ sysFile.free }}</div></td>
                  <td><div class="cell">{{ sysFile.used }}</div></td>
                  <td><div class="cell" :class="{'text-danger': sysFile.usage > 80}">{{ sysFile.usage }}%</div></td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getServer } from "@/api/monitor/server";

export default {
  name: "Server",
  data() {
    return {
      // 加载层信息
      loading: [],
      // 服务器信息
      server: []
    };
  },
  created() {
    this.getList();
    this.openLoading();
  },
  methods: {
    /** 查询服务器信息 */
    getList() {
      getServer().then(response => {
        this.server = response.data;
        this.loading.close();
      });
    },
    // 打开加载层
    openLoading() {
      this.loading = this.$loading({
        lock: true,
        text: this.$t('tablecol.common_read'),
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    }
  }
};
</script>
