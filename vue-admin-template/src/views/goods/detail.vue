<<template>
  <div class="app-container">
    <el-page-header @back="goBack" content="商品详情" />
    
    <div v-if="goods" class="detail-container">
      <el-card>
        <div class="goods-detail">
          <img :src="goods.images || 'https://via.placeholder.com/400x300?text=暂无图片'" class="detail-image" />
          
          <div class="detail-info">
            <h1 class="detail-title">{{ goods.title }}</h1>
            <p class="detail-desc">{{ goods.description || '暂无描述' }}</p>
            
            <div class="price-row">
              <span class="detail-price">¥{{ goods.price }}</span>
              <span class="detail-original" v-if="goods.originalPrice">¥{{ goods.originalPrice }}</span>
            </div>
            
            <div class="meta-row">
              <el-tag type="success" v-if="goods.status === 1">在售</el-tag>
              <el-tag type="info" v-else>已下架</el-tag>
              <span class="stock">库存：{{ goods.stock }} 件</span>
              <span class="view">浏览：{{ goods.viewCount }} 次</span>
            </div>
            
            <div class="action-row">
              <el-button type="primary" size="large" @click="contactSeller">联系卖家</el-button>
              <el-button size="large" @click="addFavorite">收藏</el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>
    
    <div v-else class="loading">
      <el-skeleton :rows="6" animated />
    </div>
  </div>
</template>

<script>
import { getGoodsDetail } from '@/api/goods'

export default {
  name: 'GoodsDetail',
  data() {
    return {
      goods: null
    }
  },
  created() {
    this.fetchDetail()
  },
  methods: {
    fetchDetail() {
      const id = this.$route.params.id
      if (!id) {
        this.$message.error('商品ID不存在')
        this.$router.push('/dashboard')
        return
      }
      getGoodsDetail(id).then(response => {
        this.goods = response.data
      }).catch(() => {
        this.$message.error('获取商品详情失败')
        this.$router.push('/dashboard')
      })
    },
    goBack() {
      this.$router.push('/dashboard')
    },
    contactSeller() {
      this.$message.info('功能开发中：将跳转至聊天页面')
    },
    addFavorite() {
      this.$message.success('收藏成功！')
    }
  }
}
</script>

<style scoped>
.detail-container {
  margin-top: 20px;
}
.goods-detail {
  display: flex;
  gap: 30px;
  padding: 20px;
}
.detail-image {
  width: 400px;
  height: 300px;
  object-fit: cover;
  border-radius: 8px;
}
.detail-info {
  flex: 1;
}
.detail-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 15px;
}
.detail-desc {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 20px;
}
.price-row {
  margin-bottom: 20px;
}
.detail-price {
  color: #f56c6c;
  font-size: 32px;
  font-weight: bold;
}
.detail-original {
  text-decoration: line-through;
  color: #999;
  font-size: 18px;
  margin-left: 15px;
}
.meta-row {
  margin-bottom: 30px;
  display: flex;
  align-items: center;
  gap: 15px;
}
.stock, .view {
  color: #666;
  font-size: 14px;
}
.action-row {
  display: flex;
  gap: 15px;
}
.loading {
  margin-top: 30px;
}
</style>