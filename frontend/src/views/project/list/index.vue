<template>
  <div class="project-container">
    <el-card>
      <div slot="header">
        <span>项目列表</span>
        <el-button type="primary" size="small" style="float: right">
          <i class="el-icon-plus"></i> 新增项目
        </el-button>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="项目名称">
            <el-input placeholder="请输入项目名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select placeholder="请选择状态" clearable>
              <el-option label="规划中" value="planning"></el-option>
              <el-option label="进行中" value="ongoing"></el-option>
              <el-option label="已完成" value="completed"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary">查询</el-button>
            <el-button>重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="projectList" border stripe>
        <el-table-column prop="projectName" label="项目名称" width="200"></el-table-column>
        <el-table-column prop="projectCode" label="项目编号" width="150"></el-table-column>
        <el-table-column prop="projectType" label="项目类型" width="120"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="150">
          <template slot-scope="scope">
            <el-progress :percentage="scope.row.progress" :status="scope.row.progress >= 100 ? 'success' : ''"></el-progress>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button type="text" size="small">编辑</el-button>
            <el-button type="text" size="small">查看</el-button>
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
  name: 'ProjectList',
  data() {
    return {
      projectList: [
        { projectName: '新型抗癌药物的合成与活性研究', projectCode: 'PRJ-2024-001', projectType: '国家级项目', status: 'ongoing', progress: 35 },
        { projectName: '环境中微塑料的检测方法研究', projectCode: 'PRJ-2024-002', projectType: '省部级项目', status: 'ongoing', progress: 20 },
        { projectName: '天然产物中活性成分的分离纯化', projectCode: 'PRJ-2024-003', projectType: '横向项目', status: 'completed', progress: 100 }
      ]
    }
  },
  methods: {
    getStatusType(status) {
      const typeMap = {
        planning: 'warning',
        ongoing: 'primary',
        completed: 'success',
        suspended: 'danger'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        planning: '规划中',
        ongoing: '进行中',
        completed: '已完成',
        suspended: '已暂停'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style lang="scss" scoped>
.project-container {
  .el-button--text-danger {
    color: #f56c6c !important;
    
    &:hover {
      color: #f78989 !important;
    }
  }
}
</style>