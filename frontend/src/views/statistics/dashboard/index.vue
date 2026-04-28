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
            <p class="stats-value" :class="{ 'count-up': countUp.project }">{{ stats.projectCount }}</p>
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
            <p class="stats-value" :class="{ 'count-up': countUp.equipment }">{{ stats.equipmentCount }}</p>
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
            <p class="stats-value" :class="{ 'count-up': countUp.material }">{{ stats.materialCount }}</p>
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
            <p class="stats-value" :class="{ 'count-up': countUp.alert }">{{ stats.lowStockCount }}</p>
            <p class="stats-label">库存预警</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="chart-card">
          <h3 class="chart-title">
            <span class="title-dot"></span>设备使用情况
          </h3>
          <div ref="equipmentChart" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h3 class="chart-title">
            <span class="title-dot"></span>材料库存分布
          </h3>
          <div ref="materialChart" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <div class="chart-card">
          <h3 class="chart-title">
            <span class="title-dot"></span>设备类型分布
          </h3>
          <div ref="typeChart" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h3 class="chart-title">
            <span class="title-dot"></span>最新公告
          </h3>
          <div class="announcement-list">
            <div v-for="(item, index) in announcements" :key="index" class="announcement-item">
              <div class="announcement-index" :class="{ 'first': index === 0, 'second': index === 1, 'third': index === 2 }">
                {{ index + 1 }}
              </div>
              <div class="announcement-content">
                <p class="announcement-title" :title="item.title">{{ item.title }}</p>
                <p class="announcement-time">{{ formatDate(item.publishTime) }}</p>
              </div>
            </div>
            <el-empty v-if="announcements.length === 0" description="暂无公告"></el-empty>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h3 class="chart-title">
            <span class="title-dot"></span>故障设备预警
          </h3>
          <div class="fault-list">
            <div v-for="(item, index) in faultList" :key="index" class="fault-item">
              <div class="fault-icon">
                <i class="el-icon-warning"></i>
              </div>
              <div class="fault-content">
                <p class="fault-name">{{ item.equipmentName }}</p>
                <p class="fault-desc" :title="item.faultDescription">{{ item.faultDescription }}</p>
              </div>
              <el-tag size="mini" type="danger">待处理</el-tag>
            </div>
            <el-empty v-if="faultList.length === 0" description="暂无故障设备"></el-empty>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'StatsDashboard',
  data() {
    return {
      currentTime: '',
      timer: null,
      refreshTimer: null,
      countUp: {
        project: false,
        equipment: false,
        material: false,
        alert: false
      },
      stats: {
        projectCount: 0,
        equipmentCount: 0,
        materialCount: 0,
        lowStockCount: 0
      },
      equipmentList: [],
      materialList: [],
      announcements: [],
      faultList: [],
      equipmentChart: null,
      materialChart: null,
      typeChart: null
    }
  },
  mounted() {
    this.updateTime()
    this.timer = setInterval(() => {
      this.updateTime()
    }, 1000)
    
    this.refreshTimer = setInterval(() => {
      this.fetchData()
    }, 30000)
    
    this.fetchData()
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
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
    fetchData() {
      Promise.all([
        request.get('/api/equipment/statistics'),
        request.get('/api/material/statistics'),
        request.get('/api/material/low-stock'),
        request.get('/api/announcement/list', { params: { pageSize: 5 } }),
        request.get('/api/equipment/fault/list', { params: { status: 'pending' } })
      ]).then(([equipmentRes, materialRes, lowStockRes, announcementRes, faultRes]) => {
        this.equipmentList = equipmentRes.data || []
        this.materialList = materialRes.data || []
        this.stats.equipmentCount = this.equipmentList.length
        this.stats.materialCount = this.materialList.length
        this.stats.lowStockCount = (lowStockRes.data || []).length
        
        this.announcements = (announcementRes.data && announcementRes.data.records) || []
        this.faultList = (faultRes.data || []).slice(0, 5)
        
        this.animateCountUp()
        
        this.$nextTick(() => {
          this.initCharts()
        })
      }).catch(() => {})
    },
    animateCountUp() {
      Object.keys(this.countUp).forEach(key => {
        this.countUp[key] = true
      })
      setTimeout(() => {
        Object.keys(this.countUp).forEach(key => {
          this.countUp[key] = false
        })
      }, 1000)
    },
    initCharts() {
      this.initEquipmentChart()
      this.initMaterialChart()
      this.initTypeChart()
    },
    initEquipmentChart() {
      if (this.equipmentChart) {
        this.equipmentChart.dispose()
      }
      this.equipmentChart = echarts.init(this.$refs.equipmentChart)
      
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
      
      const data = Object.entries(statusCount).map(([status, value]) => {
        const statusInfo = statusMap[status] || {}
        const color = statusInfo.color || '#409EFF'
        return {
          name: statusInfo.name || status,
          value,
          itemStyle: { 
            color: new echarts.graphic.RadialGradient(0.5, 0.5, 1, [
              { offset: 0, color: this.lightenColor(color, 20) },
              { offset: 1, color: color }
            ])
          }
        }
      })
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)',
          backgroundColor: 'rgba(12, 25, 41, 0.9)',
          borderColor: 'rgba(64, 158, 255, 0.3)',
          textStyle: { color: '#fff' }
        },
        legend: {
          orient: 'vertical',
          right: '5%',
          top: 'center',
          textStyle: { color: '#bfcbd9', fontSize: 12 },
          itemWidth: 12,
          itemHeight: 12
        },
        series: [
          {
            name: '设备状态',
            type: 'pie',
            radius: ['45%', '75%'],
            center: ['35%', '50%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 8,
              borderColor: 'rgba(12, 25, 41, 0.8)',
              borderWidth: 3
            },
            label: {
              show: false
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '18',
                fontWeight: 'bold',
                color: '#fff'
              },
              itemStyle: {
                shadowBlur: 20,
                shadowColor: 'rgba(64, 158, 255, 0.5)'
              }
            },
            data: data.length ? data : [
              { name: '无数据', value: 1, itemStyle: { color: '#304156' } }
            ]
          }
        ]
      }
      this.equipmentChart.setOption(option)
      window.addEventListener('resize', () => this.equipmentChart.resize())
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
      
      const types = Object.entries(typeMap).sort((a, b) => b[1] - a[1]).slice(0, 6)
      
      const colorList = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#667eea']
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          backgroundColor: 'rgba(12, 25, 41, 0.9)',
          borderColor: 'rgba(64, 158, 255, 0.3)',
          textStyle: { color: '#fff' }
        },
        xAxis: {
          type: 'category',
          data: types.map(item => item[0]),
          axisLine: { lineStyle: { color: '#304156' } },
          axisLabel: { color: '#bfcbd9', fontSize: 11, rotate: 15 }
        },
        yAxis: {
          type: 'value',
          axisLine: { show: false },
          axisLabel: { color: '#bfcbd9', fontSize: 11 },
          splitLine: { lineStyle: { color: 'rgba(48, 65, 86, 0.5)' } }
        },
        series: [
          {
            name: '种类数量',
            type: 'bar',
            data: types.map((item, index) => ({
              value: item[1],
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: this.lightenColor(colorList[index % colorList.length], 20) },
                  { offset: 1, color: colorList[index % colorList.length] }
                ]),
                borderRadius: [4, 4, 0, 0]
              }
            })),
            barWidth: '40%'
          }
        ]
      }
      this.materialChart.setOption(option)
      window.addEventListener('resize', () => this.materialChart.resize())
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
          formatter: '{a} <br/>{b}: {c} ({d}%)',
          backgroundColor: 'rgba(12, 25, 41, 0.9)',
          borderColor: 'rgba(64, 158, 255, 0.3)',
          textStyle: { color: '#fff' }
        },
        legend: {
          bottom: '0%',
          left: 'center',
          textStyle: { color: '#bfcbd9', fontSize: 10 },
          itemWidth: 10,
          itemHeight: 10
        },
        series: [
          {
            name: '设备类型',
            type: 'pie',
            radius: ['35%', '65%'],
            center: ['50%', '40%'],
            avoidLabelOverlap: true,
            itemStyle: {
              borderRadius: 6,
              borderColor: 'rgba(12, 25, 41, 0.8)',
              borderWidth: 2
            },
            label: {
              show: true,
              position: 'outside',
              color: '#bfcbd9',
              fontSize: 11,
              formatter: '{b}\n{c}台'
            },
            labelLine: {
              lineStyle: { color: 'rgba(64, 158, 255, 0.5)' }
            },
            emphasis: {
              itemStyle: {
                shadowBlur: 15,
                shadowColor: 'rgba(64, 158, 255, 0.4)'
              }
            },
            data: data.length ? data : [
              { name: '无数据', value: 1, itemStyle: { color: '#304156' } }
            ]
          }
        ]
      }
      this.typeChart.setOption(option)
      window.addEventListener('resize', () => this.typeChart.resize())
    },
    lightenColor(color, percent) {
      const num = parseInt(color.replace('#', ''), 16)
      const amt = Math.round(2.55 * percent)
      const R = (num >> 16) + amt
      const G = (num >> 8 & 0x00FF) + amt
      const B = (num & 0x0000FF) + amt
      return '#' + (
        0x1000000 +
        (R < 255 ? R < 1 ? 0 : R : 255) * 0x10000 +
        (G < 255 ? G < 1 ? 0 : G : 255) * 0x100 +
        (B < 255 ? B < 1 ? 0 : B : 255)
      ).toString(16).slice(1)
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString('zh-CN', {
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
.dashboard-container {
  background: linear-gradient(135deg, #0c1929 0%, #1a2a3a 50%, #0c1929 100%);
  min-height: 100vh;
  padding: 15px 20px;
  color: #fff;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: 
      radial-gradient(circle at 20% 80%, rgba(64, 158, 255, 0.05) 0%, transparent 50%),
      radial-gradient(circle at 80% 20%, rgba(103, 194, 58, 0.05) 0%, transparent 50%);
    pointer-events: none;
  }
  
  .dashboard-header {
    text-align: center;
    margin-bottom: 15px;
    position: relative;
    
    &::before, &::after {
      content: '';
      position: absolute;
      top: 50%;
      width: 30%;
      height: 1px;
      background: linear-gradient(90deg, transparent, rgba(64, 158, 255, 0.5), transparent);
    }
    
    &::before {
      left: 0;
    }
    
    &::after {
      right: 0;
    }
    
    h1 {
      margin: 0;
      font-size: 36px;
      font-weight: bold;
      text-shadow: 0 0 20px rgba(64, 158, 255, 0.5);
      letter-spacing: 8px;
      background: linear-gradient(90deg, #409EFF, #67C23A, #409EFF);
      background-size: 200% auto;
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      animation: gradientFlow 3s ease infinite;
    }
    
    @keyframes gradientFlow {
      0% { background-position: 0% center; }
      50% { background-position: 100% center; }
      100% { background-position: 0% center; }
    }
    
    .time {
      margin: 8px 0 0;
      font-size: 16px;
      color: #409EFF;
      font-weight: 500;
      text-shadow: 0 0 10px rgba(64, 158, 255, 0.3);
    }
  }
  
  .stats-row {
    margin-bottom: 15px;
  }
  
  .stats-card {
    background: linear-gradient(135deg, rgba(48, 65, 86, 0.9) 0%, rgba(48, 65, 86, 0.6) 100%);
    border-radius: 10px;
    padding: 18px 20px;
    display: flex;
    align-items: center;
    border: 1px solid rgba(64, 158, 255, 0.2);
    position: relative;
    overflow: hidden;
    transition: all 0.3s ease;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: -100%;
      width: 100%;
      height: 100%;
      background: linear-gradient(90deg, transparent, rgba(64, 158, 255, 0.1), transparent);
      transition: left 0.5s ease;
    }
    
    &:hover::before {
      left: 100%;
    }
    
    &:hover {
      border-color: rgba(64, 158, 255, 0.5);
      transform: translateY(-2px);
      box-shadow: 0 5px 20px rgba(0, 0, 0, 0.3);
    }
    
    .stats-icon {
      width: 55px;
      height: 55px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 15px;
      position: relative;
      
      &::after {
        content: '';
        position: absolute;
        inset: 2px;
        border-radius: 8px;
        background: rgba(0, 0, 0, 0.2);
        z-index: 1;
      }
      
      i {
        font-size: 26px;
        color: #fff;
        z-index: 2;
        position: relative;
      }
    }
    
    .project-icon {
      background: linear-gradient(135deg, #409EFF, #667eea);
      box-shadow: 0 4px 15px rgba(64, 158, 255, 0.4);
    }
    
    .equipment-icon {
      background: linear-gradient(135deg, #67C23A, #38ef7d);
      box-shadow: 0 4px 15px rgba(103, 194, 58, 0.4);
    }
    
    .material-icon {
      background: linear-gradient(135deg, #E6A23C, #f093fb);
      box-shadow: 0 4px 15px rgba(230, 162, 60, 0.4);
    }
    
    .alert-icon {
      background: linear-gradient(135deg, #F56C6C, #fa709a);
      box-shadow: 0 4px 15px rgba(245, 108, 108, 0.4);
      
      &::before {
        content: '';
        position: absolute;
        inset: -2px;
        border-radius: 12px;
        background: linear-gradient(135deg, #F56C6C, #fa709a);
        animation: pulse 2s ease-in-out infinite;
        z-index: 0;
      }
      
      @keyframes pulse {
        0%, 100% { opacity: 1; transform: scale(1); }
        50% { opacity: 0.5; transform: scale(1.1); }
      }
    }
    
    .stats-info {
      .stats-value {
        margin: 0;
        font-size: 30px;
        font-weight: bold;
        color: #fff;
        font-family: 'Arial', sans-serif;
        text-shadow: 0 0 10px rgba(255, 255, 255, 0.3);
        
        &.count-up {
          animation: countUp 1s ease;
        }
        
        @keyframes countUp {
          0% { transform: scale(0.5); opacity: 0.5; }
          50% { transform: scale(1.1); }
          100% { transform: scale(1); opacity: 1; }
        }
      }
      
      .stats-label {
        margin: 3px 0 0;
        font-size: 13px;
        color: #909399;
        letter-spacing: 1px;
      }
    }
  }
  
  .chart-card {
    background: linear-gradient(135deg, rgba(48, 65, 86, 0.9) 0%, rgba(48, 65, 86, 0.6) 100%);
    border-radius: 10px;
    padding: 15px;
    border: 1px solid rgba(64, 158, 255, 0.2);
    height: 280px;
    position: relative;
    overflow: hidden;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3px;
      background: linear-gradient(90deg, #409EFF, #67C23A, #E6A23C, #F56C6C);
    }
    
    &:hover {
      border-color: rgba(64, 158, 255, 0.5);
    }
    
    .chart-title {
      margin: 0 0 10px;
      font-size: 16px;
      color: #fff;
      padding-left: 15px;
      position: relative;
      display: flex;
      align-items: center;
      font-weight: 600;
      
      .title-dot {
        position: absolute;
        left: 0;
        width: 4px;
        height: 16px;
        background: linear-gradient(180deg, #409EFF, #67C23A);
        border-radius: 2px;
      }
    }
    
    .chart-container {
      height: calc(100% - 35px);
      width: 100%;
    }
    
    .announcement-list {
      height: calc(100% - 35px);
      overflow-y: auto;
      padding-right: 5px;
      
      &::-webkit-scrollbar {
        width: 4px;
      }
      
      &::-webkit-scrollbar-track {
        background: rgba(48, 65, 86, 0.5);
        border-radius: 2px;
      }
      
      &::-webkit-scrollbar-thumb {
        background: rgba(64, 158, 255, 0.3);
        border-radius: 2px;
        
        &:hover {
          background: rgba(64, 158, 255, 0.5);
        }
      }
      
      .announcement-item {
        display: flex;
        align-items: flex-start;
        padding: 10px 0;
        border-bottom: 1px solid rgba(64, 158, 255, 0.1);
        transition: all 0.3s ease;
        
        &:last-child {
          border-bottom: none;
        }
        
        &:hover {
          background: rgba(64, 158, 255, 0.05);
          padding-left: 5px;
        }
        
        .announcement-index {
          width: 22px;
          height: 22px;
          border-radius: 4px;
          background: rgba(64, 158, 255, 0.2);
          color: #409EFF;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          font-weight: bold;
          margin-right: 10px;
          flex-shrink: 0;
          
          &.first {
            background: linear-gradient(135deg, #F56C6C, #fa709a);
            color: #fff;
            box-shadow: 0 2px 8px rgba(245, 108, 108, 0.4);
          }
          
          &.second {
            background: linear-gradient(135deg, #E6A23C, #f093fb);
            color: #fff;
            box-shadow: 0 2px 8px rgba(230, 162, 60, 0.4);
          }
          
          &.third {
            background: linear-gradient(135deg, #409EFF, #667eea);
            color: #fff;
            box-shadow: 0 2px 8px rgba(64, 158, 255, 0.4);
          }
        }
        
        .announcement-content {
          flex: 1;
          min-width: 0;
          
          .announcement-title {
            margin: 0;
            font-size: 13px;
            color: #bfcbd9;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            transition: color 0.3s ease;
          }
          
          .announcement-time {
            margin: 3px 0 0;
            font-size: 11px;
            color: #606266;
          }
        }
      }
    }
    
    .fault-list {
      height: calc(100% - 35px);
      overflow-y: auto;
      padding-right: 5px;
      
      &::-webkit-scrollbar {
        width: 4px;
      }
      
      &::-webkit-scrollbar-track {
        background: rgba(48, 65, 86, 0.5);
        border-radius: 2px;
      }
      
      &::-webkit-scrollbar-thumb {
        background: rgba(245, 108, 108, 0.3);
        border-radius: 2px;
      }
      
      .fault-item {
        display: flex;
        align-items: center;
        padding: 10px 0;
        border-bottom: 1px solid rgba(245, 108, 108, 0.1);
        transition: all 0.3s ease;
        
        &:last-child {
          border-bottom: none;
        }
        
        &:hover {
          background: rgba(245, 108, 108, 0.05);
        }
        
        .fault-icon {
          width: 30px;
          height: 30px;
          border-radius: 50%;
          background: rgba(245, 108, 108, 0.2);
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 10px;
          flex-shrink: 0;
          animation: blink 1.5s ease-in-out infinite;
          
          @keyframes blink {
            0%, 100% { opacity: 1; }
            50% { opacity: 0.5; }
          }
          
          i {
            font-size: 16px;
            color: #F56C6C;
          }
        }
        
        .fault-content {
          flex: 1;
          min-width: 0;
          
          .fault-name {
            margin: 0;
            font-size: 13px;
            color: #F56C6C;
            font-weight: 600;
          }
          
          .fault-desc {
            margin: 3px 0 0;
            font-size: 11px;
            color: #909399;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }
        }
      }
    }
  }
}
</style>
