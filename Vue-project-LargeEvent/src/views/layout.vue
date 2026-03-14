<template>
    <el-container class="layout-container">
        <el-aside width="200px" class="aside">
            <h2 class="menu-title">
                <el-icon>
                    <Promotion />
                </el-icon>
                文章管理系统
            </h2>
            <el-menu router>
                <el-menu-item index="/article/category">
                    <el-icon>
                        <Management />
                    </el-icon>
                    <span>文章分类</span>
                </el-menu-item>
                <el-menu-item index="/article/manage" class="active">
                    <el-icon>
                        <Promotion />
                    </el-icon>
                    <span>文章管理</span>
                </el-menu-item>
                <el-sub-menu>
                    <template #title>
                        <el-icon>
                            <UserFilled />
                        </el-icon>
                        <span>个人中心</span>
                    </template>
                    <el-menu-item index="/user/info">
                        <el-icon>
                            <User />
                        </el-icon>
                        <span>基本资料</span>
                    </el-menu-item>
                    <el-menu-item index="/user/avatar">
                        <el-icon>
                            <Crop />
                        </el-icon>
                        <span>更换头像</span>
                    </el-menu-item>
                    <el-menu-item index="/user/reSetPassword">
                        <el-icon>
                            <Lock />
                        </el-icon>
                        <span>修改密码</span>
                    </el-menu-item>
                </el-sub-menu>

                <el-menu-item index="/community">
                    <el-icon>
                        <ChatDotRound />
                    </el-icon>
                    <span>社区</span>
                </el-menu-item>
            </el-menu>
        </el-aside>
        <el-container>
            <el-header>
                <div class="logo">
                    <el-icon>
                        <homeFilled />
                    </el-icon>

                </div>
                
                <el-dropdown placement="bottom-end" class="custom-dropdown">
                    
                    <span class="el-dropdown-box">
                        <span class="el-dropdown-link">
                            <p>{{ username }}</p>
                        </span>
                        <el-avatar :src="userPic" :size="40">
                            <el-icon v-if="!userPic">
                                <User />
                            </el-icon>
                        </el-avatar>

                        <el-icon class="el-icon--right">
                            <CaretBottom />
                        </el-icon>
                    </span>
                    <template #dropdown>
                        <el-dropdown-menu class="wide-dropdown-menu" @command="handleCommand">
                            <el-dropdown-item command="profile" @click="handleResetInfo">
                                <span class="menu-item-content">
                                    <el-icon>
                                        <User />
                                    </el-icon>
                                    基本资料</span>
                            </el-dropdown-item>
                            <el-dropdown-item command="avatar" :icon="Camera" @click="handleResetAvatar">

                                <span class="menu-item-content">
                                    <el-icon>
                                        <Camera />
                                    </el-icon>
                                    更换头像</span>
                            </el-dropdown-item>
                            <el-dropdown-item command="password" :icon="Lock" @click="handleReSetPassword">

                                <span class="menu-item-content">
                                    <el-icon>
                                        <Lock />
                                    </el-icon>
                                    重置密码</span>
                            </el-dropdown-item>
                            <el-dropdown-item command="logout" :icon="SwitchButton" divided @click="handleLogout">

                                <span class="menu-item-content">
                                    <el-icon>
                                        <SwitchButton />
                                    </el-icon>
                                    退出登录</span>
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </el-header>


            <el-main>
                <div class="main-container">
                    <router-view></router-view>
                </div>
            </el-main>
            <el-footer>

            </el-footer>
        </el-container>
    </el-container>
</template>
<script setup>
import router from '@/router';
import { useTokenStore, } from '@/store/tokenStore.js'
import { userInfoStore } from '@/store/userInfo.js'
import { ElLoading, ElMessage } from 'element-plus'
import { onMounted ,ref, watch} from 'vue';


const userInfo = userInfoStore()
const userStore = useTokenStore()
// import { ref, computed } from 'vue'
// import { useRoute } from 'vue-router'
// import { Management, Promotion, UserFilled, User, Crop, Lock, Camera, SwitchButton, CaretBottom } from '@element-plus/icons-vue'

// const route = useRoute()
// const currentRoute = ref(route.path)

// // 判断个人中心是否激活
// const isUserCenterActive = computed(() => {
//     return ['/user/info', '/user/avatar', '/user/reSetPassword'].includes(route.path)
// })

// // 监听路由变化
// import { watch } from 'vue'
// watch(() => route.path, (newPath) => {
//     currentRoute.value = newPath
//     console.log(currentRoute.value)
// })
// 获取所有菜单项
const menuItems = document.querySelectorAll('.el-menu-item');
const userPic=ref(null)
const username=ref(null)
// 为每个菜单项添加点击事件
menuItems.forEach(item => {
    item.addEventListener('click', function () {
        // 先移除所有菜单项的active类
        menuItems.forEach(el => el.classList.remove('is-active'));
        // 为当前点击的菜单项添加active类
        this.classList.add('is-active');
    });
});
const showLoading = async () => {
    const loading = ElLoading.service({
        lock: true,
        text: '正在退出登录...',
        background: 'rgba(0, 0, 0, 0.7)',
    })
    await new Promise((resolve) => {
        setTimeout(() => {
            loading.close()  // 关闭加载动画
            resolve(true)
        }, 1000)
    })
}

const handleResetInfo=()=> {
    router.push('/user/info')
}

const handleResetAvatar=()=> {
    router.push('/user/avatar')
}

const handleReSetPassword=()=> {
    router.push('/user/reSetPassword')
}

const handleLogout=async()=> {
    userStore.removeToken()
    userInfo.removeUserInfo()  // 清除用户信息
    await showLoading()
    router.push('/login')
    ElMessage.success('退出登录成功')
}

const handleInit=()=>{
    userPic.value=userInfo.userPic
    username.value=userInfo.username
}

watch(() => userInfo.userPic, (newVal) => {
    userPic.value = newVal
})

watch(() => userInfo.username, (newVal) => {
    username.value = newVal
})

onMounted(() => {
    handleInit()
})

</script>
<style scoped>
.el-dropdown-box {
    width: 200px;
    display: flex;
    justify-content: space-around;

}
.layout-container {
    height: 100vh;
    width: 100vw;
    background-color: rgb(234, 234, 234);
}

.logo {
    font-size: 30px;
}

.aside {
    background-color: #000000;
    height: 100%;
}

.menu-title {
    height: 10%;
    text-align: center;
    font-style: italic;
    font-family: '宋体';
    color: #FFFFFF;
}

:deep(.el-menu-item.is-active) {
    background-color: #FFFFFF;
    color: #5d00ff;
}

.el-menu-item,
:deep(.el-sub-menu__title) {
    height: 60px;
    color: #FFFFFF;
    background-color: #000000;
    font-size: 16px;
    transition: all 0.5s ease;
}

.el-menu-item:hover,
:deep(.el-sub-menu__title):hover {
    background-color: #FFFFFF;
    color: #5d00ff;
    cursor: pointer;
}

.el-header {
    height: 80px;
    background-color: #ffffff;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.el-footer {
    height: 80px;
    background-color: #ffffff;
}

/* .el-dropdown {} */

.main-container {
    background-color: #ffffff;
    width: 100%;
}

.wide-dropdown-menu {
    width: 120px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    align-items: center;
    background-color: #000000;
}

.menu-item-content {
    font-size: 15px;
    transition: all 0.3s ease;
}
</style>