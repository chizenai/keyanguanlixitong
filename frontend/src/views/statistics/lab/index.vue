<template>
  <div class="stats-container">
    <el-card>
      <div slot="header">
        <span>实验室统计</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="12">
          <div ref="projectChart" class="chart-container"></div>
        </el-col>
        <el-col :span="12">
          <div ref="equipmentChart" class="chart-container"></div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'StatsLab',
  mounted() {
    this.initCharts()
  },
  methods: {
    initCharts() {
      this.initProjectChart()
      this.initEquipmentChart()
    },
    initProjectChart() {
      const chart = echarts.init(this.$refs.projectChart)
      const option = {
        title: {
          text: '项目状态统计',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['进行中', '已完成', '规划中'],
          bottom: 10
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
        title: {
          text: '设备使用情况',
          left: 'center'
        },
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
    }
  }
}
</script>

<style lang="scss" scoped>
.stats-container {
  .chart-container {
    height: 400px;
    width: 100%;
  }
}
</style>