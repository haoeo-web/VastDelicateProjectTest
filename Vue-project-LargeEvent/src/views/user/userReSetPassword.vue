<template>
    <div class="reset-password-container">
        <!-- 页面标题 -->
        <div class="page-header">
            <h2 class="page-title">
                <el-icon>
                    <Lock />
                </el-icon>
                修改密码
            </h2>
        </div>

        <!-- 修改密码表单 -->
        <el-card class="password-card">
            <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="120px"
                class="password-form">
                <!-- 原密码 -->
                <el-form-item label="原密码" prop="oldPass">
                    <el-input v-model="passwordForm.oldPass" type="password" placeholder="请输入原密码" show-password
                        clearable />
                </el-form-item>

                <!-- 新密码 -->
                <el-form-item label="新密码" prop="newPass">
                    <el-input v-model="passwordForm.newPass" type="password" placeholder="请输入新密码" show-password
                        clearable />
                </el-form-item>

                <!-- 确认新密码 -->
                <el-form-item label="确认新密码" prop="reNewPass">
                    <el-input v-model="passwordForm.reNewPass" type="password" placeholder="请再次输入新密码"
                        show-password clearable />
                </el-form-item>

                <!-- 操作按钮 -->
                <el-form-item class="form-actions">
                    <el-button type="primary" @click="handleSubmit" :loading="submitting" icon="Check">
                        确认修改
                    </el-button>
                    <el-button @click="handleReset" :disabled="submitting" icon="Refresh">
                        重置
                    </el-button>
                </el-form-item>
            </el-form>
        </el-card>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { updatePassword } from '@/api/userService'
import { ElLoading, ElMessage } from 'element-plus'
import router from '@/router';
const passwordFormRef = ref()
const submitting = ref(false)
import { useTokenStore, } from '@/store/tokenStore.js'
import { userInfoStore } from '@/store/userInfo.js'
const tokenStore = useTokenStore()
const userInfo = userInfoStore()

// 页面加载时，检查是否有token，如果有，则自动登录
// 密码表单数据
const passwordForm = reactive({
    oldPass: '',
    newPass: '',
    reNewPass: ''
})

const clearPasswordForm = () => {
    passwordForm.oldPass = ''
    passwordForm.newPass = ''
    passwordForm.reNewPass = ''
}


// 表单验证规则
const validateOldPassword = (rule, value, callback) => {
    if (!value || value.trim() === '') {
        callback(new Error('请输入原密码'))
    } else {
        callback()
    }
}

const validateNewPassword = (rule, value, callback) => {
    if (!value || value.trim() === '') {
        callback(new Error('请输入新密码'))
    } else if (value.length < 2) {
        callback(new Error('密码至少2个字符'))
    } else if (value.length > 16) {
        callback(new Error('密码不能超过16个字符'))
    } else {
        callback()
    }
}

const validateConfirmPassword = (rule, value, callback) => {
    if (!value || value.trim() === '') {
        callback(new Error('请再次输入新密码'))
    } 
    else if (value.length < 2) {
        callback(new Error('密码至少2个字符'))
    } else if (value.length > 16) {
        callback(new Error('密码不能超过16个字符'))
    } else if (value !== passwordForm.newPass) {
        callback(new Error('两次输入的密码不一致'))
    } else {
        callback()
    }
}

const passwordRules = reactive({
    oldPass: [{
        required: true,
        validator: validateOldPassword,
        trigger: 'blur'
    }],
    newPass: [{
        required: true,
        validator: validateNewPassword,
        trigger: 'blur'
    }],
    reNewPass: [{
        required: true,
        validator: validateConfirmPassword,
        trigger: 'blur'
    }]
})





const handleSubmit = async() => {
    // 提交密码修改
    passwordFormRef.value.validate(async (valid) => {
        if (!valid) {
            return
        }

        try {
        submitting.value = true
        const formData = new FormData();
        formData.append('oldPass', passwordForm.oldPass);
        formData.append('newPass', passwordForm.newPass);
        formData.append('reNewPass', passwordForm.reNewPass);
        await showLoading()//模拟提交等待效果
        await updatePassword(formData)
        ElMessage.success('密码修改成功，请重新登录')
        clearPasswordForm()
        tokenStore.removeToken()
        userInfo.removeUserInfo()  // 清除用户信息
        router.push('/login')
        submitting.value = false
        }catch (err) {
            clearPasswordForm()
            submitting.value = false
            console.log(err)
            ElMessage.error('密码修改失败，请稍后再试')
        }

    })
}

const handleReset = () => {
    // 重置表单
    clearPasswordForm()
    passwordFormRef.value.resetFields()

}
// 模拟提交等待效果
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
.reset-password-container {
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

.password-card {
    max-width: 800px;
    margin: 0 auto;
    border-radius: 12px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.password-form {
    padding: 30px;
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
    .password-form {
        padding: 20px;
    }

    .form-actions .el-button {
        width: 100%;
        margin: 10px 0;
    }
}
</style>