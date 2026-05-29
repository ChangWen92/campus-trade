<template>
  <div class="dashboard-container">
    <!-- 搜索区域 -->
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索商品名称"
        style="width: 220px; margin-right: 10px;"
        clearable
        @keyup.enter.native="handleSearch"
      />
      <el-select
        v-model="searchCategory"
        placeholder="选择分类"
        clearable
        style="width: 150px; margin-right: 10px;"
      >
        <el-option label="电子数码" :value="1" />
        <el-option label="图书教材" :value="2" />
        <el-option label="生活用品" :value="3" />
        <el-option label="其他" :value="4" />
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
      <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
    </div>

    <h2>🔥 热门商品</h2>
    <div class="goods-list" v-loading="loading">
      <el-card v-for="item in goodsList" :key="item.id" class="goods-card" shadow="hover" @click.native="goDetail(item.id)">
        <img :src="item.images || 'https://via.placeholder.com/300x180?text=No+Image'" class="goods-image" />
        <div class="goods-info">
          <h3 class="title">{{ item.title }}</h3>
          <p class="desc">{{ item.description }}</p>
          <p class="price">
            <span class="current">¥{{ item.price }}</span>
            <span class="original">¥{{ item.original_price }}</span>
          </p>
        </div>
      </el-card>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && goodsList.length === 0" description="暂无商品" />

    <!-- 分页 -->
    <el-pagination
      background
      layout="prev, pager, next"
      :total="total"
      :page-size="pageSize"
      :current-page.sync="currentPage"
      @current-change="fetchGoods"
      style="margin-top: 20px; text-align: center;"
    />
  </div>
</template>

<script>
import { searchGoods } from '@/api/goods'

export default {
  name: 'Dashboard',
  data() {
    return {
      goodsList: [],
      loading: false,
      total: 0,
      pageSize: 8,
      currentPage: 1,
      searchKeyword: '',
      searchCategory: null
    }
  },
  created() {
    this.fetchGoods()
  },
  methods: {
    fetchGoods() {
      this.loading = true
      const params = {
        page: this.currentPage,
        size: this.pageSize
      }
      if (this.searchKeyword) {
        params.keyword = this.searchKeyword
      }
      if (this.searchCategory !== null) {
        params.categoryId = this.searchCategory
      }

      searchGoods(params).then(response => {
        this.goodsList = response.data.records || response.data.list || []
        this.total = response.data.total || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleSearch() {
      this.currentPage = 1
      this.fetchGoods()
    },
    handleReset() {
      this.searchKeyword = ''
      this.searchCategory = null
      this.currentPage = 1
      this.fetchGoods()
    },
    goDetail(id) {
      this.$router.push(`/goods/detail/${id}`)
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}
.search-bar {
  background: #fff;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}
.goods-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 20px;
}
.goods-card {
  width: 280px;
  cursor: pointer;
}
.goods-image {
  width: 100%;
  height: 180px;
  object-fit: cover;
  border-radius: 4px;
}
.title {
  margin: 10px 0 5px;
  font-size: 16px;
  font-weight: bold;
}
.desc {
  color: #666;
  font-size: 13px;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.current {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
}
.original {
  text-decoration: line-through;
  color: #999;
  margin-left: 10px;
  font-size: 14px;
}
</style>