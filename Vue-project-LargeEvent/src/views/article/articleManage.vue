<template>
    <el-card>
        <template #header>
            <span>文章管理</span>
        </template>
        <el-form inline>
            <el-form-item label="文章标题：">
                <el-select placeholder="选择分类" v-model="categoryId" style="width: 150px">
                    <el-option v-for="item in categorys" :key="item.id" :value="item.id" :label="item.categoryName">
                        <span style="float: left">{{ item.index }}</span>
                        <span style="
          float: right;
          color: var(--el-text-color-secondary);
          font-size: 13px;
        ">
                            {{ item.categoryName }}
                        </span>
                    </el-option>
                </el-select>
            </el-form-item>

            <el-form-item label="文章状态：">
                <el-select placeholder="选择状态" v-model="state" style="width: 100px">
                    <el-option v-for="item in states" :key="item.value" :value="item.value" :label="item.label">

                    </el-option>
                </el-select>
            </el-form-item>

            <el-form-item>
                <el-button type="primary" @click="handleSearch">搜索</el-button>
                <el-button @click="handleReset">重置</el-button>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" @click="visibleDrawer = true">添加文章</el-button>
            </el-form-item>

            <el-table :data="articles" style="width: 100%">
                <el-table-column prop="index" label="序号" width="55" />
                <el-table-column prop="title" label="标题" width="220" />
                <el-table-column prop="categoryName" label="分类" width="220" />
                <el-table-column prop="createTime" label="发表时间" width="220" />
                <el-table-column prop="state" label="状态" width="220" />
                <el-table-column label="操作" width="200">
                    <template #default="{ row }">
                        <el-button type="primary" circle @click="showDialog(row)">
                            <el-icon>
                                <Edit />
                            </el-icon>
                        </el-button>
                        <el-button type="danger" circle @click="deleteArticle(row)">
                            <el-icon>
                                <Delete />
                            </el-icon>
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-form>
        <el-drawer v-model="visibleDrawer" title="添加文章" direction="rtl" size="50%">
            <el-form :model="articleModel" label-width="100px">
                <el-form-item label="文章标题">
                    <el-input v-model="articleModel.title" placeholder="请输入文章标题"></el-input>
                </el-form-item><br>
                <el-form-item label="文章分类">
                    <el-select v-model="articleModel.categoryId" placeholder="选择分类" style="width: 240px">
                        <el-option v-for="item in categorys" :key="item.id" :label="item.categoryName"
                            :value="item.id" />
                    </el-select>
                </el-form-item><br>
                <el-form-item label="文章封面">
                    <div class="update-cover-img">
                        <el-upload class="avatar-uploader" action="http://localhost:8082/upload" :show-file-list="false"
                            name="file" :headers="{ 'Authorization': tokenStore.token }"
                            :on-success="articleImgUploadSuccess">
                            <img v-if="articleModel.coverImg" :src="articleModel.coverImg" class="avatar" />
                            <el-icon v-else class="avatar-uploader-icon">
                                <Plus />
                            </el-icon>
                        </el-upload>
                    </div>
                </el-form-item><br>
                <el-form-item label="文章内容">
                    <div class="quill-container">
                        <quill-editor theme="snow" v-model:content="articleModel.content" :placeholder='请输入文章内容'
                            content-type="html"></quill-editor>
                    </div>
                </el-form-item>

                <el-form-item>
                    <el-button type="primary" @click="addArticles('已发布')">添加文章</el-button>
                    <el-button type="default" @click="addArticles('草稿')">保存草稿</el-button>
                </el-form-item>
            </el-form>
        </el-drawer>

        <!-- 文章编辑弹窗 -->
        <el-dialog v-model="dialogVisible" :title="文章编辑" width="500" align-center @close="dialogVisible = false">
            <el-form :model="articleUpdateModel" label-width="100px">
                <el-form-item label="文章标题">
                    <el-input v-model="articleUpdateModel.title" placeholder="请输入文章标题"></el-input>
                </el-form-item>
                <el-form-item label="文章封面">
                    <div class="article-cover-img">
                        <el-upload class="avatar-uploader" action="http://localhost:8082/upload" :show-file-list="false"
                            name="file" :headers="{ 'Authorization': tokenStore.token }"
                            :on-success="articleImgUpdateUrl">
                            <img v-if="articleUpdateModel.coverImg" :src="articleUpdateModel.coverImg" class="avatar" />
                            <el-icon v-else class="avatar-uploader-icon">
                                <Plus />
                            </el-icon>
                        </el-upload>
                    </div>
                </el-form-item><br>
                <el-form-item label="文章内容">
                    <quill-editor class="article-update-content" theme="snow"
                        v-model:content="articleUpdateModel.content" :placeholder='修改文章内容'
                        content-type="html"></quill-editor>
                </el-form-item>
                <el-form-item label="发布状态">
                    <el-select v-model="articleUpdateModel.state" placeholder="选择状态">
                        <el-option v-for="item in states" :key="item.value" :label="item.label" :value="item.value" />
                    </el-select>
                </el-form-item>

                <el-form-item>
                    <el-button type="primary" @click="updateArticle">确认</el-button>
                    <el-button type="default" @click="dialogVisible = false">取消</el-button>
                </el-form-item>
            </el-form>
        </el-dialog>

        <template #footer>
            <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[3, 5, 10, 15]"
                layout="total, sizes, prev, pager, next, jumper" :total="total" @size-change="handleSizeChange"
                @current-change="handleCurrentChange" background />
        </template>


    </el-card>
</template>

<script setup>
import { ElFormItem } from "element-plus";
import { ref } from "vue";
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { useTokenStore } from '@/store/tokenStore'

const tokenStore = useTokenStore();
//文章分类
const categorys = ref([
    { index: 1, id: 5, categoryName: '文化强国' }
]);
//文章状态列表
const states = ref([
    { value: "已发布", label: "已发布" },
    { value: "草稿", label: "草稿" },
]);
//文章状态
const state = ref("");
//文章分类ID
const categoryId = ref("");

//文章列表
const articles = ref([
    {
        categoryId: 5,
        categoryName: "文化强国",
        id: 1,
        index: 1,
        title: '东风19号',
        content: '中国科技太厉害了',
        coverImg: 'http://localhost:8080/s',
        state: '已发布',
        createUser: 5,
        title: "东风19号",
        updateTime: "2025-11-05 18:18:16"
    }]);

const pageNum = ref(1);//当前页码
const pageSize = ref(6);//每页显示条数
const total = ref(20);//总条数

//每页条数发生变化时，调用此函数
const handleSizeChange = (size) => {
    pageSize.value = size;
    articleListByPage();

}
//当前页码改变，调用此函数
const handleCurrentChange = (page) => {
    pageNum.value = page;
    articleListByPage();
}

import { getArticleCategoryList, getArticleListByPage, addArticle, deleteArticleService, updateArticleService } from '@/api/article'
const articleCategoryList = async () => {
    try {
        let result = await getArticleCategoryList()
        categorys.value = [];
        for (let i = 0; i < result.length; i++) {
            let category = {
                index: i + 1,  // 添加 index 属性
                id: result[i].id,
                categoryName: result[i].categoryName,
            };
            categorys.value.push(category);
        }
        console.log(categorys.value)
    }
    catch (error) {
        ElMessage.error('获取文章分类失败')
        console.log(error)
    }
}
//按页获取文章列表
const articleListByPage = async () => {
    try {
        let params = {
            pageNum: pageNum.value,
            pageSize: pageSize.value,

        }
        if (state.value && state.value.trim() !== '') {
            params.state = state.value;
        }

        if (categoryId.value && categoryId.value !== '') {
            params.categoryId = categoryId.value;
        }
        const result = await getArticleListByPage(params)
        for (let i = 0; i < result.items.length; i++) {
            const article = result.items[i];
            // 添加索引（从1开始）
            result.items[i].index = i + 1;
            // 查找对应的分类
            for (let j = 0; j < categorys.value.length; j++) {

                if (article.categoryId === categorys.value[j].id) {
                    result.items[i].categoryName = categorys.value[j].categoryName;
                }
            }
        }
        articles.value = result.items
        total.value = result.total
        ElMessage.success('获取文章列表成功')
    }
    catch (error) {
        ElMessage.error('获取文章列表失败')
        console.log(error)
    }
}

//搜索
const handleSearch = () => {
    if (!state.value && !categoryId.value) {
        ElMessage.warning('请选择分类或状态')
        return;
    }
    pageNum.value = 1;
    articleListByPage();
}
//重置
const handleReset = () => {
    state.value = "";
    categoryId.value = "";
    pageNum.value = 1;
    articleListByPage();

}


const visibleDrawer = ref(false);
const articleModel = ref({
    title: '',
    content: '',
    categoryId: '',
    state: '',
    coverImg: '',
})
//文章图片上传成功回调函数
const articleImgUploadSuccess = async (res) => {
    if (res.code === 0) {
        const prefixToRemove = 'D:/web/Web-Vue/Vue-project-LargeEvent/public/articleImg/';
        const ImgUrl = res.data;

        // 添加延迟，确保文件已保存（如果需要）
        await new Promise(resolve => setTimeout(resolve, 100));
        // 图片路径处理
        const fileName = ImgUrl.substring(prefixToRemove.length)
        articleModel.value.coverImg = `/articleImg/${fileName}`;
    }
}


// 只去掉<p>和</p>标签
const removePTags = (html) => {
    if (!html) return '';
    return html.replace(/<\/?p[^>]*>/g, '');
};
//添加文章
const addArticles = async (clickState) => {
    if (!articleModel.value.title || !articleModel.value.content
        || !articleModel.value.coverImg || !articleModel.value.categoryId) {
        ElMessage.warning('请完整填写文章信息')
        return;
    }

    const json = {
        title: articleModel.value.title,
        content: removePTags(articleModel.value.content),
        categoryId: articleModel.value.categoryId,
        state: clickState,
        coverImg: articleModel.value.coverImg,
    }

    try {
        const result = await addArticle(json)
        ElMessage.success('添加文章成功')
    } catch (error) {
        ElMessage.error('添加文章失败')
        console.log(error)
    }
    // 关闭抽屉
    visibleDrawer.value = false;

    //刷新文章列表
    articleListByPage();
}



// 文章编辑
const articleUpdateModel = ref(
    {
        "title": "东风19号",
        "content": "中国科技太厉害了",
        "coverImg": "http://localhost:8080/s",
        "state": "已发布",
        "id": 1
    }
)
const dialogVisible = ref(false);
const showDialog = (row) => {
    dialogVisible.value = true;
    articleUpdateModel.value = {};
    // 获取文章详情
    const article = {
        title: row.title,
        coverImg: row.coverImg,
        state: row.state,
        content: row.content,
        id: row.id,
    };
    articleUpdateModel.value = article;

}
// 更新文章
const updateArticle = async () => {
    try {
        // 文章内容去掉<p>和</p>标签
        articleUpdateModel.value.content = removePTags(articleUpdateModel.value.content);
        await updateArticleService(articleUpdateModel.value)
        ElMessage.success('更新文章成功')
    } catch (error) {
        console.log(error)
        ElMessage.error('更新文章失败')
    }

    // 刷新文章列表
    articleListByPage();
    // 关闭弹窗
    dialogVisible.value = false;
}

// 文章图片上传成功回调函数
const articleImgUpdateUrl = async (res) => {
    if (res.code === 0) {
        const prefixToRemove = 'D:/web/Web-Vue/Vue-project-LargeEvent/public/articleImg/';
        const ImgUrl = res.data;

        // 添加延迟，确保文件已保存（如果需要）
        await new Promise(resolve => setTimeout(resolve, 100));
        // 图片路径处理
        const fileName = ImgUrl.substring(prefixToRemove.length)
        articleUpdateModel.value.coverImg = `/articleImg/${fileName}`;
    }
}

// 删除文章
const deleteArticle = async (row) => {
    // 弹窗确认删除
    ElMessageBox.confirm(
        '确定删除该文章吗？',// 弹窗内容
        '提示',// 弹窗标题
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
        }
    )
        .then(async () => {
            try {
                await deleteArticleService(row.id)
                ElMessage.success('删除文章成功');
                // 刷新页面列表
                articleListByPage();
                // 关闭弹窗
                dialogVisible.value = false;
            }
            catch (error) {
                ElMessage.error('删除文章失败')
            }
        })
        .catch(() => {
            ElMessage.info('取消删除');
        })
}





articleCategoryList();
articleListByPage();
</script>

<style scoped>
.update-cover-img {
    width: 178px;
    height: 178px;
}

.avatar-uploader .avatar {
    width: 178px;
    height: 178px;
    display: block;
}

:deep(.avatar-uploader .el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
}

:deep(.avatar-uploader .el-upload):hover {
    border-color: var(--el-color-primary);
    cursor: pointer;
    background-color: #cccccc;
}

.el-icon.avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    text-align: center;
}

.article-cover-img {
    width: 178px;
    height: 178px;
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;

}

.quill-container {
    width: 100%;

}

:deep(.ql-editor) {
    min-height: 200px;
}

:deep(.article-update-content) {
    min-height: 100px;
    width: 100%;
    height: 70%;
}
</style>