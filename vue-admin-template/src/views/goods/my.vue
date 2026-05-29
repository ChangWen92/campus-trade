<template>
  <div class="app-container">
    <el-card>
      <div slot="header">
        <span>我的商品</span>
      </div>

      <el-table :data="goodsList" v-loading="loading" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="商品名称" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="price" label="价格" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '在售' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="currentPage"
        @current-change="fetchData"
        style="margin-top: 20px; text-align: right;"
      />
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog title="编辑商品" :visible.sync="dialogVisible" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="商品名称">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editForm.category" placeholder="请选择">
            <el-option label="电子数码" value="电子数码" />
            <el-option label="图书教材" value="图书教材" />
            <el-option label="生活用品" value="生活用品" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="editForm.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="editForm.stock" :min="0" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitting">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getMyGoods, deleteGoods, updateGoods } from '@/api/goods'

export default {
  data() {
    return {
      goodsList: [],
      loading: false,
      total: 0,
      pageSize: 10,
      currentPage: 1,
      dialogVisible: false,
      submitting: false,
      editForm: {
        id: null,
        title: '',
        category: '',
        price: 0,
        stock: 0,
        description: ''
      }
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      this.loading = true
      getMyGoods({ page: this.currentPage, size: this.pageSize }).then(res => {
        if (res.code === 200) {
          this.goodsList = res.data.records || res.data.list || []
          this.total = res.data.total || 0
        }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleEdit(row) {
      this.editForm = JSON.parse(JSON.stringify(row))
      this.dialogVisible = true
    },
    submitEdit() {
      this.submitting = true
      updateGoods(this.editForm).then(res => {
        if (res.code === 200) {
          this.$message.success('修改成功')
          this.dialogVisible = false
          this.fetchData()
        } else {
          this.$message.error(res.msg || '修改失败')
        }
        this.submitting = false
      }).catch(err => {
        this.$message.error(err.response?.data?.msg || '修改失败')
        this.submitting = false
      })
    },
    handleDelete(row) {
      this.$confirm('确定删除该商品吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteGoods(row.id).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.fetchData()
          } else {
            this.$message.error(res.msg || '删除失败')
          }
        }).catch(err => {
          this.$message.error(err.response?.data?.msg || '删除失败')
        })
      }).catch(() => {})
    }
  }
}
</script>

