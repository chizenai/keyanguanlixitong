<template>
  <div class="stats-container">
    <el-card>
      <div slot="header">
        <span>耗材统计</span>
        <el-button type="primary" size="small" style="float: right" @click="refreshData">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>

      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <div class="stats-card">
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
          <div class="stats-card">
            <div class="stats-icon" style="background: linear-gradient(135deg, #E6A23C, #f093fb)">
              <i class="el-icon-warning"></i>
            </div>
            <div class="stats-info">
              <p class="stats-value">{{ stats.lowStockCount }}</p>
              <p class="stats-label">库存不足</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stats-card">
            <div class="stats-icon" style="background: linear-gradient(135deg, #F56C6C, #fa709a)">
              <i class="el-icon-danger"></i>
            </div>
            <div class="stats-info">
              <p class="stats-value">{{ stats.hazardousCount }}</p>
              <p class="stats-label">危化品</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stats-card">
            <div class="stats-icon" style="background: linear-gradient(135deg, #67C23A, #38ef7d)">
              <i class="el-icon-s-data"></i>
            </div>
            <div class="stats-info">
              <p class="stats-value">{{ stats.totalStock }}</p>
              <p class="stats-label">总库存量</p>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-card">
            <h3 class="chart-title">材料类型分布</h3>
            <div ref="materialChart" class="chart-container"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <h3 class="chart-title">库存数量统计（Top 10）</h3>
            <div ref="stockChart" class="chart-container"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="24">
          <div class="chart-card">
            <h3 class="chart-title">库存不足预警</h3>
            <el-table :data="lowStockList" border stripe v-loading="loading">
              <el-table-column prop="materialName" label="材料名称" width="200"></el-table-column>
              <el-table-column prop="materialCode" label="材料编号" width="150"></el-table-column>
              <el-table-column prop="materialType" label="材料类型" width="120"></el-table-column>
              <el-table-column prop="specification" label="规格" width="150"></el-table-column>
              <el-table-column prop="stockQuantity" label="当前库存" width="100">
                <template slot-scope="scope">
                  <span class="low-stock">{{ scope.row.stockQuantity }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="minStock" label="最低库存" width="100"></el-table-column>
              <el-table-column prop="isHazardous" label="危化品" width="80">
                <template slot-scope="scope">
                  <el-tag v-if="scope.row.isHazardous === 1" type="danger">是</el-tag>
                  <el-tag v-else type="success">否</el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="lowStockList.length === 0 && !loading" description="暂无库存不足的材料"></el-empty>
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
  name: 'StatsMaterial',
  data() {
    return {
      loading: false,
      stats: {
        materialCount: 0,
        lowStockCount: 0,
        hazardousCount: 0,
        totalStock: 0
      },
      materialList: [],
      lowStockList: [],
      materialChart: null,
      stockChart: null
    }
  },
  created() {
    this.getStatistics()
  },
  methods: {
    getStatistics() {
      this.loading = true
      Promise.all([
        request.get('/api/material/statistics'),
        request.get('/api/material/low-stock'),
        request.get('/api/material/hazardous')
      ]).then(([materialRes, lowStockRes, hazardousRes]) => {
        this.materialList = materialRes.data
        this.lowStockList = lowStockRes.data
        
        this.stats.materialCount = this.materialList.length
        this.stats.lowStockCount = this.lowStockList.length
        this.stats.hazardousCount = hazardousRes.data.length
        this.stats.totalStock = this.materialList.reduce((sum, item) => sum + (item.stockQuantity || 0), 0)
        
        this.$nextTick(() => {
          this.initMaterialChart()
          this.initStockChart()
        })
        
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    refreshData() {
      this.getStatistics()
      this.$message.success('已刷新')
    },
    initMaterialChart() {
      if (this.materialChart) {
        this.materialChart.dispose()
      }
      this.materialChart = echarts.init(this.$refs.materialChart)
      
      const typeMap = {}
      this.materialList.forEach(item => {
        const type = item.materialType || '其他'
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
            data: data
          }
        ]
      }
      this.materialChart.setOption(option)
      window.addEventListener('resize', () => this.materialChart.resize())
    },
    initStockChart() {
      if (this.stockChart) {
        this.stockChart.dispose()
      }
      this.stockChart = echarts.init(this.$refs.stockChart)
      
      const sortedList = [...this.materialList].sort((a, b) => b.stockQuantity - a.stockQuantity).slice(0, 10)
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'category',
          data: sortedList.map(item => item.materialName),
          axisLabel: {
            rotate: 30
          }
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '当前库存',
            type: 'bar',
            data: sortedList.map(item => ({
              value: item.stockQuantity,
              itemStyle: {
                color: item.stockQuantity <= item.minStock ? '#F56C6C' : '#67C23A'
              }
            })),
            barWidth: '50%'
          }
        ]
      }
      this.stockChart.setOption(option)
      window.addEventListener('resize', () => this.stockChart.resize())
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
  
  .low-stock {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>
