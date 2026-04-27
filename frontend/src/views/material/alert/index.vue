<template>
  <div class="alert-container">
    <el-card>
      <div slot="header">
        <span>库存提醒</span>
      </div>
      <el-table :data="alertList" border stripe>
        <el-table-column prop="materialName" label="材料名称" width="200"></el-table-column>
        <el-table-column prop="alertType" label="提醒类型" width="150">
          <template slot-scope="scope">
            <el-tag :type="getAlertType(scope.row.alertType)">
              {{ getAlertText(scope.row.alertType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alertMessage" label="提醒消息" width="300"></el-table-column>
        <el-table-column prop="alertTime" label="提醒时间" width="180"></el-table-column>
        <el-table-column prop="isRead" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.isRead === 1 ? 'info' : 'warning'">
              {{ scope.row.isRead === 1 ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small" v-if="scope.row.isRead !== 1">标记已读</el-button>
            <el-button type="text" size="small">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'MaterialAlert',
  data() {
    return {
      alertList: [
        { materialName: '乙腈', alertType: 'low_stock', alertMessage: '库存不足，当前库存：8瓶，最低库存：10瓶', alertTime: '2024-01-16 10:00:00', isRead: 0 },
        { materialName: '甲醇', alertType: 'low_stock', alertMessage: '库存不足，当前库存：15瓶，最低库存：10瓶', alertTime: '2024-01-15 09:00:00', isRead: 1 },
        { materialName: '浓硫酸', alertType: 'hazardous', alertMessage: '危化品出库提醒，请加强管控', alertTime: '2024-01-14 15:00:00', isRead: 0 }
      ]
    }
  },
  methods: {
    getAlertType(type) {
      const typeMap = {
        low_stock: 'warning',
        hazardous: 'danger'
      }
      return typeMap[type] || 'info'
    },
    getAlertText(type) {
      const textMap = {
        low_stock: '库存不足',
        hazardous: '危化品提醒'
      }
      return textMap[type] || type
    }
  }
}
</script>

<style lang="scss" scoped>
.alert-container {
}
</style>