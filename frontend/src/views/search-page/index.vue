<template>
  <div class="search-page-container">
    <div class="search-header">
      <div class="search-logo">搜索管理系统</div>
      <div class="search-bar">
        <el-input
          v-model="keyword"
          placeholder="请输入搜索关键词"
          size="large"
          clearable
          @keyup.enter="handleSearch(false)"
          @focus="handleSearch()"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" @click="handleSearch(false)">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="resetSearch" style="margin-left: 8px;">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <div class="search-body">
      <div class="search-filters" :class="{ collapsed: isFiltersCollapsed }">

        <div class="filters-toggle" @click="isFiltersCollapsed = !isFiltersCollapsed">
          <span class="filters-toggle-label">高级搜索</span>
          <el-icon class="arrow-icon" :class="{ rotated: !isFiltersCollapsed }"><ArrowDown /></el-icon>
        </div>

        <div class="filters-content" v-show="!isFiltersCollapsed">
          <div class="filter-row">
            <div class="filter-item">
              <span class="filter-label">搜索类型</span>
              <el-select v-model="filters.queryType" placeholder="请选择" clearable style="width: 100%">
                <el-option label="关键词搜索" value="KEYWORD" />
                <el-option label="语义搜索" value="SEMANTIC" />
                <el-option label="混合搜索" value="HYBRID" />
              </el-select>
            </div>
            <div class="filter-item">
              <span class="filter-label">文档类型</span>
              <el-select v-model="filters.docType" placeholder="请选择" clearable style="width: 100%">
                <el-option label="全部" value="" />
                <el-option label="技术博客" value="TECH_BLOG" />
                <el-option label="运维部署" value="DEVOPS_GUIDE" />
                <el-option label="开发文档" value="DEV_DOCS" />
              </el-select>
            </div>
            <div class="filter-item">
              <span class="filter-label">排序</span>
              <el-select v-model="filters.sortField" placeholder="请选择" style="width: 100%" @change="handleSearch(false)">
                <el-option label="相关度排序" value="relevance" />
                <el-option label="最新优先" value="timestamp:desc" />
                <el-option label="最旧优先" value="timestamp:asc" />
              </el-select>
            </div>
            <div class="filter-item">
              <span class="filter-label">时间范围</span>
              <el-date-picker
                v-model="filters.timeRange"
                type="daterange"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </div>
          </div>
        </div>
      </div>

      <div class="results-wrapper" v-loading="loading">
        <div class="results-list" v-if="result.items.length > 0">
          <div class="result-item" v-for="item in result.items" :key="item.id">
            <div class="result-main">
<a class="result-title" :href="item.url" target="_blank" @click.prevent="handleViewDetail(item)" v-html="item.title"></a>
              <p class="result-snippet" v-if="item.description" v-html="item.description"></p>
              <p class="result-content" v-if="item.content" v-html="item.content"></p>
              <div class="result-meta">
                <span class="url-text" v-if="item.url">{{ truncateUrl(item.url) }}</span>
                <span class="timestamp" v-if="item.timestamp">发布时间：{{ formatDate(item.timestamp) }}</span>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-if="result.items.length === 0 && !loading" description="未找到相关搜索内容" />
      </div>

      <div class="results-pagination" v-if="result.total > 0">
        <el-pagination
          v-model:current-page="result.pageNum"
          :page-size="result.pageSize"
          :total="result.total"
          layout="total, prev, pager, next, jumper"
          @current-change="handleSearch(true)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh, ArrowDown } from '@element-plus/icons-vue'
import { search } from '@/api/search'

const router = useRouter()
const keyword = ref('')
const loading = ref(false)
const searched = ref(false)
const showFullContent = ref(null)
const isFiltersCollapsed = ref(true)

const filters = reactive({
  sourceId: null,
  queryType: null,
  timeRange: null,
  docType: null,
  sortField: 'relevance'
})

const result = reactive({
  total: 0,
  pageNum: 1,
  pageSize: 10,
  items: []
})

const totalPages = computed(() => {
  return Math.ceil(result.total / result.pageSize) || 1
})

const resetSearch = () => {
  keyword.value = ''
  filters.queryType = null
  filters.timeRange = null
  filters.docType = null
  filters.sortField = 'relevance'
  result.total = 0
  result.pageNum = 1
  result.pageSize = 10
  result.items = []
  searched.value = false
  showFullContent.value = null
  window.history.replaceState({}, '', window.location.pathname)
}

const firstHighlightOrSummary = (item) => {
  if (item.highlights && item.highlights.length > 0) {
    return item.highlights[0]
  }
  return item.description || '暂无描述'
}

const highlightKeyword = (text) => {
  if (!text || !keyword.value) return text
  const escaped = keyword.value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  const regex = new RegExp(`(${escaped})`, 'gi')
  return text.replace(regex, '<span class="hl-red">$1</span>')
}

const truncateUrl = (url) => {
  if (!url) return ''
  const maxLen = 40
  if (url.length <= maxLen) return url
  return url.substring(0, maxLen) + '...'
}

const formatDate = (timestamp) => {
  if (!timestamp) return ''
  try {
    const d = new Date(timestamp)
    if (isNaN(d.getTime())) {
      return String(timestamp).substring(0, 10)
    }
    return d.toLocaleDateString('zh-CN')
  } catch {
    return String(timestamp).substring(0, 10)
  }
}

const initFromQuery = () => {
  const q = router.currentRoute.value.query
  if (q.k) {
    keyword.value = q.k
    if (q.t) filters.queryType = q.t
    if (q.d) filters.docType = q.d
    if (q.so) filters.sortField = q.so
    if (q.s && q.e) filters.timeRange = [q.s, q.e]
    if (q.p) result.pageNum = parseInt(q.p)
  }
}

const pushToQuery = () => {
  const params = new URLSearchParams()
  if (keyword.value) params.set('k', keyword.value)
  if (filters.queryType) params.set('t', filters.queryType)
  if (filters.docType) params.set('d', filters.docType)
  if (filters.sortField && filters.sortField !== 'relevance') params.set('so', filters.sortField)
  if (filters.timeRange && filters.timeRange.length === 2) params.set('tr', filters.timeRange.join(','))
  if (result.pageNum > 1) params.set('p', String(result.pageNum))
  return params.toString()
}

const handleSearch = async (isPageChange = false) => {
  if (!keyword.value.trim()) return;
  
  loading.value = true;
  searched.value = true;
  if (!isPageChange) {
    result.pageNum = 1;
  }
  try {
    const res = await search({
      keyword: keyword.value.trim(),
      queryType: filters.queryType,
      pageNum: result.pageNum,
      pageSize: result.pageSize
    });
    result.total = Number(res.data.total);
    result.pageNum = Number(res.data.pageNum);
    result.pageSize = Number(res.data.pageSize);
    result.items = res.data.items;
    const qs = pushToQuery();
    if (qs) {
      window.history.replaceState({}, '', `${window.location.pathname}?${qs}`);
    }
  } catch (e) {
    console.error('Search error:', e);
  } finally {
    loading.value = false;
  }
}

const handleViewDetail = (item) => {
  if (item.url) {
    window.open(item.url, '_blank')
  }
}

const toggleContent = (item) => {
  if (showFullContent.value === item.id) {
    showFullContent.value = null
  } else {
    showFullContent.value = item.id
  }
}

onMounted(() => {
  initFromQuery()
  if (keyword.value) {
    handleSearch(true)
  }
})
</script>

<style scoped>
.search-page-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f7fa;
  overflow: hidden;
}

.search-header {
  padding: 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.search-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 20px;
}

.search-logo::before {
  content: '';
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 8px;
  display: inline-block;
}

.search-logo > div {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.search-bar {
  max-width: 680px;
  margin: 0 auto;
}

.search-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.search-filters {
  flex-shrink: 0;
  padding: 0 24px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  transition: max-height 0.3s ease;
  max-height: 48px;
  overflow: hidden;
}

.search-filters:not(.collapsed) {
  max-height: 300px;
  padding-top: 6px;
}

.filters-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  font-size: 13px;
  color: #909399;
  transition: color 0.2s;
  padding: 12px 0 8px;
  user-select: none;
}

.filters-toggle:hover {
  color: #409eff;
}

.filters-toggle .arrow-icon {
  font-size: 14px;
  transition: transform 0.3s;
}

.filters-toggle .arrow-icon.rotated {
  transform: rotate(180deg);
}

.filters-content {
  width: 100%;
  padding: 4px 0 12px;
}

.filter-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  align-items: start;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.filter-label {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
  display: block;
  margin-bottom: 6px;
}

.search-results {
  flex: 1;
  overflow: hidden;
}

.results-wrapper {
  flex: 1;
  overflow: auto;
  padding: 20px 24px;
}

.results-pagination {
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.results-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.result-item {
  padding: 20px 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  transition: box-shadow 0.2s;
}

.result-item:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.result-main {
  margin-bottom: 8px;
}

.result-title {
  font-size: 18px;
  color: #3366cc;
  text-decoration: none;
  cursor: pointer;
  display: inline-block;
  margin-bottom: 8px;
  line-height: 1.4;
}

.result-title:hover {
  text-decoration: underline;
}

.result-snippet {
  font-size: 14px;
  color: #606266;
  line-height: 1.7;
  background: #fdf6ec;
  padding: 8px 12px;
  border-radius: 4px;
  margin: 8px 0;
}

.result-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.7;
  margin: 8px 0 0 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.result-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #909399;
  flex-wrap: wrap;
}

.url-text {
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}

.timestamp {
  color: #909399;
}

.result-bottom {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #ebeef5;
  display: flex;
  gap: 16px;
}

.source-link {
  font-size: 13px;
  color: #409eff;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
}

.source-link:hover {
  text-decoration: underline;
}

.expand-link {
  font-size: 13px;
  color: #909399;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
}

.expand-link {
  color: #909399;
  cursor: pointer;
  text-decoration: none;
}

.expand-link:hover {
  text-decoration: underline;
}

.highlight-item {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  background: #fdf6ec;
  padding: 6px 10px;
  border-radius: 4px;
  margin-bottom: 6px;
}

.hl-red {
  color: red;
}
</style>

<style>
mark {
  color: red;
  background: none;
  padding: 0;
}
</style>