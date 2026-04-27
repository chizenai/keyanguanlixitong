<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stats-card card-blue">
          <div class="stats-icon">
            <i class="el-icon-document"></i>
          </div>
          <div class="stats-info">
            <p class="stats-value">{{ stats.projectCount }}</p>
            <p class="stats-label">项目总数</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card card-green">
          <div class="stats-icon">
            <i class="el-icon-cpu"></i>
          </div>
          <div class="stats-info">
            <p class="stats-value">{{ stats.equipmentCount }}</p>
            <p class="stats-label">设备总数</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card card-orange">
          <div class="stats-icon">
            <i class="el-icon-goods"></i>
          </div>
          <div class="stats-info">
            <p class="stats-value">{{ stats.materialCount }}</p>
            <p class="stats-label">材料种类</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stats-card card-red">
          <div class="stats-icon">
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
        <el-card class="chart-card">
          <div slot="header">
            <span>项目进度统计</span>
          </div>
          <div ref="projectChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <div slot="header">
            <span>设备使用情况</span>
          </div>
          <div ref="equipmentChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <div slot="header">
            <span>材料库存分布</span>
          </div>
          <div ref="materialChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <div slot="header">
            <span>最新公告</span>
          </div>
          <el-table :data="announcements" style="width: 100%">
            <el-table-column prop="title" label="标题" :show-overflow-tooltip="true"></el-table-column>
            <el-table-column prop="publishTime" label="发布时间" width="180">
              <template slot-scope="scope">
                {{ formatDate(scope.row.publishTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import request from '@/utils/request'
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  data() {
    return {
      stats: {
        projectCount: 0,
        equipmentCount: 0,
        materialCount: 0,
        lowStockCount: 0
      },
      announcements: [
        { title: '关于实验室安全检查的通知', publishTime: '2024-01-15 10:00:00' },
        { title: '新设备培训通知', publishTime: '2024-01-14 09:00:00' },
        { title: '假期实验室安排', publishTime: '2024-01-10 14:00:00' }
      ]
    }
  },
  mounted() {
    this.initCharts()
    this.loadStats()
  },
  methods: {
    loadStats() {
      this.stats = {
        projectCount: 15,
        equipmentCount: 25,
        materialCount: 80,
        lowStockCount: 5
      }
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
          data: ['进行中', '已完成', '规划中']
        },
        xAxis: {
          type: 'category',
          data: ['1月', '2月', '3月', '4月', '5月', '6月']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '进行中',
            type: 'line',
            smooth: true,
            data: [8, 10, 12, 10, 8, 10],
            itemStyle: { color: '#409EFF' }
          },
          {
            name: '已完成',
            type: 'line',
            smooth: true,
            data: [2, 3, 5, 7, 10, 12],
            itemStyle: { color: '#67C23A' }
          },
          {
            name: '规划中',
            type: 'line',
            smooth: true,
            data: [5, 4, 3, 4, 5, 4],
            itemStyle: { color: '#E6A23C' }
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
            labelLine: {
              show: false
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
          axisLabel: {
            interval: 0,
            rotate: 0
          }
        },
        yAxis: {
          type: 'value'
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
            }
          }
        ]
      }
      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stats-row {
    margin-bottom: 20px;
  }

  .stats-card {
    display: flex;
    align-items: center;
    padding: 20px;
    border-radius: 8px;
    color: #fff;

    .stats-icon {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.2);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20px;

      i {
        font-size: 28px;
      }
    }

    .stats-info {
      .stats-value {
        font-size: 32px;
        font-weight: bold;
        margin: 0;
      }

      .stats-label {
        font-size: 14px;
        margin: 5px 0 0;
        opacity: 0.9;
      }
    }
  }

  .card-blue {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  .card-green {
    background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  }

  .card-orange {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  }

  .card-red {
    background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  }

  .chart-card {
    margin-bottom: 20px;
  }

  .chart-container {
    height: 300px;
    width: 100%;
  }
}
</style>