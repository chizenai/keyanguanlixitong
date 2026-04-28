<template>
  <div class="material-container">
    <el-card>
      <div slot="header">
        <span>材料列表</span>
        <el-button type="primary" size="small" style="float: right" @click="handleAdd">
          <i class="el-icon-plus"></i> 新增材料
        </el-button>
      </div>

      <div class="search-form">
        <el-form :inline="true">
          <el-form-item label="材料名称">
            <el-input v-model="searchForm.materialName" placeholder="请输入材料名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="是否危化品">
            <el-select v-model="searchForm.isHazardous" placeholder="请选择" clearable>
              <el-option label="是" :value="1"></el-option>
              <el-option label="否" :value="0"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getMaterialList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="materialList" border stripe v-loading="loading">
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
        <el-table-column prop="minStock" label="最低库存" width="100"></el-table-column>
        <el-table-column prop="isHazardous" label="危化品" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.isHazardous === 1" type="danger">是</el-tag>
            <el-tag v-else type="success">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" size="small" @click="handleStockIn(scope.row)">入库</el-button>
            <el-button type="text" size="small" @click="handleStockOut(scope.row)">出库</el-button>
            <el-button type="text" size="small" class="el-button--text-danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="材料名称" prop="materialName">
              <el-input v-model="form.materialName" placeholder="请输入材料名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="材料编号" prop="materialCode">
              <el-input v-model="form.materialCode" placeholder="请输入材料编号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="材料类型" prop="materialType">
              <el-select v-model="form.materialType" placeholder="请选择材料类型" style="width: 100%">
                <el-option label="有机溶剂" value="有机溶剂"></el-option>
                <el-option label="缓冲试剂" value="缓冲试剂"></el-option>
                <el-option label="实验耗材" value="实验耗材"></el-option>
                <el-option label="防护用品" value="防护用品"></el-option>
                <el-option label="化学试剂" value="化学试剂"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="specification">
              <el-input v-model="form.specification" placeholder="请输入规格"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-select v-model="form.unit" placeholder="请选择单位" style="width: 100%">
                <el-option label="瓶" value="瓶"></el-option>
                <el-option label="盒" value="盒"></el-option>
                <el-option label="包" value="包"></el-option>
                <el-option label="个" value="个"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最低库存" prop="minStock">
              <el-input-number v-model="form.minStock" :min="0" placeholder="请输入最低库存"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最高库存" prop="maxStock">
              <el-input-number v-model="form.maxStock" :min="0" placeholder="请输入最高库存"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否危化品" prop="isHazardous">
              <el-radio-group v-model="form.isHazardous">
                <el-radio :label="1">是</el-radio>
                <el-radio :label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="危化品等级" v-if="form.isHazardous === 1">
          <el-input v-model="form.hazardousLevel" placeholder="请输入危化品等级"></el-input>
        </el-form-item>
        <el-form-item label="存储条件">
          <el-input v-model="form.storageCondition" placeholder="请输入存储条件"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="form.description" placeholder="请输入描述" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="stockDialogTitle" :visible.sync="stockDialogVisible" width="400px">
      <el-form :model="stockForm" :rules="stockRules" ref="stockForm" label-width="80px">
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="stockForm.quantity" :min="1" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="用途" prop="purpose" v-if="stockType === 'out'">
          <el-input type="textarea" v-model="stockForm.purpose" placeholder="请输入用途" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="供应商" prop="supplier" v-if="stockType === 'in'">
          <el-input v-model="stockForm.supplier" placeholder="请输入供应商"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="stockForm.remark" placeholder="请输入备注" :rows="2"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="stockDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleStockSubmit">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'MaterialList',
  data() {
    return {
      loading: false,
      materialList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      searchForm: {
        materialName: '',
        isHazardous: null,
        materialType: ''
      },
      dialogVisible: false,
      dialogTitle: '新增材料',
      stockDialogVisible: false,
      stockDialogTitle: '',
      stockType: '',
      currentMaterialId: null,
      form: {
        id: null,
        materialName: '',
        materialCode: '',
        materialType: '',
        specification: '',
        unit: '',
        minStock: 10,
        maxStock: 100,
        isHazardous: 0,
        hazardousLevel: '',
        storageCondition: '',
        description: ''
      },
      stockForm: {
        quantity: 1,
        purpose: '',
        supplier: '',
        remark: ''
      },
      rules: {
        materialName: [
          { required: true, message: '请输入材料名称', trigger: 'blur' }
        ]
      },
      stockRules: {
        quantity: [
          { required: true, message: '请输入数量', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getMaterialList()
  },
  methods: {
    getMaterialList() {
      this.loading = true
      const params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      if (this.searchForm.materialName) {
        params.materialName = this.searchForm.materialName
      }
      if (this.searchForm.isHazardous !== null) {
        params.isHazardous = this.searchForm.isHazardous
      }
      request.get('/api/material/list', { params }).then(res => {
        this.materialList = res.data.records
        this.total = res.data.total
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.getMaterialList()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.getMaterialList()
    },
    resetSearch() {
      this.searchForm = {
        materialName: '',
        isHazardous: null,
        materialType: ''
      }
      this.getMaterialList()
    },
    handleAdd() {
      this.dialogTitle = '新增材料'
      this.form = {
        id: null,
        materialName: '',
        materialCode: '',
        materialType: '',
        specification: '',
        unit: '',
        minStock: 10,
        maxStock: 100,
        isHazardous: 0,
        hazardousLevel: '',
        storageCondition: '',
        description: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑材料'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          if (this.form.id) {
            request.put('/api/material', this.form).then(() => {
              this.$message.success('更新成功')
              this.dialogVisible = false
              this.getMaterialList()
            })
          } else {
            request.post('/api/material', this.form).then(() => {
              this.$message.success('添加成功')
              this.dialogVisible = false
              this.getMaterialList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除该材料吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request.delete(`/api/material/${row.id}`).then(() => {
          this.$message.success('删除成功')
          this.getMaterialList()
        })
      }).catch(() => {})
    },
    handleStockIn(row) {
      this.currentMaterialId = row.id
      this.stockType = 'in'
      this.stockDialogTitle = '入库'
      this.stockForm = {
        quantity: 1,
        purpose: '',
        supplier: '',
        remark: ''
      }
      this.stockDialogVisible = true
    },
    handleStockOut(row) {
      this.currentMaterialId = row.id
      this.stockType = 'out'
      this.stockDialogTitle = '出库'
      this.stockForm = {
        quantity: 1,
        purpose: '',
        supplier: '',
        remark: ''
      }
      this.stockDialogVisible = true
    },
    handleStockSubmit() {
      this.$refs.stockForm.validate((valid) => {
        if (valid) {
          const data = {
            materialId: this.currentMaterialId,
            quantity: this.stockForm.quantity,
            remark: this.stockForm.remark
          }
          if (this.stockType === 'in') {
            data.supplier = this.stockForm.supplier
            request.post('/api/material/stock/in', data).then(() => {
              this.$message.success('入库成功')
              this.stockDialogVisible = false
              this.getMaterialList()
            })
          } else {
            data.purpose = this.stockForm.purpose
            request.post('/api/material/stock/out', data).then(() => {
              this.$message.success('出库成功')
              this.stockDialogVisible = false
              this.getMaterialList()
            })
          }
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.material-container {
  .search-form {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
  
  .low-stock {
    color: #f56c6c;
    font-weight: bold;
  }
  
  .el-button--text-danger {
    color: #f56c6c !important;
    
    &:hover {
      color: #f78989 !important;
    }
  }
}
</style>
