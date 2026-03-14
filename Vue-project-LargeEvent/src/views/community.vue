<!-- Community.vue -->
<script setup>
import { ref, onMounted } from 'vue'
import {
    ChatDotRound, Search, User, Clock, ChatDotSquare,
    View, Star, Promotion, Message, Document
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { getArticleCategoryList, getPostByPage, getArticleDetail, likeCount, viewCount } from '@/api/article'
import { getTopCommentList } from '@/api/comment'
import ArticleDetail from './ArticleDetail.vue'

// 响应式数据
const articles = ref([
    // {
    //     categoryId: 5,
    //     categoryName: "文化强国",
    //     id: 1,
    //     index: 1,
    //     title: '东风19号',
    //     content: '中国科技太厉害了',
    //     coverImg: 'http://localhost:8080/s',
    //     state: '已发布',
    //     createUser: 5,
    //     updateTime: "2025-11-05 18:18:16"
    // }
])
const loading = ref(false)
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(3)
const total = ref(0)
const articleDetailVisible = ref(false)
const currentArticle = ref(null)
const currentComment = ref({
    articleId: null,
    comments: []
})

// 安全获取数组长度
const getArticlesLength = () => {
    return articles.value && Array.isArray(articles.value) ? articles.value.length : 0
}

//获取文章列表
const initArticles = async () => {
    let params = {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
    }
    let result = await getPostByPage(params)
    articles.value = result.items
    total.value = result.total
}

//每页大小切换
const handleSizeChange = (size) => {
    pageSize.value = size
    pageNum.value = 1 // 切换分页大小时回到第一页
    initArticles()
}

//每页切换
const handleCurrentChange = async (currentPage) => {
    console.log(currentPage)
    pageNum.value = currentPage
    await initArticles()
    //滑动到顶部
    const container = document.querySelector('.el-main')
    if (container) {
        container.scrollTo({
            top: 0,
            behavior: 'smooth'
        })
    }
}

// 文章卡片点击事件
const handleArticleClick = async (articleId) => {
    // 文章浏览量统计
    try {
        await viewCount(articleId)
        //刷新
        await initArticles()
    } catch (error) {
        console.log(error)
        ElMessage.error('文章浏览量统计失败')
    }

    // 获取文章详情
    try {
        let result = await getArticleDetail(articleId)
        currentArticle.value = result

        let CommentResult = await getTopCommentList(articleId)
        const currentCommentModel = {
            articleId: articleId,
            comments: CommentResult || []
        }
        currentComment.value = currentCommentModel
        console.log(currentComment.value)
    } catch (error) {
        console.log(error)
        ElMessage.error('获取文章详情失败')
    }
    articleDetailVisible.value = true
}

// 格式化时间方法
const formatTime = (time) => {
    if (!time) return '刚刚'
    try {
        const date = new Date(time)
        const now = new Date()
        const diffMs = now - date//时间差的毫秒数
        const diffMins = Math.floor(diffMs / (1000 * 60))
        const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
        const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))

        if (diffMins < 1) return '刚刚'
        if (diffMins < 60) return `${diffMins}分钟前`
        if (diffHours < 24) return `${diffHours}小时前`
        if (diffDays < 7) return `${diffDays}天前`

        return time
    } catch (error) {
        console.error('格式化时间失败:', error)
        return time
    }
}

// 生命周期
onMounted(() => {
    initArticles()
})
</script>

<template>
    <div class="community-container">
        <!-- 页面标题和搜索 -->
        <div class="page-header">
            <h1 class="page-title">
                <el-icon>
                    <ChatDotRound />
                </el-icon>
                社区讨论
            </h1>
        </div>

        <!-- 文章列表 -->
        <div class="articles-container">
            <!-- 空状态 -->
            <el-empty v-if="getArticlesLength() === 0" description="暂无文章" :image-size="200" />

            <!-- 文章卡片列表 -->
            <div v-else class="articles-list">
                <div v-for="item in articles" :key="item.article.id" class="article-card"
                    @click="handleArticleClick(item.article.id)">
                    <!-- 文章头信息 -->
                    <div class="article-header">
                        <div class="author-info">
                            <el-avatar :src="item.user.userPic" :size="40" class="author-avatar">
                                <!-- <el-icon>
                                    <User />
                                </el-icon> -->
                            </el-avatar>
                            <div class="author-details">
                                <div class="author-name"></div>
                                <div class="article-time">
                                    <el-icon>
                                        <Clock />
                                    </el-icon>
                                    <div>作者：{{ item.user.username }}</div><br>
                                    <div>创建时间：{{ formatTime(item.article.createTime) }}</div>
                                    <div>{{ item.article.state }}</div>
                                </div>
                            </div>
                        </div>
                        <el-tag type="primary" size="small" class="category-tag">
                            {{ item.category.categoryName }}
                        </el-tag>
                    </div>

                    <!-- 文章内容 -->
                    <div class="article-content">
                        <h3 class="article-title">{{ item.article.title }}</h3>
                        <div class="article-preview">
                            <el-icon>
                                <Document />
                            </el-icon>
                            {{ item.article.content && item.article.content.length > 10 ?
                                item.article.content.substring(0, 11)
                                + '...' : item.article.content }}
                        </div>
                        <div v-if="item.article.coverImg" class="article-cover">
                            <el-image :src="item.article.coverImg" fit="cover" class="cover-image" />
                        </div>
                    </div>

                    <!-- 文章统计信息 -->
                    <div class="article-stats">
                        <div class="stat-item">
                            <el-icon>
                                <View />
                            </el-icon>
                            <span>{{ item.article.viewCount || 0 }} 浏览</span>
                        </div>
                        <!-- <div class="stat-item">
                            <el-icon>
                                <Star />
                            </el-icon>
                            <span>{{ item.article.likeCount || 0 }} 点赞</span>
                        </div> -->
                    </div>
                </div>
            </div>

            <!-- 分页 -->
            <div v-if="getArticlesLength() > 0" class="pagination-container">
                <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :total="total"
                    :page-sizes="[3, 6, 10]" layout="total, sizes, prev, pager, next, jumper"
                    @size-change="handleSizeChange" @current-change="handleCurrentChange" />
            </div>
        </div>

        <!-- 文章详情弹窗 -->
        <el-dialog v-model="articleDetailVisible" :title="currentArticle?.title" width="80%" :show-close="true"
            class="custom-dialog">
            <ArticleDetail v-if="currentArticle" :article="currentArticle" :currentComment="currentComment" />
        </el-dialog>
    </div>
</template>

<style scoped>
:deep(.custom-dialog) {
    transform: translateY(-100px);
    /* 往上移动屏幕高度的10% */
}

.community-container {
    padding: 20px;
    min-height: calc(100vh - 80px);
}

.page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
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

.search-bar {
    display: flex;
    gap: 12px;
    width: 400px;
}

.articles-container {
    min-height: 500px;
}

.loading-container {
    padding: 40px;
}

.articles-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.article-card {
    background: white;
    border-radius: 12px;
    padding: 24px;
    cursor: pointer;
    transition: all 0.3s ease;
    border: 1px solid #e4e7ed;
}

.article-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 6px 24px rgba(0, 0, 0, 0.1);
    border-color: #409eff;
}

.article-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
}

.author-info {
    display: flex;
    align-items: center;
    gap: 12px;
}

.author-avatar {
    flex-shrink: 0;
}

.author-details {
    display: flex;
    flex-direction: column;
}

.author-name {
    font-weight: 600;
    color: #303133;
    font-size: 16px;
}

.article-time {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
}

.category-tag {
    flex-shrink: 0;
}

.article-content {
    margin-bottom: 16px;
}

.article-title {
    font-size: 20px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 12px 0;
    line-height: 1.4;
}

.article-preview {
    color: #606266;
    line-height: 1.6;
    margin-bottom: 16px;
    font-size: 14px;
}

.article-cover {
    margin-top: 50px;
    width: 300px;
}

.cover-image {
    width: 100%;
    border-radius: 8px;
    object-fit: cover;
}

.article-stats {
    display: flex;
    gap: 24px;
    padding: 16px 0;
    border-top: 1px solid #e4e7ed;
    border-bottom: 1px solid #e4e7ed;
    margin-bottom: 16px;
}

.stat-item {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #909399;
    font-size: 14px;
}

.pagination-container {
    display: flex;
    justify-content: center;
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid #e4e7ed;
}

@media (max-width: 768px) {
    .page-header {
        flex-direction: column;
        align-items: stretch;
        gap: 16px;
    }

    .search-bar {
        width: 100%;
    }

    .article-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 12px;
    }

    .category-tag {
        align-self: flex-start;
    }
}
</style>