<template>
  <div class="create-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>发布新攻略</span>
        </div>
      </template>
      
      <el-form :model="form" label-width="100px" ref="formRef" :rules="rules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入攻略标题" />
        </el-form-item>
        
        <el-form-item label="游戏类型" prop="gameTag">
          <el-select v-model="form.gameTag" placeholder="选择游戏类型">
            <el-option label="MOBA" value="MOBA" />
            <el-option label="RPG" value="RPG" />
            <el-option label="FPS" value="FPS" />
            <el-option label="独立游戏" value="INDIE" />
          </el-select>
        </el-form-item>

        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="form.coverImage" placeholder="输入图片URL (暂未对接文件上传)" />
        </el-form-item>
        
        <el-form-item label="攻略内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="10" 
            placeholder="支持 Markdown 格式" 
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="onSubmit" :loading="submitting">立即发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  gameTag: '',
  content: '',
  coverImage: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  gameTag: [{ required: true, message: '请选择游戏类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const onSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await request.post('/strategy/publish', form)
        if (res.code === 200) {
          ElMessage.success('发布成功，已提交审核')
          router.push('/user') // Go to user center to see status
        }
      } catch (error) {
        console.error(error)
        ElMessage.error(error.message || '发布失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    } else {
        ElMessage.warning('请检查表单是否填写完整')
        return false
    }
  })
}
</script>

<style scoped>
.create-container {
  max-width: 800px;
  margin: 0 auto;
}
</style>
