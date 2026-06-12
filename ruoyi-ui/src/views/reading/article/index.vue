<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入标题" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="学科" prop="subject">
        <el-select v-model="queryParams.subject" placeholder="请选择学科" clearable>
          <el-option v-for="item in subjects" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="年级" prop="gradeLevel">
        <el-select v-model="queryParams.gradeLevel" placeholder="请选择年级" clearable>
          <el-option v-for="grade in grades" :key="grade" :label="grade" :value="grade" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['reading:article:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['reading:article:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['reading:article:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['reading:article:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="articleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="标题" align="left" prop="title" min-width="180" :show-overflow-tooltip="true" />
      <el-table-column label="学科" align="center" prop="subject" width="90">
        <template slot-scope="scope"><el-tag size="mini">{{ formatSubject(scope.row.subject) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="年级" align="center" prop="gradeLevel" width="100" />
      <el-table-column label="难度" align="center" prop="difficulty" width="90" />
      <el-table-column label="类型" align="center" prop="articleType" width="120" />
      <el-table-column label="分钟" align="center" prop="estimateMinutes" width="80" />
      <el-table-column label="示范" align="center" width="90">
        <template slot-scope="scope">
          <el-tag :type="scope.row.demoAudioUrl ? 'success' : 'info'" size="mini">{{ scope.row.demoAudioUrl ? '已配置' : '未配置' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="音色" align="center" width="90">
        <template slot-scope="scope">
          <el-tag :type="scope.row.speechVoiceUri ? 'success' : 'info'" size="mini">{{ scope.row.speechVoiceUri ? '已匹配' : '默认' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="跟读" align="center" prop="followEnabled" width="80">
        <template slot-scope="scope">{{ scope.row.followEnabled === '1' ? '关闭' : '支持' }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="160">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['reading:article:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['reading:article:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="920px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="学科" prop="subject"><el-select v-model="form.subject"><el-option v-for="item in subjects" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="年级"><el-select v-model="form.gradeLevel"><el-option v-for="grade in grades" :key="grade" :label="grade" :value="grade" /></el-select></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="难度"><el-select v-model="form.difficulty"><el-option label="基础" value="基础" /><el-option label="进阶" value="进阶" /><el-option label="挑战" value="挑战" /></el-select></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="类型"><el-input v-model="form.articleType" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="预计分钟"><el-input-number v-model="form.estimateMinutes" :min="1" :max="60" controls-position="right" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="跟读"><el-radio-group v-model="form.followEnabled"><el-radio label="0">支持</el-radio><el-radio label="1">关闭</el-radio></el-radio-group></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="朗读音色">
              <el-select v-model="form.speechVoiceUri" clearable filterable placeholder="不选则使用浏览器默认音色">
                <el-option v-for="voice in voiceOptions" :key="voice.voiceURI" :label="voice.name + ' / ' + voice.lang" :value="voice.voiceURI" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24"><el-form-item label="正文" prop="content"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="示范文案"><el-input v-model="form.demoText" type="textarea" :rows="3" placeholder="可填写标准朗读文本、停顿提示或重音提示" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="示范音频URL"><el-input v-model="form.demoAudioUrl" placeholder="/profile/upload/xxx.mp3 或外部音频地址" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="词汇JSON"><el-input v-model="form.wordList" type="textarea" :rows="3" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="题目JSON"><el-input v-model="form.questionJson" type="textarea" :rows="4" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确定</el-button>
        <el-button @click="cancel">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listArticle, getArticle, delArticle, addArticle, updateArticle } from '@/api/reading/article'

export default {
  name: 'ReadingArticle',
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      articleList: [],
      title: '',
      open: false,
      grades: ['一年级', '二年级', '三年级', '四年级', '五年级', '六年级', '七年级', '八年级', '九年级'],
      subjects: [
        { label: '语文', value: 'chinese' },
        { label: '英语', value: 'english' },
        { label: '数学', value: 'math' },
        { label: '科学', value: 'science' },
        { label: '历史', value: 'history' }
      ],
      queryParams: { pageNum: 1, pageSize: 10, title: undefined, subject: undefined, gradeLevel: undefined },
      form: {},
      voiceOptions: [],
      rules: {
        title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
        subject: [{ required: true, message: '学科不能为空', trigger: 'change' }],
        content: [{ required: true, message: '正文不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  mounted() {
    this.loadVoiceOptions()
    if (this.speechSupported()) {
      window.speechSynthesis.onvoiceschanged = this.loadVoiceOptions
    }
  },
  beforeDestroy() {
    if (this.speechSupported()) {
      window.speechSynthesis.onvoiceschanged = null
    }
  },
  methods: {
    getList() {
      this.loading = true
      listArticle(this.queryParams).then(res => {
        this.articleList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    formatSubject(value) {
      const item = this.subjects.find(i => i.value === value)
      return item ? item.label : value
    },
    reset() {
      this.form = { articleId: undefined, subject: 'chinese', gradeLevel: '三年级', difficulty: '基础', articleType: '课文朗读', estimateMinutes: 5, speechVoiceUri: '', followEnabled: '0', status: '0', sortOrder: 0 }
      this.resetForm('form')
    },
    speechSupported() {
      return typeof window !== 'undefined' && 'speechSynthesis' in window
    },
    loadVoiceOptions() {
      if (!this.speechSupported()) return
      this.voiceOptions = window.speechSynthesis.getVoices() || []
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.articleId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增阅读文章'
    },
    handleUpdate(row) {
      this.reset()
      getArticle(row.articleId || this.ids).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改阅读文章'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        const request = this.form.articleId ? updateArticle(this.form) : addArticle(this.form)
        request.then(() => {
          this.$modal.msgSuccess('保存成功')
          this.open = false
          this.getList()
        })
      })
    },
    handleDelete(row) {
      const articleIds = row.articleId || this.ids
      this.$modal.confirm('确认删除文章编号为 "' + articleIds + '" 的数据项？').then(() => delArticle(articleIds)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('reading/article/export', { ...this.queryParams }, `reading_article_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
