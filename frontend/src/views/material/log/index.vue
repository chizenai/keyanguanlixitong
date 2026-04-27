<template>
  <div class="log-container">
    <el-card>
      <div slot="header">
        <span>出入库记录</span>
      </div>
      <el-table :data="logList" border stripe>
        <el-table-column prop="materialName" label="材料名称" width="200"></el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.operationType === 'in' ? 'success' : 'danger'">
              {{ scope.row.operationType === 'in' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80"></el-table-column>
        <el-table-column prop="beforeQuantity" label="操作前" width="80"></el-table-column>
        <el-table-column prop="afterQuantity" label="操作后" width="80"></el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="100"></el-table-column>
        <el-table-column prop="operationTime" label="操作时间" width="180"></el-table-column>
        <el-table-column prop="purpose" label="用途/供应商" width="200"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'MaterialLog',
  data() {
    return {
      logList: [
        { materialName: '乙醇', operationType: 'in', quantity: 10, beforeQuantity: 40, afterQuantity: 50, operatorName: '张管理员', operationTime: '2024-01-15 10:00:00', purpose: '供应商A' },
        { materialName: '甲醇', operationType: 'out', quantity: 5, beforeQuantity: 20, afterQuantity: 15, operatorName: '李研究员', operationTime: '2024-01-15 14:30:00', purpose: '样品分析' },
        { materialName: '乙腈', operationType: 'out', quantity: 2, beforeQuantity: 10, afterQuantity: 8, operatorName: '李研究员', operationTime: '2024-01-16 09:00:00', purpose: 'HPLC分析' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.log-container {
}
</style>