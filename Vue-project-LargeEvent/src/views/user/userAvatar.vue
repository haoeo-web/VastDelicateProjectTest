<template>
    <div class="avatar-container">
        <!-- 页面标题 -->
        <div class="page-header">
            <h2 class="page-title">
                <el-icon>
                    <Camera />
                </el-icon>
                更换头像
            </h2>
        </div>

        <div class="avatar-content">
            <el-row :gutter="40">
                <!-- 左侧：当前头像 -->
                <el-col :xs="24" :sm="12" :md="10">
                    <el-card class="current-avatar-card">
                        <div class="card-header">
                            <h3>当前头像</h3>
                        </div>
                        <div class="avatar-preview">
                            <el-avatar :size="200" :src="currentAvatar" class="current-avatar">
                                <el-icon size="80">
                                    <User />
                                </el-icon>
                            </el-avatar>
                        </div>
                    </el-card>
                </el-col>

                <!-- 右侧：上传 -->
                <el-col :xs="24" :sm="12" :md="14">
                    <el-card class="upload-card">
                        <div class="card-header">
                            <h3>上传新头像</h3>
                        </div>
                        <!-- 上传区域 -->
                        <div class="upload-area" @click="triggerUpload">
                            <div v-if="!uploadedImage" class="upload-placeholder">
                                <el-icon size="50">
                                    <Plus />
                                </el-icon>
                            </div>


                            <div v-else class="upload-preview">
                                <el-Avatar :size="200" :src="uploadedImage" class="preview-avatar"></el-Avatar>
                            </div>
                            <input ref="fileInput" type="file" accept="image/*" @change="handleFileChange"
                                class="file-input" />
                        </div>




                        <!-- 操作按钮 -->
                        <div class="action-buttons" v-if="uploadedImage">
                            <el-button type="primary" :loading="uploading" @click="handleUpload" icon="Upload">
                                保存头像
                            </el-button>
                            <el-button @click="handleCancel" :disabled="uploading" icon="Close">
                                取消
                            </el-button>
                        </div>
                    </el-card>
                </el-col>
            </el-row>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted,computed } from 'vue'
import { userInfoStore } from '@/store/userInfo.js'
import { updateAvatar } from '@/api/userService'
import { ElMessage, ElLoading } from 'element-plus'
const userInfo = userInfoStore()
// 响应式数据
const fileInput = ref()
const currentAvatar = ref('') // 当前头像URL
const uploadedImage = ref('') // 上传的图片预览
const uploading = ref(false)
const selectedImgUrl = ref(null) //选中的照片地址

// 方法定义
const triggerUpload = () => {
    fileInput.value.click()
}
// 处理文件选择
const handleFileChange = (event) => {
    // 获取文件对象
    const file = event.target.files[0]

    selectedImgUrl.value = file
    // 读取文件内容
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = (e) => {
        // 显示图片预览
        uploadedImage.value = e.target.result
        console.log(e.target.result)
    }
    event.target.value = '' // 清空选择框
}

const handleUpload = async () => {
    // 上传头像
    try {
        const loading = ElLoading.service({
            lock: true,
            text: '头像上传中......',
            background: 'rgba(0, 0, 0, 0.7)',
        })
        await new Promise((resolve) => {
            setTimeout(async () => {
                uploading.value = true
                const result = await updateAvatar(selectedImgUrl.value)
                console.log(result.data)
                // 更新当前头像
                currentAvatar.value = result.data
                userInfo.userPic = result.data
                ElMessage.success("上传成功")
                // 上传成功后，清空上传的图片
                selectedImgUrl.value = null
                uploadedImage.value = ''
                uploading.value = false
                loading.close()  // 关闭加载动画
                resolve(true)
            }, 1000)
        })

    } catch (error) {
        console.log(error)
        ElMessage.err("上传失败")
    }
}

const handleCancel = () => {
    // 取消上传
    selectedImgUrl.value = null
    uploadedImage.value = ''
}



onMounted(() => {
    // 获取当前用户头像
    currentAvatar.value = userInfo.userPic
})
</script>

<style scoped>
.avatar-container {
    padding: 20px;
    min-height: calc(100vh - 120px);
}

.page-header {
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #e4e7ed;
}

.page-title {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 24px;
    color: #303133;
    margin: 0;
}

.avatar-content {
    max-width: 1200px;
    margin: 0 auto;
}

.current-avatar-card,
.upload-card {
    height: 100%;
    border-radius: 12px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
    padding-bottom: 20px;
    margin-bottom: 20px;
    border-bottom: 1px solid #e4e7ed;
}

.card-header h3 {
    font-size: 18px;
    color: #303133;
    margin: 0;
}

.avatar-preview {
    text-align: center;
    padding: 20px;
}

.current-avatar {
    border: 4px solid #f0f0f0;
}

.upload-area {
    border: 2px dashed #dcdfe6;
    border-radius: 8px;
    padding: 60px 20px;
    text-align: center;
    cursor: pointer;
    position: relative;
    transition: border-color 0.3s;
    margin-bottom: 30px;
    min-height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.upload-area:hover {
    border-color: #409eff;
}

.upload-placeholder {
    width: 100%;
    height: 100%;
}

.upload-preview {
    position: relative;
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.preview-image {
    max-width: 100%;
    max-height: 300px;
    border-radius: 8px;
}

.file-input {
    display: none;
}

.crop-section {
    margin-bottom: 30px;
}

.crop-controls {
    background: #f5f7fa;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
}

.crop-slider {
    display: flex;
    align-items: center;
    gap: 20px;
    margin-bottom: 15px;
}

.slider-label {
    font-size: 14px;
    color: #303133;
    min-width: 60px;
}

.crop-actions {
    display: flex;
    gap: 12px;
    justify-content: center;
}

.crop-preview {
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    padding: 40px;
    text-align: center;
    background: #fafafa;
    min-height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.crop-placeholder {
    color: #909399;
}

.action-buttons {
    text-align: center;
    padding-top: 20px;
    border-top: 1px solid #e4e7ed;
}

.action-buttons .el-button {
    min-width: 120px;
    margin: 0 12px;
}

@media (max-width: 768px) {

    .current-avatar-card,
    .upload-card {
        margin-bottom: 20px;
    }

    .action-buttons .el-button {
        width: 100%;
        margin: 10px 0;
    }
}
</style>