<template>
  <div class="stats-container">
    <el-card>
      <div slot="header">
        <span>耗材统计</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="12">
          <div ref="materialChart" class="chart-container"></div>
        </el-col>
        <el-col :span="12">
          <div ref="stockChart" class="chart-container"></div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'StatsMaterial',
  mounted() {
    this.initCharts()
  },
  methods: {
    initCharts() {
      this.initMaterialChart()
      this.initStockChart()
    },
    initMaterialChart() {
      const chart = echarts.init(this.$refs.materialChart)
      const option = {
        title: {
          text: '材料类型分布',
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
            name: '材料类型',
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
              { value: 35, name: '有机溶剂' },
              { value: 25, name: '缓冲试剂' },
              { value: 20, name: '实验耗材' },
              { value: 15, name: '防护用品' },
              { value: 5, name: '化学试剂' }
            ]
          }
        ]
      }
      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    },
    initStockChart() {
      const chart = echarts.init(this.$refs.stockChart)
      const option = {
        title: {
          text: '库存数量统计',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'category',
          data: ['乙醇', '甲醇', '乙腈', '缓冲液', '手套', '枪头', '离心管']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '当前库存',
            type: 'bar',
            data: [50, 15, 8, 25, 30, 12, 20],
            itemStyle: {
              color: function(params) {
                const colorList = ['#67C23A', '#E6A23C', '#F56C6C', '#67C23A', '#67C23A', '#E6A23C', '#67C23A']
                return colorList[params.dataIndex]
              }
            }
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