<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="计划" prop="planId">
        <el-select v-model="queryParams.planId" placeholder="请选择计划" clearable filterable>
          <el-option v-for="plan in planOptions" :key="plan.planId" :label="plan.planName" :value="plan.planId" />
        </el-select>
      </el-form-item>
      <el-form-item label="任务" prop="taskTitle"><el-input v-model="queryParams.taskTitle" placeholder="任务标题" clearable @keyup.enter.native="handleQuery" /></el-form-item>
      <el-form-item><el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button><el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['reading:task:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['reading:task:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['reading:task:remove']">删除</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="taskList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="计划" prop="planName" min-width="150" />
      <el-table-column label="任务标题" prop="taskTitle" min-width="160" />
      <el-table-column label="文章" prop="articleTitle" min-width="160" />
      <el-table-column label="期限" align="center" width="120"><template slot-scope="scope">{{ formatDue(scope.row.dueType) }}</template></el-table-column>
      <el-table-column label="截止日期" prop="dueDate" align="center" width="110" />
      <el-table-column label="跟读" align="center" width="80"><template slot-scope="scope">{{ scope.row.followRequired === '1' ? '关闭' : '支持' }}</template></el-table-column>
      <el-table-column label="操作" align="center" width="150"><template slot-scope="scope"><el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['reading:task:edit']">修改</el-button><el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['reading:task:remove']">删除</el-button></template></el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="760px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="所属计划" prop="planId"><el-select v-model="form.planId" filterable><el-option v-for="plan in planOptions" :key="plan.planId" :label="plan.planName" :value="plan.planId" /></el-select></el-form-item>
        <el-form-item label="任务标题" prop="taskTitle"><el-input v-model="form.taskTitle" /></el-form-item>
        <el-form-item label="阅读文章" prop="articleId"><el-select v-model="form.articleId" filterable><el-option v-for="article in articleOptions" :key="article.articleId" :label="article.title" :value="article.articleId" /></el-select></el-form-item>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="完成期限"><el-select v-model="form.dueType"><el-option label="当天必须完成" value="today" /><el-option label="本周必须完成" value="week" /><el-option label="指定日期" value="custom" /></el-select></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="截止日期"><el-date-picker v-model="form.dueDate" value-format="yyyy-MM-dd" type="date" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" controls-position="right" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="跟读"><el-radio-group v-model="form.followRequired"><el-radio label="0">支持</el-radio><el-radio label="1">关闭</el-radio></el-radio-group></el-form-item>
        <el-form-item label="任务要求"><el-input v-model="form.requirement" type="textarea" :rows="3" placeholder="例如：当天完成朗读并上传音频；本周完成文章阅读和2道题" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button type="primary" @click="submitForm">确定</el-button><el-button @click="cancel">取消</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { listTask, getTask, addTask, updateTask, delTask } from '@/api/reading/task'
import { listPlan } from '@/api/reading/plan'
import { listArticle } from '@/api/reading/article'

export default {
  name: 'ReadingTask',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0, taskList: [], open: false, title: '',
      planOptions: [], articleOptions: [],
      queryParams: { pageNum: 1, pageSize: 10, planId: undefined, taskTitle: undefined },
      form: {},
      rules: { planId: [{ required: true, message: '计划不能为空', trigger: 'change' }], taskTitle: [{ required: true, message: '任务标题不能为空', trigger: 'blur' }], articleId: [{ required: true, message: '文章不能为空', trigger: 'change' }] }
    }
  },
  created() {
    if (this.$route.query.planId) this.queryParams.planId = Number(this.$route.query.planId)
    this.loadOptions()
    this.getList()
  },
  methods: {
    loadOptions() {
      listPlan({ pageNum: 1, pageSize: 200, status: '0' }).then(res => { this.planOptions = res.rows || [] })
      listArticle({ pageNum: 1, pageSize: 500, status: '0' }).then(res => { this.articleOptions = res.rows || [] })
    },
    getList() { this.loading = true; listTask(this.queryParams).then(res => { this.taskList = res.rows; this.total = res.total; this.loading = false }) },
    formatDue(v) { return { today: '当天必须完成', week: '本周必须完成', custom: '指定日期' }[v] || v },
    reset() { this.form = { taskId: undefined, planId: this.queryParams.planId, dueType: 'today', followRequired: '0', sortOrder: 0 }; this.resetForm('form') },
    cancel() { this.open = false; this.reset() },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.resetForm('queryForm'); this.handleQuery() },
    handleSelectionChange(selection) { this.ids = selection.map(i => i.taskId); this.single = selection.length !== 1; this.multiple = !selection.length },
    handleAdd() { this.reset(); this.open = true; this.title = '新增阅读任务' },
    handleUpdate(row) { this.reset(); getTask(row.taskId || this.ids).then(res => { this.form = res.data; this.open = true; this.title = '修改阅读任务' }) },
    submitForm() { this.$refs.form.validate(valid => { if (!valid) return; const req = this.form.taskId ? updateTask(this.form) : addTask(this.form); req.then(() => { this.$modal.msgSuccess('保存成功'); this.open = false; this.getList() }) }) },
    handleDelete(row) { const ids = row.taskId || this.ids; this.$modal.confirm('确认删除任务编号为 "' + ids + '" 的数据项？').then(() => delTask(ids)).then(() => { this.getList(); this.$modal.msgSuccess('删除成功') }).catch(() => {}) }
  }
}
</script>
