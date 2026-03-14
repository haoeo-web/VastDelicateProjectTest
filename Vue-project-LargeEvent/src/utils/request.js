import router from '@/router'
import { useTokenStore } from '@/store/tokenStore'
import axios from 'axios'
import { ElMessage } from 'element-plus'

let instance = axios.create({
    baseURL: 'http://localhost:8082'
})
instance.interceptors.request.use(
    config => {
        console.log('完整URL:', config.baseURL + config.url)
        const tokenStore = useTokenStore()
        if (tokenStore) {
            config.headers.Authorization = tokenStore.token
        }

        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
instance.interceptors.response.use(
    response => {
        // 检查 response 是否存在
        if (!response) {
            return Promise.reject(new Error('响应为空'))
        }

        // 检查状态码
        if (response.status === 200) {
            // 根据你的API结构调整
            if (response.data.code === 0) {
                return response.data
            } else {
                // API业务错误
                const errorMsg = response.data.msg? response.data.msg : '请求失败'
                ElMessage.error(errorMsg)
                return Promise.reject(new Error(errorMsg))
            }
        } else {
            // HTTP错误
            ElMessage.error(`请求失败: ${response.status}`)
            return Promise.reject(new Error(`HTTP错误: ${response.status}`))
        }
    },
    error => {
        // 网络错误或服务器无响应
        console.error('请求错误:',error)

        if (!error.response) {
            router.push('/login')
            // 网络错误或服务器无响应
            ElMessage.error('网络错误，请检查网络连接')
        } else {
            // 服务器有响应但状态码不是200
            const status = error.response.status
            let message = '请求失败'
            console.error(status)
            switch (status) {
                case 401:
                    message = '请登录'
                    // 可以跳转到登录页
                    router.push('/login')
                    break
                case 403:
                    message = '拒绝访问'
                    break
                case 404:
                    message = '请求的资源不存在'
                    break
                case 500:
                    message = '服务器内部错误'
                    break
                default:
                    message = `请求失败: ${status}`
            }

            ElMessage.error(message)
        }

        return Promise.reject(error)
    }
)
export default instance