<!-- src/views/user/UserInfo.vue -->
<template>
    <div class="user-info-container">
        <!-- 页面标题 -->
        <div class="page-header">
            <h2 class="page-title">
                <el-icon>
                    <User />
                </el-icon>
                基本资料
            </h2>
        </div>

        <!-- 基本信息表单 -->
        <el-card class="info-card">
            <el-form ref="userInfoFormRef" :model="userInfoForm" :rules="userInfoRules" label-width="120px"
                class="user-info-form">
                
                <!-- 用户名 -->
                <el-form-item label="用户名" prop="username">
                    <el-input v-model="userInfoForm.username" placeholder="请输入用户名" :disabled="!isEditing" maxlength="20"
                        show-word-limit />
                    
                </el-form-item>

                <!-- 昵称 -->
                <el-form-item label="用户昵称" prop="nickname">
                    <el-input v-model="userInfoForm.nickname" placeholder="请输入用户昵称" :disabled="!isEditing"
                        maxlength="20" show-word-limit />
                </el-form-item>

                <!-- 邮箱 -->
                <el-form-item label="邮箱" prop="email">
                    <el-input v-model="userInfoForm.email" placeholder="请输入邮箱" :disabled="!isEditing" type="email" />
                </el-form-item>


                <div v-if="!isEditing" class="edit-hint">
                    <el-icon>
                        <InfoFilled />
                    </el-icon>
                    <span>点击"编辑资料"按钮可修改</span>
                </div>

                <!-- 操作按钮 -->
                <el-form-item class="form-actions">
                    <template v-if="!isEditing">
                        <el-button type="primary" @click="handleEdit" icon="EditPen">
                            编辑资料
                        </el-button>
                    </template>
                    <template v-else>
                        <el-button type="primary" @click="handleSave" :loading="saving" icon="Check">
                            保存修改
                        </el-button>
                        <el-button @click="handleCancel" :disabled="saving" icon="Close">
                            取消
                        </el-button>
                    </template>
                </el-form-item>
            </el-form>
        </el-card>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import {updateUserInfo} from '@/api/userService'
import { userInfoStore } from '@/store/userInfo.js'
import { ElMessage, ElLoading } from 'element-plus'

const userInfo=userInfoStore()
const isEditing = ref(false)
const saving = ref(false)
const userInfoFormRef = ref()
// 用户信息表单数据
const userInfoForm = reactive({
    username:userInfo.username,
    nickname:userInfo.nickname,
    email: userInfo.email
})

// 表单验证规则
const userInfoRules = reactive({
    username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
    ],
    nickname: [
        { required: true, message: '请输入用户昵称', trigger: 'blur' },
        { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
    ],
    email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
    ]
})

// 方法定义
const handleEdit = () => {
    // 进入编辑模式
    isEditing.value = true
}

const handleSave =async () => {
    // 保存用户信息
    try{
        const params = {
            username : userInfoForm.username,
            nickname : userInfoForm.nickname,
            email : userInfoForm.email
        }
        console.log(params)
        await showLoading()
        await updateUserInfo(params)
        userInfo.setUpdataUserInfo(params)
        isEditing.value = false
        ElMessage.success('修改成功')
    }catch (error){
        console.log(error)
        console.log('修改失败')
        ElMessage.error("用户信息修改失败")
    }
}

const handleCancel = async () => {
    
    userInfoForm.username = userInfo.username
    userInfoForm.nickname = userInfo.nickname
    userInfoForm.email = userInfo.email

    if(userInfoFormRef.value){
        await userInfoFormRef.value.clearValidate()
    }
    // 取消编辑
    isEditing.value = false
}

const showLoading = async () => {
    const loading = ElLoading.service({
        lock: true,
        text: '正在修改密码...',
        background: 'rgba(0, 0, 0, 0.7)',
    })
    await new Promise((resolve) => {
        setTimeout(() => {
            loading.close()  // 关闭加载动画
            resolve(true)
        }, 1000)
    })
}
</script>

<style scoped>
.user-info-container {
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

.info-card {
    max-width: 800px;
    margin: 0 auto;
    border-radius: 12px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.user-info-form {
    padding: 30px;
}

.edit-hint {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 8px;
    font-size: 14px;
    color: #909399;
}

.edit-hint .el-icon {
    color: #409eff;
}

:deep(.el-form-item) {
    margin-bottom: 28px;
}

:deep(.el-form-item__label) {
    font-weight: 600;
    color: #303133;
}

.form-actions {
    margin-top: 40px;
    text-align: center;
}

.form-actions .el-button {
    min-width: 120px;
    margin: 0 12px;
}

@media (max-width: 768px) {
    .user-info-form {
        padding: 20px;
    }

    .form-actions .el-button {
        width: 100%;
        margin: 10px 0;
    }
}
</style>