<template>
  <div class="booking-container">
    <el-card>
      <div slot="header">
        <span>设备预约</span>
      </div>
      <el-table :data="bookingList" border stripe>
        <el-table-column prop="equipmentName" label="设备名称" width="200"></el-table-column>
        <el-table-column prop="userName" label="预约人" width="120"></el-table-column>
        <el-table-column prop="purpose" label="使用目的" width="200"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180"></el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button type="text" size="small" v-if="scope.row.status === 'pending'">批准</el-button>
            <el-button type="text" size="small" v-if="scope.row.status === 'pending'" class="el-button--text-danger">拒绝</el-button>
            <el-button type="text" size="small" v-if="scope.row.status === 'pending'">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'EquipmentBooking',
  data() {
    return {
      bookingList: [
        { equipmentName: '高效液相色谱仪', userName: '李研究员', purpose: '样品分析测试', startTime: '2024-01-15 09:00:00', endTime: '2024-01-15 12:00:00', status: 'pending' },
        { equipmentName: '气相色谱仪', userName: '张管理员', purpose: '设备校准', startTime: '2024-01-16 14:00:00', endTime: '2024-01-16 17:00:00', status: 'approved' }
      ]
    }
  },
  methods: {
    getStatusType(status) {
      const typeMap = {
        pending: 'warning',
        approved: 'success',
        rejected: 'danger',
        cancelled: 'info'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        pending: '待审核',
        approved: '已批准',
        rejected: '已拒绝',
        cancelled: '已取消'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style lang="scss" scoped>
.booking-container {
  .el-button--text-danger {
    color: #f56c6c !important;
    
    &:hover {
      color: #f78989 !important;
    }
  }
}
</style>