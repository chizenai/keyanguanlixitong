<template>
  <div class="equipment-container">
    <el-card>
      <div slot="header">
        <span>设备列表</span>
        <el-button type="primary" size="small" style="float: right">
          <i class="el-icon-plus"></i> 新增设备
        </el-button>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="设备名称">
            <el-input placeholder="请输入设备名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select placeholder="请选择状态" clearable>
              <el-option label="可用" value="available"></el-option>
              <el-option label="使用中" value="in_use"></el-option>
              <el-option label="维修中" value="maintenance"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary">查询</el-button>
            <el-button>重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="equipmentList" border stripe>
        <el-table-column prop="equipmentName" label="设备名称" width="200"></el-table-column>
        <el-table-column prop="equipmentCode" label="设备编号" width="150"></el-table-column>
        <el-table-column prop="equipmentType" label="设备类型" width="120"></el-table-column>
        <el-table-column prop="model" label="型号" width="150"></el-table-column>
        <el-table-column prop="location" label="存放位置" width="150"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button type="text" size="small">编辑</el-button>
            <el-button type="text" size="small">预约</el-button>
            <el-button type="text" size="small" class="el-button--text-danger">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          layout="total, sizes, prev, pager, next, jumper"
          :total="100"
        >
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'EquipmentList',
  data() {
    return {
      equipmentList: [
        { equipmentName: '高效液相色谱仪', equipmentCode: 'EQP-2024-001', equipmentType: '分析仪器', model: 'Agilent 1260', location: '分析室A-01', status: 'available' },
        { equipmentName: '气相色谱仪', equipmentCode: 'EQP-2024-002', equipmentType: '分析仪器', model: 'Shimadzu GC-2010', location: '分析室A-02', status: 'available' },
        { equipmentName: '紫外可见分光光度计', equipmentCode: 'EQP-2024-003', equipmentType: '分析仪器', model: 'PerkinElmer Lambda 365', location: '分析室B-01', status: 'available' },
        { equipmentName: '电子天平', equipmentCode: 'EQP-2024-004', equipmentType: '称量仪器', model: 'Mettler Toledo ME204E', location: '称量室-01', status: 'in_use' }
      ]
    }
  },
  methods: {
    getStatusType(status) {
      const typeMap = {
        available: 'success',
        in_use: 'primary',
        maintenance: 'warning',
        scrapped: 'danger'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        available: '可用',
        in_use: '使用中',
        maintenance: '维修中',
        scrapped: '已报废'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style lang="scss" scoped>
.equipment-container {
  .el-button--text-danger {
    color: #f56c6c !important;
    
    &:hover {
      color: #f78989 !important;
    }
  }
}
</style>