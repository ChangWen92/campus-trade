<<template>
  <div class="app-container">
    <h2>📦 发布商品</h2>
    <el-form ref="form" :model="form" :rules="rules" label-width="100px" class="publish-form">
      <el-form-item label="商品标题" prop="title">
        <el-input v-model="form.title" placeholder="例如：iPhone 13 九成新" />
      </el-form-item>

      <el-form-item label="商品分类" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择分类">
          <el-option
            v-for="item in categories"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="售价" prop="price">
        <el-input-number v-model="form.price" :min="0" :precision="2" />
      </el-form-item>

      <el-form-item label="原价" prop="originalPrice">
        <el-input-number v-model="form.originalPrice" :min="0" :precision="2" />
      </el-form-item>

      <el-form-item label="库存" prop="stock">
        <el-input-number v-model="form.stock" :min="1" :max="999" />
      </el-form-item>

      <el-form-item label="商品描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="描述一下商品的新旧程度、入手渠道、转手原因等"
        />
      </el-form-item>

      <el-form-item label="商品图片" prop="images">
  <el-upload
    class="avatar-uploader"
    action="#"
    :http-request="handleUpload"
    :show-file-list="false"
    :before-upload="beforeUpload"
  >
    <img v-if="form.images" :src="form.images" style="width: 178px; height: 178px; display: block; border-radius: 6px;">
    <i v-else class="el-icon-plus avatar-uploader-icon" style="font-size: 28px; color: #8c939d; width: 178px; height: 178px; line-height: 178px; text-align: center; border: 1px dashed #d9d9d9; border-radius: 6px;"></i>
  </el-upload>
</el-form-item>

      <el-form-item>
        <el-button type="primary" @click="onSubmit">立即发布</el-button>
        <el-button @click="onCancel">重置</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { addGoods } from '@/api/goods'
import { uploadFile } from '@/api/file'

export default {
  name: 'Publish',
  data() {
    return {
      form: {
        title: '',
        categoryId: '',
        price: 0,
        originalPrice: 0,
        stock: 1,
        description: '',
        images: ''
      },
      categories: [],
      rules: {
        title: [{ required: true, message: '请输入商品标题', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
        price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
        stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.fetchCategories()
  },
  methods: {
    fetchCategories() {
  this.categories = [
    { id: 1, name: '电子产品' },
    { id: 2, name: '书籍' },
    { id: 3, name: '生活用品' }
        ]
    },
    onSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          addGoods(this.form).then(() => {
            this.$message.success('发布成功！')
            this.$router.push('/dashboard')
          }).catch(err => {
            this.$message.error('发布失败：' + (err.message || '未知错误'))
          })
        }
      })
    },
    onCancel() {
      this.$refs.form.resetFields()
    },
    handleUpload(options) {
  const formData = new FormData()
  formData.append('file', options.file)
  uploadFile(formData).then(res => {
    if (res.code === 200) {
      this.form.images = res.data
      this.$message.success('上传成功')
    } else {
      this.$message.error(res.msg || '上传失败')
    }
  }).catch(() => {
    this.$message.error('上传失败')
  })
},
beforeUpload(file) {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isJPG) {
    this.$message.error('只支持 JPG/PNG 格式!')
  }
  if (!isLt2M) {
    this.$message.error('图片大小不能超过 2MB!')
  }
  return isJPG && isLt2M
}

  }
}
</script>

<style scoped>
.publish-form {
  max-width: 600px;
  margin-top: 20px;
}
</style>

