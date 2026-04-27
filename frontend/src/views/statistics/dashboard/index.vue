<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h1>实验室数据大屏展示</h1>
      <p class="time">{{ currentTime }}</p>
    </div>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stats-card">
          <div class="stats-icon project-icon">
            <i class="el-icon-document"></i>
          </div>
          <div class="stats-info">
            <p class="stats-value">{{ stats.projectCount }}</p>
            <p class="stats-label">项目总数</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card">
          <div class="stats-icon equipment-icon">
            <i class="el-icon-cpu"></i>
          </div>
          <div class="stats-info">
            <p class="stats-value">{{ stats.equipmentCount }}</p>
            <p class="stats-label">设备总数</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card">
          <div class="stats-icon material-icon">
            <i class="el-icon-goods"></i>
          </div>
          <div class="stats-info">
            <p class="stats-value">{{ stats.materialCount }}</p>
            <p class="stats-label">材料种类</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card">
          <div class="stats-icon alert-icon">
            <i class="el-icon-warning"></i>
          </div>
          <div class="stats-info">
            <p class="stats-value">{{ stats.lowStockCount }}</p>
            <p class="stats-label">库存预警</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="chart-card">
          <h3 class="chart-title">项目进度统计</h3>
          <div ref="projectChart" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h3 class="chart-title">设备使用情况</h3>
          <div ref="equipmentChart" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="chart-card">
          <h3 class="chart-title">材料库存分布</h3>
          <div ref="materialChart" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h3 class="chart-title">最新公告</h3>
          <el-table :data="announcements" style="width: 100%" class="announcement-table">
            <el-table-column prop="title" label="标题" :show-overflow-tooltip="true"></el-table-column>
            <el-table-column prop="publishTime" label="发布时间" width="180">
              <template slot-scope="scope">
                {{ scope.row.publishTime }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'StatsDashboard',
  data() {
    return {
      currentTime: '',
      timer: null,
      stats: {
        projectCount: 15,
        equipmentCount: 25,
        materialCount: 80,
        lowStockCount: 5
      },
      announcements: [
        { title: '关于实验室安全检查的通知', publishTime: '2024-01-15 10:00:00' },
        { title: '新设备培训通知', publishTime: '2024-01-14 09:00:00' },
        { title: '假期实验室安排', publishTime: '2024-01-10 14:00:00' }
      ]
    }
  },
  mounted() {
    this.updateTime()
    this.timer = setInterval(() => {
      this.updateTime()
    }, 1000)
    this.$nextTick(() => {
      this.initCharts()
    })
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    updateTime() {
      const now = new Date()
      this.currentTime = now.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    initCharts() {
      this.initProjectChart()
      this.initEquipmentChart()
      this.initMaterialChart()
    },
    initProjectChart() {
      const chart = echarts.init(this.$refs.projectChart)
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['进行中', '已完成', '规划中'],
          textStyle: { color: '#fff' }
        },
        xAxis: {
          type: 'category',
          data: ['1月', '2月', '3月', '4月', '5月', '6月'],
          axisLine: { lineStyle: { color: '#304156' } },
          axisLabel: { color: '#bfcbd9' }
        },
        yAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: '#304156' } },
          axisLabel: { color: '#bfcbd9' },
          splitLine: { lineStyle: { color: '#304156' } }
        },
        series: [
          {
            name: '进行中',
            type: 'line',
            smooth: true,
            data: [8, 10, 12, 10, 8, 10],
            itemStyle: { color: '#409EFF' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
              ])
            }
          },
          {
            name: '已完成',
            type: 'line',
            smooth: true,
            data: [2, 3, 5, 7, 10, 12],
            itemStyle: { color: '#67C23A' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
              ])
            }
          },
          {
            name: '规划中',
            type: 'line',
            smooth: true,
            data: [5, 4, 3, 4, 5, 4],
            itemStyle: { color: '#E6A23C' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(230, 162, 60, 0.5)' },
                { offset: 1, color: 'rgba(230, 162, 60, 0.1)' }
              ])
            }
          }
        ]
      }
      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    },
    initEquipmentChart() {
      const chart = echarts.init(this.$refs.equipmentChart)
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          textStyle: { color: '#bfcbd9' }
        },
        series: [
          {
            name: '设备状态',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#304156',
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
                fontWeight: 'bold',
                color: '#fff'
              }
            },
            data: [
              { value: 15, name: '可用', itemStyle: { color: '#67C23A' } },
              { value: 6, name: '使用中', itemStyle: { color: '#409EFF' } },
              { value: 3, name: '维修中', itemStyle: { color: '#E6A23C' } },
              { value: 1, name: '已报废', itemStyle: { color: '#F56C6C' } }
            ]
          }
        ]
      }
      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    },
    initMaterialChart() {
      const chart = echarts.init(this.$refs.materialChart)
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'category',
          data: ['有机溶剂', '缓冲试剂', '实验耗材', '防护用品', '化学试剂'],
          axisLine: { lineStyle: { color: '#304156' } },
          axisLabel: { color: '#bfcbd9' }
        },
        yAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: '#304156' } },
          axisLabel: { color: '#bfcbd9' },
          splitLine: { lineStyle: { color: '#304156' } }
        },
        series: [
          {
            name: '库存数量',
            type: 'bar',
            data: [78, 125, 200, 150, 45],
            itemStyle: {
              color: function(params) {
                const colorList = ['#409EFF', '#67C23A', '#E6A23C', '#909399', '#F56C6C']
                return colorList[params.dataIndex]
              }
            },
            barWidth: '50%'
          }
        ]
      }
      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
  background: linear-gradient(135deg, #0c1929 0%, #1a2a3a 100%);
  min-height: 100vh;
  padding: 20px;
  color: #fff;
  
  .dashboard-header {
    text-align: center;
    margin-bottom: 20px;
    
    h1 {
      margin: 0;
      font-size: 32px;
      font-weight: bold;
      background: linear-gradient(90deg, #409EFF, #67C23A);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
    
    .time {
      margin: 10px 0 0;
      font-size: 18px;
      color: #bfcbd9;
    }
  }
  
  .stats-row {
    margin-bottom: 20px;
  }
  
  .stats-card {
    background: rgba(48, 65, 86, 0.8);
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    border: 1px solid rgba(64, 158, 255, 0.3);
    
    .stats-icon {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20px;
      
      i {
        font-size: 28px;
        color: #fff;
      }
    }
    
    .project-icon {
      background: linear-gradient(135deg, #409EFF, #667eea);
    }
    
    .equipment-icon {
      background: linear-gradient(135deg, #67C23A, #38ef7d);
    }
    
    .material-icon {
      background: linear-gradient(135deg, #E6A23C, #f093fb);
    }
    
    .alert-icon {
      background: linear-gradient(135deg, #F56C6C, #fa709a);
    }
    
    .stats-info {
      .stats-value {
        margin: 0;
        font-size: 32px;
        font-weight: bold;
        color: #fff;
      }
      
      .stats-label {
        margin: 5px 0 0;
        font-size: 14px;
        color: #bfcbd9;
      }
    }
  }
  
  .chart-card {
    background: rgba(48, 65, 86, 0.8);
    border-radius: 8px;
    padding: 20px;
    border: 1px solid rgba(64, 158, 255, 0.3);
    height: 350px;
    
    .chart-title {
      margin: 0 0 15px;
      font-size: 18px;
      color: #fff;
      border-left: 3px solid #409EFF;
      padding-left: 10px;
    }
    
    .chart-container {
      height: calc(100% - 50px);
      width: 100%;
    }
    
    .announcement-table {
      background: transparent;
      
      ::v-deep .el-table {
        background: transparent;
        
        th {
          background: rgba(64, 158, 255, 0.2) !important;
          color: #fff;
          border-bottom: 1px solid rgba(64, 158, 255, 0.3);
        }
        
        td {
          background: transparent !important;
          color: #bfcbd9;
          border-bottom: 1px solid rgba(64, 158, 255, 0.2);
        }
        
        tr:hover > td {
          background: rgba(64, 158, 255, 0.1) !important;
        }
      }
    }
  }
}
</style>