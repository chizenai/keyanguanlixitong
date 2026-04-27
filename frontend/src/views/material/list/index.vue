<template>
  <div class="material-container">
    <el-card>
      <div slot="header">
        <span>材料列表</span>
        <el-button type="primary" size="small" style="float: right">
          <i class="el-icon-plus"></i> 新增材料
        </el-button>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="材料名称">
            <el-input placeholder="请输入材料名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="是否危化品">
            <el-select placeholder="请选择" clearable>
              <el-option label="是" :value="1"></el-option>
              <el-option label="否" :value="0"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary">查询</el-button>
            <el-button>重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="materialList" border stripe>
        <el-table-column prop="materialName" label="材料名称" width="200"></el-table-column>
        <el-table-column prop="materialCode" label="材料编号" width="150"></el-table-column>
        <el-table-column prop="materialType" label="材料类型" width="120"></el-table-column>
        <el-table-column prop="specification" label="规格" width="150"></el-table-column>
        <el-table-column prop="stockQuantity" label="库存数量" width="100">
          <template slot-scope="scope">
            <span :class="{ 'low-stock': scope.row.stockQuantity <= scope.row.minStock }">
              {{ scope.row.stockQuantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="isHazardous" label="危化品" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.isHazardous === 1" type="danger">是</el-tag>
            <el-tag v-else type="success">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button type="text" size="small">编辑</el-button>
            <el-button type="text" size="small">入库</el-button>
            <el-button type="text" size="small">出库</el-button>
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
  name: 'MaterialList',
  data() {
    return {
      materialList: [
        { materialName: '乙醇', materialCode: 'MAT-2024-001', materialType: '有机溶剂', specification: '分析纯 500ml', stockQuantity: 50, minStock: 20, isHazardous: 1 },
        { materialName: '甲醇', materialCode: 'MAT-2024-002', materialType: '有机溶剂', specification: '色谱纯 4L', stockQuantity: 15, minStock: 10, isHazardous: 1 },
        { materialName: '乙腈', materialCode: 'MAT-2024-003', materialType: '有机溶剂', specification: '色谱纯 4L', stockQuantity: 8, minStock: 10, isHazardous: 1 },
        { materialName: '磷酸盐缓冲液', materialCode: 'MAT-2024-004', materialType: '缓冲试剂', specification: 'pH 7.4 0.01M', stockQuantity: 25, minStock: 10, isHazardous: 0 }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.material-container {
  .low-stock {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>