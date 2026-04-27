<template>
  <div class="repair-container">
    <el-card>
      <div slot="header">
        <span>设备维修</span>
      </div>
      <el-table :data="repairList" border stripe>
        <el-table-column prop="equipmentName" label="设备名称" width="200"></el-table-column>
        <el-table-column prop="reporterName" label="报修人" width="120"></el-table-column>
        <el-table-column prop="faultDescription" label="故障描述" width="300"></el-table-column>
        <el-table-column prop="reportTime" label="报修时间" width="180"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small">处理</el-button>
            <el-button type="text" size="small">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'EquipmentRepair',
  data() {
    return {
      repairList: [
        { equipmentName: '高效液相色谱仪', reporterName: '李研究员', faultDescription: '泵压力不稳定', reportTime: '2024-01-15 10:30:00', status: 'pending' },
        { equipmentName: '紫外可见分光光度计', reporterName: '张管理员', faultDescription: '波长校准失败', reportTime: '2024-01-14 14:00:00', status: 'processing' }
      ]
    }
  },
  methods: {
    getStatusType(status) {
      const typeMap = {
        pending: 'warning',
        processing: 'primary',
        repaired: 'success',
        cannot_repair: 'danger'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        pending: '待处理',
        processing: '处理中',
        repaired: '已修复',
        cannot_repair: '无法修复'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style lang="scss" scoped>
.repair-container {
}
</style>