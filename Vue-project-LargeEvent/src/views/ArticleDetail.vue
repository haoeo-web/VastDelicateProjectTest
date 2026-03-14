<!-- ArticleDetail.vue -->
<template>
    <div class="article-detail">
        <!-- 文章图片（如果有的话） -->
        <div v-if="article.coverImg" class="article-image">
            <img :src="article.coverImg" alt="文章封面" class="cover-img" />
        </div>

        <!-- 更新时间 -->
        <div class="update-time">
            <el-icon>
                <Clock />
            </el-icon>
            <span>最后一次更新时间：{{ formatTime(article.updateTime) || '未知时间' }}</span>
        </div>

        <!-- 内容 -->
        <div class="article-content">
            {{ article.content }}
        </div>

        <!-- 统计信息 -->
        <div class="article-stats">
            <div class="stat-item">
                <el-icon>
                    <View />
                </el-icon>
                <span class="stat-label">浏览量：</span>
                <span class="stat-number">{{ article.viewCount || 0 }}</span>
            </div>
     
        </div>

        <!-- 评论区域 -->
        <div class="comments-section">
            <h3 class="comments-title">评论</h3>

            <!-- 顶级评论输入框 -->
            <div class="comment-input-area">
                <el-input v-model="TopNewComment" type="textarea" :rows="3" placeholder="写下你的评论..." resize="none"
                    maxlength="500" show-word-limit />
                <div class="comment-actions">
                    <el-button type="primary" @click="submitTopComment">发表评论</el-button>
                </div>
            </div>

            <!-- 评论列表 -->
            <div v-if="comments.length > 0" class="comments-list">
                <div v-for="comment in comments" :key="comment.comment.id" class="comment-item">
                    <div class="comment-header">
                        <el-avatar :src="comment.user.userPic || ''" :size="36" />
                        <div class="comment-user-info">
                            <span class="comment-username">{{ comment.user.username }}</span>
                            <span class="comment-time">{{ formatTime(comment.comment.createTime) }}</span>
                        </div>
                    </div>
                    <div class="comment-content">
                        {{ comment.comment.content }}
                    </div>
                    <div class="comment-actions">
                        <el-button text size="small" @click="replyToTopComment(comment)">
                            <el-icon>
                                <ChatDotSquare />
                            </el-icon>
                            回复
                        </el-button>
                        <!-- 评论输入框 -->
                        <div class="comment-input-area" 
                        v-if="comment.comment.id === currentReplyTopCommentId">

                            <el-input v-model="newComment" type="textarea" :rows="3" placeholder="写下你的评论..."
                                resize="none" maxlength="500" show-word-limit />
                            <div class="comment-actions">
                                <el-button type="primary" @click="submitComment">发表评论</el-button>
                                <el-button @click="handleSubmitCancel">取消</el-button>
                            </div>
                        </div>
                    </div>

                    <!-- 子评论区域 -->
                    <div v-if="comment.sonComments && comment.sonComments.length > 0" class="son-comments">
                        <div class="son-comments-title">
                            <el-icon>
                                <ChatLineRound />
                            </el-icon>
                            <span>回复 ({{ comment.sonComments.length }})</span>
                        </div>
                        <div v-for="sonComment in comment.sonComments" :key="sonComment.id" class="son-comment-item">
                            <div class="son-comment-header">
                                <el-avatar :src="sonComment.user.userPic || ''" :size="28" />
                                <div class="son-comment-user-info">
                                    <span class="son-comment-username">{{ sonComment.user.username }}</span>
                                    <span class="son-comment-time">{{ formatTime(sonComment.comment.createTime) }}</span>
                                </div>
                            </div>
                            <div class="son-comment-content">
                                {{ sonComment.comment.content }}
                            </div>
                            <div class="son-comment-actions">
                                <el-button text size="small" @click="replyToSonComment(sonComment)">
                                    <el-icon>
                                        <ChatDotSquare />
                                    </el-icon>
                                    回复
                                </el-button>
                                <!-- 评论输入框 -->
                                <div class="comment-input-area" v-if="sonComment.comment.id === currentReplyId">

                                    <el-input v-model="newComment" type="textarea" :rows="3" placeholder="写下你的评论..."
                                        resize="none" maxlength="500" show-word-limit />
                                    <div class="comment-actions">
                                        <el-button type="primary" @click="submitComment">发表评论</el-button>
                                        <el-button @click="handleSubmitCancel">取消</el-button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 无评论提示 -->
            <div v-else class="no-comments">
                <el-empty description="暂无评论，快来发表第一条评论吧！" :image-size="100" />
            </div>

        </div>
    </div>

</template>

<script setup>
import { ref, watch } from 'vue'
import { Clock, View, Star, ChatDotSquare, ChatLineRound, Top } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { addComment, getSonCommentList ,getTopCommentList } from '@/api/comment'
import { userInfoStore } from '@/store/userInfo.js'

// 获取用户信息
const userInfo = userInfoStore()

// 定义 props
const props = defineProps({
    article: {
        type: Object,
        required: true,
        default: () => ({})
    },
    currentComment: {
        type: Object,
        required: true,
        default: () => ({})
    }
})

// 响应式数据
const comments = ref([])
const articleId= ref(null)
const newComment = ref('')
const loading = ref(true)
const currentReplyId = ref(null)  // 当前打开回复框的子评论ID
const currentReplyTopCommentId = ref(null)  // 当前打开回复框的顶级评论ID
const currentSonComment_ParentId = ref(null)  // 当前打开回复框的子评论的父评论id
const TopNewComment = ref('')  // 顶级评论输入框内容

// 组件挂载时加载评论
const loadComments = async (commentData = null) => {
    try {
        loading.value = true
        const dataToUse = commentData || props.currentComment
        console.log('加载评论数据:', dataToUse)

        if (!dataToUse) {
            console.warn('评论数据为空')
            comments.value = []
            articleId.value = null
            return
        }

        // 确保comments是数组
        const commentsData = dataToUse.comments
        if (!commentsData) {
            console.warn('comments数据为空')
            comments.value = []
        } else if (Array.isArray(commentsData)) {
            comments.value = commentsData
        } else {
            console.warn('comments不是数组，进行转换')
            comments.value = [commentsData]
        }

        articleId.value = dataToUse.articleId

        console.log('加载的评论:', comments.value)
        console.log('文章ID:', articleId.value)

    } catch (error) {
        console.error('加载评论失败:', error)
        ElMessage.error('加载评论失败')
    } finally {
        loading.value = false
    }

    // 加载子评论
    await loadSonComments()
}

// 更新评论列表
const updateComments = async () => {
    const TopComments = await getTopCommentList(articleId.value)
    comments.value = TopComments// 更新父评论列表
    await loadSonComments()// 加载子评论列表
    
}
// // 加载子评论列表
const loadSonComments = async () => {
    if(!loading.value){

         try {
        for (let i = 0; i < comments.value.length; i++) {
            const sonComments = await getSonCommentList(comments.value[i].comment.id)
            console.log(sonComments)
            if (sonComments.length > 0) {
                    comments.value[i].sonComments = sonComments
            }else{
                comments.value[i].sonComments = []
            }
            
        }
    } 
    catch (error) {
        console.error('加载子评论失败:', error)
        ElMessage.error('加载子评论失败')
    }
 }
   
}

// 提交顶级评论
const submitTopComment = async () => {
    if (!TopNewComment.value.trim()) {
        ElMessage.warning('请输入评论内容')
        return
    }

    try {
        
        const commentData = {
            articleId: props.article.id,
            content: TopNewComment.value.trim(),
            userId: userInfo.id,
        }
        console.log(commentData)

        await addComment(commentData)
        ElMessage.success('评论发表成功')
        TopNewComment.value = ''
        await updateComments()  // 更新评论
        handleSubmitCancel()// 关闭弹窗
    } catch (error) {
        console.error('发表评论失败:', error)
        ElMessage.error('发表评论失败')
    }
}
// 提交评论
const submitComment = async () => {
    if (!newComment.value.trim()) {
        ElMessage.warning('请输入评论内容')
        return
    }

    try {
        const commentData = {
            articleId: props.article.id,
            content: newComment.value.trim(),
            parentId: currentSonComment_ParentId.value,
            userId: userInfo.id,
        }
        console.log(commentData)

        await addComment(commentData)
        ElMessage.success('评论发表成功')
        newComment.value = ''
        await updateComments()  // 更新评论
        handleSubmitCancel()// 关闭弹窗
    } catch (error) {
        console.error('发表评论失败:', error)
        ElMessage.error('发表评论失败')
    }
}

// 回复评论方法
const replyToTopComment = (comment) => {
    currentReplyId.value = null
    currentReplyTopCommentId.value = comment.comment.id
    currentSonComment_ParentId.value = comment.comment.id
    // 这里可以实现回复功能
    newComment.value = `@${comment.user.username}:`
}
// 回复子评论方法
const replyToSonComment = (sonComment) => {
    currentReplyTopCommentId.value = null
    currentReplyId.value = sonComment.comment.id
    currentSonComment_ParentId.value = sonComment.comment.parentId
    // 这里可以实现回复功能
    newComment.value = `@${sonComment.user.username}:`

}
// 取消回复评论
const handleSubmitCancel = () => {
    newComment.value = ''
    TopNewComment.value = ''

    currentReplyId.value = null
    currentReplyTopCommentId.value = null

    currentSonComment_ParentId.value = null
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

watch(() => props.currentComment, async (newComment) => {
    if (newComment && newComment.articleId) {
        // 添加条件判断，避免重复加载相同数据
        if (articleId.value === newComment.articleId) {
            console.log('文章ID相同，跳过加载')
            return
        }
        comments.value = []
        articleId.value = null
        // 加载新评论
        await loadComments(newComment)
    }
}, {
    deep: true,
    immediate: true  // 组件挂载时立即执行
})

</script>

<style scoped>
.article-detail {
    padding: 20px;
    line-height: 1.6;
}

/* 文章图片 */
.article-image {
    margin-bottom: 16px;
    text-align: center;
}

.cover-img {
    max-width: 100%;
    max-height: 400px;
    border-radius: 8px;
    object-fit: cover;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 更新时间 */
.update-time {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    color: #666;
    margin-bottom: 16px;
    padding: 8px 12px;
    background-color: #f8f9fa;
    border-radius: 6px;
}

.update-time .el-icon {
    color: #409eff;
}

/* 文章内容 */
.article-content {
    font-size: 16px;
    color: #2c3e50;
    line-height: 1.8;
    margin-bottom: 24px;
    padding: 16px;
    background-color: #fafafa;
    border-radius: 8px;
    white-space: pre-wrap;
    word-break: break-word;
}

/* 统计信息 */
.article-stats {
    display: flex;
    gap: 24px;
    padding: 16px;
    background-color: #f8f9fa;
    border-radius: 8px;
    border-top: 1px solid #eaeaea;
    margin-bottom: 32px;
}

.stat-item {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #666;
}

.stat-item .el-icon {
    color: #909399;
}

.stat-label {
    font-size: 14px;
}

.stat-number {
    font-size: 16px;
    font-weight: 600;
    color: #333;
}

/* 评论区域样式 */
.comments-section {
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid #eaeaea;
}

.comments-title {
    font-size: 20px;
    font-weight: 600;
    color: #333;
    margin-bottom: 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid #eee;
}

.comment-input-area {
    margin-bottom: 24px;
}

.comment-actions {
    display: flex;
    justify-content: flex-end;
    margin-top: 12px;
    gap: 12px;
}

.comments-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.comment-item {
    padding: 20px;
    background-color: #fafafa;
    border-radius: 8px;
    border: 1px solid #eaeaea;
    transition: all 0.3s ease;

}

.comment-item:last-child {
    margin-bottom: 100px;
}

.comment-item:hover {
    background-color: #f8f9fa;
    border-color: #409eff;
    box-shadow: 10px 10px 8px rgba(0, 0, 0, 0.182);
}

.comment-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
}

.comment-user-info {
    display: flex;
    flex-direction: column;
}

.comment-username {
    font-weight: 600;
    color: #333;
    font-size: 14px;
}

.comment-time {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
}

.comment-content {
    color: #555;
    line-height: 1.6;
    margin-bottom: 12px;
    padding-left: 48px;
    font-size: 14px;
}

.comment-actions {
    display: flex;
    gap: 16px;
    padding-left: 48px;
}

/* 子评论样式 */
.son-comments {
    margin-top: 16px;
    padding: 16px;
    background-color: #f8f9fa;
    border-radius: 8px;
    border-left: 3px solid #409eff;
}

.son-comments-title {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px dashed #ddd;
    font-size: 14px;
    color: #666;
    font-weight: 500;
}

.son-comments-title .el-icon {
    color: #409eff;
}

.son-comment-item {
    padding: 12px;
    margin-bottom: 10px;
    background-color: white;
    border-radius: 6px;
    border: 1px solid #eaeaea;
    transition: all 0.2s ease;
}

.son-comment-item:last-child {
    margin-bottom: 0;
}

.son-comment-item:hover {
    background-color: #fcfcfc;
    border-color: #a9a9a9;
}

.son-comment-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;
}

.son-comment-user-info {
    display: flex;
    flex-direction: column;
}

.son-comment-username {
    font-weight: 500;
    color: #555;
    font-size: 13px;
}

.son-comment-time {
    font-size: 11px;
    color: #999;
    margin-top: 1px;
}

.son-comment-content {
    color: #666;
    line-height: 1.5;
    font-size: 13px;
    margin-bottom: 8px;
    padding-left: 38px;
}

.son-comment-actions {
    display: flex;
    gap: 12px;
    padding-left: 38px;
}

.son-comment-actions .el-button {
    font-size: 12px;
    padding: 2px 6px;
}

.no-comments {
    text-align: center;
    padding: 40px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
    .article-detail {
        padding: 16px;
    }

    .article-content {
        font-size: 15px;
        padding: 12px;
    }

    .article-stats {
        flex-wrap: wrap;
        gap: 16px;
    }

    /* 评论区域响应式 */
    .comment-item {
        padding: 16px;
    }

    .comment-content,
    .comment-actions {
        padding-left: 0;
    }

    .comment-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
    }

    /* 子评论响应式 */
    .son-comments {
        padding: 12px;
        margin-top: 12px;
    }

    .son-comment-item {
        padding: 10px;
    }

    .son-comment-content,
    .son-comment-actions {
        padding-left: 32px;
    }

    .son-comment-header {
        gap: 8px;
    }
}
</style>