<template>
  <div class="progress-container">
    <el-card>
      <div slot="header">
        <span>项目进度</span>
      </div>
      <el-table :data="progressList" border stripe>
        <el-table-column prop="projectName" label="项目名称" width="250"></el-table-column>
        <el-table-column prop="progressContent" label="进度内容" width="300"></el-table-column>
        <el-table-column prop="progressDate" label="进度日期" width="150"></el-table-column>
        <el-table-column prop="progressPercent" label="进度" width="200">
          <template slot-scope="scope">
            <el-progress :percentage="scope.row.progressPercent"></el-progress>
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="汇报人" width="100"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'ProjectProgress',
  data() {
    return {
      progressList: [
        { projectName: '新型抗癌药物的合成与活性研究', progressContent: '完成了化合物A的合成与表征', progressDate: '2024-01-15', progressPercent: 15, reporterName: '李研究员' },
        { projectName: '新型抗癌药物的合成与活性研究', progressContent: '完成了初步体外活性测试', progressDate: '2024-01-20', progressPercent: 25, reporterName: '李研究员' },
        { projectName: '环境中微塑料的检测方法研究', progressContent: '建立了微塑料分离富集方法', progressDate: '2024-01-18', progressPercent: 10, reporterName: '张管理员' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.progress-container {
}
</style>