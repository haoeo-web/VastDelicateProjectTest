<template>
  <el-row class="loginPage">
    <el-col :span="24" class="loginAndRegister">
      <!-- 登录表单 -->
      <el-form ref="loginFormRef" style="max-width: 800px" :model="loginForm" status-icon :rules="loginRules"
        label-width="auto" class="demo-ruleForm" v-show="isLogin">
        <div class="title">登录</div>

        <el-form-item prop="username">
          <el-input prefix-icon="User" v-model="loginForm.username" type="text" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input prefix-icon="Lock" v-model="loginForm.password" type="password" autocomplete="off" />
        </el-form-item>
       
        <el-form-item>
          <div class="button">
            <el-button type="primary" @click="submitLoginForm(loginFormRef)">
              登录
            </el-button>
            <el-button @click="resetLoginForm(loginFormRef)">重置</el-button>
          </div>
        </el-form-item>
        <el-form-item>
          <el-link type="info" underline="none" class="registerLink" @click="toggleForm(); clearUserMessage()">
            注册->
          </el-link>
        </el-form-item>
      </el-form>

      <!-- 注册表单 -->
      <el-form ref="registerFormRef" style="max-width: 600px" :model="registerForm" status-icon :rules="registerRules"
        label-width="auto" class="demo-ruleForm" v-show="!isLogin">
        <div class="title">注册</div>

        <el-form-item prop="username" prefix-icon="User">
          <el-input prefix-icon="User" v-model="registerForm.username" type="text" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="registerForm.password" type="password" autocomplete="off" prefix-icon="Lock" />
        </el-form-item>
        <el-form-item prop="checkPass">
          <el-input v-model="registerForm.checkPass" type="password" autocomplete="off" prefix-icon="Lock" />
        </el-form-item>
        <el-form-item>
          <div class="button">
            <el-button type="primary" @click="submitRegisterForm(registerFormRef)">
              注册
            </el-button>
            <el-button @click="resetRegisterForm(registerFormRef)">重置</el-button>
          </div>
        </el-form-item>
        <el-form-item>
          <el-link type="info" underline="none" class="loginLink" @click="toggleForm(); clearUserMessage()">
            <-登录 </el-link>
        </el-form-item>
      </el-form>
    </el-col>
  </el-row>
</template>

<script lang="ts" setup>
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

import { register, login, userInfo } from '@/api/userService'
import { useTokenStore } from '@/store/tokenStore.js'
import { userInfoStore } from '@/store/userInfo.js'

// 表单引用
const loginFormRef = ref<FormInstance>()
const registerFormRef = ref<FormInstance>()

// 状态变量
const isRemember = ref(false)
const isLogin = ref(true)

// Store 实例
const router = useRouter()
const tokenStore = useTokenStore()
const InfoStore = userInfoStore()
// const remenberPass = remenberPassStore()

// 表单数据
let loginForm = reactive({
  username: '',
  password: '',
})

let registerForm = reactive({
  username: '',
  password: '',
  checkPass: '',
})

// 计算属性
// const rememberedUsername = computed(() => remenberPass.username)
// const rememberedUserPass = computed(() => remenberPass.password)


// 切换登录/注册表单
const toggleForm = () => {
  isLogin.value = !isLogin.value
}

// 验证函数 - 用户名
const validateUser = (rule: any, value: string, callback: any) => {
  if (!value || value.trim() === '') {
    return callback(new Error('请输入用户名'))
  }
  if (value.length < 2) {
    return callback(new Error('用户名至少2个字符'))
  } else if (value.length > 16) {
    return callback(new Error('用户名不能超过16个字符'))
  } else {
    return callback()
  }
}

// 验证函数 - 密码
const validatePass = (rule: any, value: String, callback: any) => {
  if (value === '') {
    callback(new Error('请输入密码'))
  } else if (value.length < 2) {
    callback(new Error('密码至少2个字符'))
  } else {
    callback()
  }
}

// 验证函数 - 确认密码
const validatePass2 = (rule: any, value: any, callback: any, form: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error("两次密码不匹配！"))
  } else {
    callback()
  }
}

// 验证规则
const loginRules = reactive<FormRules<typeof loginForm>>({
  username: [{ validator: validateUser, trigger: 'change' }],
  password: [{ validator: validatePass, trigger: 'change' }],
})

const registerRules = reactive<FormRules<typeof registerForm>>({
  username: [{ validator: validateUser, trigger: 'change' }],
  password: [{ validator: validatePass, trigger: 'change' }],
  checkPass: [{
    validator: (rule, value, callback) => validatePass2(rule, value, callback, registerForm),
    trigger: 'change'
  }],
})

// 登录表单提交
const submitLoginForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (valid) {
      tokenStore.removeToken()
      InfoStore.removeUserInfo()
      const loginResult = await login(loginForm)

      // 保存token
      tokenStore.setToken(loginResult.data)

      const userInfoResult = await userInfo()

      // 保存用户信息
      InfoStore.setUserInfo(userInfoResult.data)

      // if (isRemember.value) {
      //   const rememberPassResult = {
      //     username: userInfoResult.data.username,
      //     password: userInfoResult.data.password
      //   }
      //   remenberPass.set(rememberPassResult)
      // } else {
      //   remenberPass.remove()
      // }

      // 跳转到首页
      router.push('/')

    } else {
      ElMessage.error('登录err')
    }
  })
}

// 注册表单提交
const submitRegisterForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (valid) {
      console.log(registerForm)

      const registerResult = await register(registerForm)

      console.log(registerResult)

    } else {
      ElMessage.error('注册err')
    }
  })
}

// 重置登录表单
const resetLoginForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return
  formEl.resetFields()
}

// 重置注册表单
const resetRegisterForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return
  formEl.resetFields()
}

// 清除用户输入信息
const clearUserMessage = () => {
  loginForm.username = ''
  loginForm.password = ''
  registerForm.username = ''
  registerForm.password = ''
  registerForm.checkPass = ''
}
</script>

<style scoped>
.demo-ruleForm {
  border: 2px solid #545353;
  padding: 80px 100px;
  width: 20%;
  background-color: #ffffffdc;
  transition: all 0.3s ease;
}

.demo-ruleForm:hover {
  background-color: #ffffff;
  box-shadow: 20px 20px 10px #000000;
  border-radius: 40px;
  transform: scale(1.04);
}

.title {
  font-size: 40px;
  font-weight: bold;
  text-align: center;
  padding-bottom: 30px;
  color: #333;
}

.el-form-item {
  padding-top: 20px;
}

:deep(.el-form-item__label) {
  font-size: 15px;
  color: #000000;
  font-weight: 500;
}

.button {
  width: 100%;
  text-align: center;
  padding-top: 10px;
}

.button .el-button {
  width: 35%;
  margin: 0 20px;
  font-size: 16px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.button .el-button:hover {
  box-shadow: 2px 2px 5px #000000;
}

.loginPage {
  height: 100vh;
  width: 100%;
  background: linear-gradient(135deg, #3d80f2, #8c51f3);
}

.el-form-item__content .el-link:nth-child(1) {

  transition: all 0.3s ease;
  display: block;
  /* width: 20%; */
  height: 20%;
  margin: 0 auto;
}
.el-form-item__content .el-link:nth-child(1):hover {
  color: #795151;
}
.loginAndRegister {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.registerLink,
.loginLink {
  display: block;
  text-align: center;
  width: 100%;
  font-size: 14px;
}

:deep(.el-input) {
  font-size: 14px;
}

:deep(.el-button) {
  font-size: 14px;
  font-weight: 500;
}

:deep(.remember .el-form-item__content) {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>