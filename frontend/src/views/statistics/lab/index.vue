<template>
  <div class="stats-container">
    <el-card>
      <div slot="header">
        <span>实验室统计</span>
        <el-button type="primary" size="small" style="float: right" @click="refreshData">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>

      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <div class="stats-card">
            <div class="stats-icon">
              <i class="el-icon-office-building"></i>
            </div>
            <div class="stats-info">
              <p class="stats-value">{{ stats.labCount }}</p>
              <p class="stats-label">实验室总数</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stats-card">
            <div class="stats-icon" style="background: linear-gradient(135deg, #E6A23C, #f093fb)">
              <i class="el-icon-monitor"></i>
            </div>
            <div class="stats-info">
              <p class="stats-value">{{ stats.equipmentCount }}</p>
              <p class="stats-label">设备总数</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stats-card">
            <div class="stats-icon" style="background: linear-gradient(135deg, #F56C6C, #fa709a)">
              <i class="el-icon-warning-outline"></i>
            </div>
            <div class="stats-info">
              <p class="stats-value">{{ stats.faultCount }}</p>
              <p class="stats-label">故障设备</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stats-card">
            <div class="stats-icon" style="background: linear-gradient(135deg, #67C23A, #38ef7d)">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stats-info">
              <p class="stats-value">{{ stats.bookingCount }}</p>
              <p class="stats-label">预约数量</p>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-card">
            <h3 class="chart-title">设备状态分布</h3>
            <div ref="statusChart" class="chart-container"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <h3 class="chart-title">实验室设备分布</h3>
            <div ref="labChart" class="chart-container"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <div class="chart-card">
            <h3 class="chart-title">设备类型分布</h3>
            <div ref="typeChart" class="chart-container"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <h3 class="chart-title">故障设备列表</h3>
            <el-table :data="faultList" border stripe v-loading="loading">
              <el-table-column prop="equipmentName" label="设备名称" width="200"></el-table-column>
              <el-table-column prop="equipmentCode" label="设备编号" width="120"></el-table-column>
              <el-table-column prop="faultDescription" label="故障描述" :show-overflow-tooltip="true"></el-table-column>
              <el-table-column prop="reportTime" label="报修时间" width="150">
                <template slot-scope="scope">
                  {{ formatDate(scope.row.reportTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template slot-scope="scope">
                  <el-tag :type="getFaultStatusType(scope.row.status)">
                    {{ getFaultStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="faultList.length === 0 && !loading" description="暂无故障设备"></el-empty>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'StatsLab',
  data() {
    return {
      loading: false,
      stats: {
        labCount: 0,
        equipmentCount: 0,
        faultCount: 0,
        bookingCount: 0
      },
      equipmentList: [],
      faultList: [],
      statusChart: null,
      labChart: null,
      typeChart: null
    }
  },
  created() {
    this.getStatistics()
  },
  methods: {
    getStatistics() {
      this.loading = true
      Promise.all([
        request.get('/api/equipment/statistics'),
        request.get('/api/equipment/fault/list', { params: { status: 'pending' } })
      ]).then(([equipmentRes, faultRes]) => {
        this.equipmentList = equipmentRes.data
        this.faultList = faultRes.data
        
        this.stats.equipmentCount = this.equipmentList.length
        this.stats.faultCount = this.equipmentList.filter(item => item.status === 'fault').length
        this.stats.labCount = [...new Set(this.equipmentList.map(item => item.location).filter(Boolean))].length
        
        this.$nextTick(() => {
          this.initStatusChart()
          this.initLabChart()
          this.initTypeChart()
        })
        
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
      
      request.get('/api/equipment/booking/list').then(res => {
        this.stats.bookingCount = res.data.total || 0
      })
    },
    refreshData() {
      this.getStatistics()
      this.$message.success('已刷新')
    },
    initStatusChart() {
      if (this.statusChart) {
        this.statusChart.dispose()
      }
      this.statusChart = echarts.init(this.$refs.statusChart)
      
      const statusMap = {
        'normal': { name: '正常', color: '#67C23A' },
        'fault': { name: '故障', color: '#F56C6C' },
        'maintenance': { name: '维护中', color: '#E6A23C' },
        'scrapped': { name: '已报废', color: '#909399' }
      }
      
      const statusCount = {}
      this.equipmentList.forEach(item => {
        const status = item.status || 'normal'
        statusCount[status] = (statusCount[status] || 0) + 1
      })
      
      const data = Object.entries(statusCount).map(([status, value]) => ({
        name: (statusMap[status] && statusMap[status].name) || status,
        value,
        itemStyle: { color: (statusMap[status] && statusMap[status].color) || '#409EFF' }
      }))
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '设备状态',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '20',
                fontWeight: 'bold'
              }
            },
            data: data
          }
        ]
      }
      this.statusChart.setOption(option)
      window.addEventListener('resize', () => this.statusChart.resize())
    },
    initLabChart() {
      if (this.labChart) {
        this.labChart.dispose()
      }
      this.labChart = echarts.init(this.$refs.labChart)
      
      const labMap = {}
      this.equipmentList.forEach(item => {
        const lab = item.location || '未分配'
        labMap[lab] = (labMap[lab] || 0) + 1
      })
      
      const labs = Object.entries(labMap).sort((a, b) => b[1] - a[1]).slice(0, 8)
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'category',
          data: labs.map(item => item[0]),
          axisLabel: {
            rotate: 30
          }
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '设备数量',
            type: 'bar',
            data: labs.map(item => item[1]),
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#667eea' },
                { offset: 1, color: '#764ba2' }
              ])
            },
            barWidth: '50%'
          }
        ]
      }
      this.labChart.setOption(option)
      window.addEventListener('resize', () => this.labChart.resize())
    },
    initTypeChart() {
      if (this.typeChart) {
        this.typeChart.dispose()
      }
      this.typeChart = echarts.init(this.$refs.typeChart)
      
      const typeMap = {}
      this.equipmentList.forEach(item => {
        const type = item.equipmentType || '其他'
        typeMap[type] = (typeMap[type] || 0) + 1
      })
      
      const data = Object.entries(typeMap).map(([name, value]) => ({ name, value }))
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '设备类型',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '20',
                fontWeight: 'bold'
              }
            },
            data: data
          }
        ]
      }
      this.typeChart.setOption(option)
      window.addEventListener('resize', () => this.typeChart.resize())
    },
    getFaultStatusType(status) {
      const typeMap = {
        pending: 'warning',
        handling: 'primary',
        resolved: 'success'
      }
      return typeMap[status] || 'info'
    },
    getFaultStatusText(status) {
      const textMap = {
        pending: '待处理',
        handling: '处理中',
        resolved: '已解决'
      }
      return textMap[status] || status
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.stats-container {
  .stats-card {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    
    .stats-icon {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      background: linear-gradient(135deg, #409EFF, #667eea);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20px;
      
      i {
        font-size: 28px;
        color: #fff;
      }
    }
    
    .stats-info {
      .stats-value {
        margin: 0;
        font-size: 28px;
        font-weight: bold;
        color: #303133;
      }
      
      .stats-label {
        margin: 5px 0 0;
        font-size: 14px;
        color: #909399;
      }
    }
  }
  
  .chart-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    
    .chart-title {
      margin: 0 0 15px;
      font-size: 16px;
      color: #303133;
      border-left: 3px solid #409EFF;
      padding-left: 10px;
    }
    
    .chart-container {
      height: 350px;
      width: 100%;
    }
  }
}
</style>
