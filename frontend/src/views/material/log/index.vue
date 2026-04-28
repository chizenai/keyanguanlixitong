<template>
  <div class="log-container">
    <el-card>
      <div slot="header">
        <span>出入库记录</span>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="材料">
            <el-select v-model="searchForm.materialId" placeholder="请选择材料" clearable style="width: 200px">
              <el-option
                v-for="item in materialList"
                :key="item.id"
                :label="item.materialName"
                :value="item.id"
              ></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="searchForm.operationType" placeholder="请选择" clearable>
              <el-option label="入库" value="in"></el-option>
              <el-option label="出库" value="out"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getLogList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="logList" border stripe v-loading="loading">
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
        <el-table-column prop="operationTime" label="操作时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.operationTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途/供应商" width="200">
          <template slot-scope="scope">
            {{ scope.row.operationType === 'in' ? scope.row.supplier : scope.row.purpose }}
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          :page-size="pageSize"
          :current-page="pageNum"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        >
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'MaterialLog',
  data() {
    return {
      loading: false,
      logList: [],
      materialList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      searchForm: {
        materialId: null,
        operationType: ''
      }
    }
  },
  created() {
    this.getLogList()
    this.getMaterialList()
  },
  methods: {
    getLogList() {
      this.loading = true
      const params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      if (this.searchForm.materialId) {
        params.materialId = this.searchForm.materialId
      }
      if (this.searchForm.operationType) {
        params.operationType = this.searchForm.operationType
      }
      request.get('/api/material/log/list', { params }).then(res => {
        this.logList = res.data.records
        this.total = res.data.total
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    getMaterialList() {
      request.get('/api/material/list', {
        params: {
          pageNum: 1,
          pageSize: 1000
        }
      }).then(res => {
        this.materialList = res.data.records
      })
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.getLogList()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.getLogList()
    },
    resetSearch() {
      this.searchForm = {
        materialId: null,
        operationType: ''
      }
      this.getLogList()
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString('zh-CN', {
        year: 'numeric',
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
.log-container {
  .search-form {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
}
</style>
