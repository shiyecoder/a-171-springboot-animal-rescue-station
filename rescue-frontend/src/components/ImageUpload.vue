<template>
  <!-- 图片上传组件 - 支持预览和删除 -->
  <div class="image-upload">
    <el-upload
      :action="uploadUrl"
      :headers="headers"
      :show-file-list="false"
      :on-success="handleSuccess"
      :on-error="handleError"
      :before-upload="beforeUpload"
      accept=".jpg,.jpeg,.png,.gif"
    >
      <!-- 已上传图片预览 -->
      <div v-if="modelValue" class="image-preview">
        <img :src="getImageUrl(modelValue)" alt="预览图" />
        <div class="image-actions">
          <el-icon @click.stop="handleRemove"><Delete /></el-icon>
        </div>
      </div>
      <!-- 上传占位 -->
      <div v-else class="upload-placeholder">
        <el-icon class="upload-icon"><Plus /></el-icon>
        <span class="upload-text">上传图片</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
/**
 * 图片上传公共组件
 * 使用Element Plus的Upload组件实现图片上传
 * 支持图片预览、删除，限制文件类型和大小
 */
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadUrl } from '@/api'

const props = defineProps({
  /** 图片路径（v-model绑定） */
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

/** 请求头（携带Token） */
const headers = computed(() => ({
  Authorization: 'Bearer ' + (localStorage.getItem('token') || '')
}))

/**
 * 获取图片完整URL
 */
function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/uploads/')) path = path.substring('/uploads/'.length)
  return '/api/file/' + path
}

/**
 * 上传前校验
 * 限制文件类型：jpg/jpeg/png/gif
 * 限制文件大小：5MB
 */
function beforeUpload(file) {
  const allowTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!allowTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG/PNG/GIF 格式的图片')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

/**
 * 上传成功回调
 */
function handleSuccess(response) {
  if (response.code === 200) {
    emit('update:modelValue', response.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/**
 * 上传失败回调
 */
function handleError() {
  ElMessage.error('图片上传失败，请重试')
}

/**
 * 删除图片
 */
function handleRemove() {
  emit('update:modelValue', '')
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}

.image-preview {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-actions {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  cursor: pointer;
}

.image-preview:hover .image-actions {
  opacity: 1;
}

.image-actions .el-icon {
  color: #fff;
  font-size: 24px;
}

.upload-placeholder {
  width: 120px;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-placeholder:hover {
  border-color: #2196F3;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.upload-text {
  font-size: 12px;
  color: #8c939d;
  margin-top: 4px;
}
</style>
