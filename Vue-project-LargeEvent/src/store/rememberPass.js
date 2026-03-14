// store/rememberPass.js
import { ref } from 'vue'
import { defineStore } from 'pinia'
import Cookies from 'js-cookie'

export const remenberPassStore = defineStore('rememberPass', () => {
    const username = ref(null)
    const password = ref(null)

    // 设置记住的用户信息
    const set = (value) => {
        username.value = value.username
        password.value = value.password
    }

    // 清除记住的用户信息
    const remove = () => {
        username.value = null
        password.value = null
    }

    return {
        username,
        password,
        set,
        remove
    }
},
    {
        persist: {
            storage: {
                // 序列化：将 Store 状态对象转换为字符串以便存储到 Cookies
                setItem: (key, value) => {
                    // value 是 Pinia 自动序列化的字符串，包含了所有 state
                    const storeData = JSON.parse(value)

                    // 提取我们需要持久化的字段
                    const dataToSave = {
                        username: storeData.state.username,
                        password: storeData.state.password
                    }

                    // 将精简后的数据序列化为 JSON 字符串，存储到 Cookies
                    Cookies.set(key, JSON.stringify(dataToSave), {
                        expires: 7, // 7天过期
                        sameSite: 'strict'
                    })
                },

                // 反序列化：从 Cookies 读取字符串并转换回 Store 状态对象
                getItem: (key) => {
                    try {
                        const cookieData = Cookies.get(key)
                        if (cookieData) {
                            // 解析 Cookies 中的 JSON 字符串
                            const parsedData = JSON.parse(cookieData)

                            // 构建符合 Pinia 格式的状态对象
                            return JSON.stringify({
                                state: {
                                    username: parsedData.username,
                                    password: parsedData.password
                                }
                            })
                        }
                    } catch (error) {
                        console.error('解析 Cookies 数据失败:', error)
                    }
                    return null
                },

                removeItem: (key) => {
                    Cookies.remove(key)
                }
            }
        }
    })