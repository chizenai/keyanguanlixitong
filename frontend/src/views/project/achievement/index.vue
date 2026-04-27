<template>
  <div class="achievement-container">
    <el-card>
      <div slot="header">
        <span>项目成果</span>
        <el-button type="primary" size="small" style="float: right">
          <i class="el-icon-plus"></i> 新增成果
        </el-button>
      </div>
      <el-table :data="achievementList" border stripe>
        <el-table-column prop="projectName" label="项目名称" width="250"></el-table-column>
        <el-table-column prop="achievementName" label="成果名称" width="200"></el-table-column>
        <el-table-column prop="achievementType" label="成果类型" width="120"></el-table-column>
        <el-table-column prop="description" label="描述" width="300"></el-table-column>
        <el-table-column prop="publishDate" label="发布日期" width="120"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small">编辑</el-button>
            <el-button type="text" size="small">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'ProjectAchievement',
  data() {
    return {
      achievementList: [
        { projectName: '新型抗癌药物的合成与活性研究', achievementName: '一种新型靶向抗癌化合物的合成方法', achievementType: '专利', description: '公开了一种新型靶向抗癌化合物的合成路线', publishDate: '2024-01-10' },
        { projectName: '天然产物中活性成分的分离纯化', achievementName: 'XX药用植物中活性成分的研究', achievementType: '论文', description: '发表于XX期刊，影响因子5.0', publishDate: '2023-12-15' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.achievement-container {
}
</style>