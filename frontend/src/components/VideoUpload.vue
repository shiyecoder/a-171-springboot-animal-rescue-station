<template>
  <!-- 视频上传组件：支持预览、上传和删除 -->
  <div class="video-upload">
    <el-upload
      class="video-uploader"
      action="/api/file/upload"
      :headers="uploadHeaders"
      :show-file-list="false"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-progress="handleProgress"
      :before-upload="beforeUpload"
      :disabled="uploading"
      accept="video/*"
    >
      <div v-if="videoUrl && !uploading" class="video-preview">
        <!-- 视频上有 controls 会拦截点击，预览状态下不再触发重新上传 -->
        <video :src="videoUrl" class="video" controls preload="metadata" />
        <el-button class="remove-btn" type="danger" size="small" circle @click.stop="handleRemove">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
      <div v-else-if="uploading" class="video-uploader-icon" v-loading="true" element-loading-text="上传中...">
        <span class="progress-text">{{ progress }}%</span>
      </div>
      <el-icon v-else class="video-uploader-icon"><VideoCamera /></el-icon>
    </el-upload>
    <div class="tip">支持 mp4、webm 等格式，单文件不超过 100MB</div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { VideoCamera, Close } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

/** 视频显示URL */
const videoUrl = computed(() => props.modelValue || '')

/** 上传中状态与进度 */
const uploading = ref(false)
const progress = ref(0)

/** 上传请求头（携带JWT令牌） */
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + (localStorage.getItem('token') || '')
}))

/** 上传前校验文件类型和大小 */
const beforeUpload = (file) => {
  const isVideo = file.type.startsWith('video/')
  const isLt100M = file.size / 1024 / 1024 < 100
  if (!isVideo) {
    ElMessage.error('只能上传视频文件')
    return false
  }
  if (!isLt100M) {
    ElMessage.error('视频大小不能超过100MB')
    return false
  }
  uploading.value = true
  progress.value = 0
  return true
}

/** 上传进度回调 */
const handleProgress = (event) => {
  if (event && event.percent != null) {
    progress.value = Math.round(event.percent)
  }
}

/** 上传成功 */
const handleSuccess = (response) => {
  uploading.value = false
  progress.value = 0
  if (response && response.code === 200) {
    emit('update:modelValue', response.data)
    ElMessage.success('视频上传成功')
  } else {
    ElMessage.error((response && response.message) || '上传失败')
  }
}

/** 上传失败回调（网络异常、413、超时等） */
const handleError = (err) => {
  uploading.value = false
  progress.value = 0
  ElMessage.error('视频上传失败，请检查文件大小或网络后重试')
  console.error('[VideoUpload] upload error:', err)
}

/** 移除视频 */
const handleRemove = () => {
  emit('update:modelValue', '')
}
</script>

<style scoped>
.video-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}
.video-uploader :deep(.el-upload):hover {
  border-color: #2b5ea2;
}
.video-uploader-icon {
  font-size: 32px;
  color: #8c939d;
  width: 240px;
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.progress-text {
  font-size: 16px;
  color: #2b5ea2;
  font-weight: 600;
}
.video-preview {
  position: relative;
  width: 240px;
  height: 140px;
}
.video {
  width: 240px;
  height: 140px;
  display: block;
  object-fit: cover;
  background: #000;
}
.remove-btn {
  position: absolute;
  top: 6px;
  right: 6px;
}
.tip {
  color: #999;
  font-size: 12px;
  margin-top: 6px;
}
</style>
