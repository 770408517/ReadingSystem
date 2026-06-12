<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="计划" prop="planName"><el-input v-model="queryParams.planName" placeholder="计划名称" clearable @keyup.enter.native="handleQuery" /></el-form-item>
      <el-form-item label="年级" prop="gradeLevel"><el-select v-model="queryParams.gradeLevel" clearable><el-option v-for="grade in grades" :key="grade" :label="grade" :value="grade" /></el-select></el-form-item>
      <el-form-item label="学科" prop="subject"><el-select v-model="queryParams.subject" clearable><el-option v-for="item in subjects" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button><el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['reading:plan:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['reading:plan:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['reading:plan:remove']">删除</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="planList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="计划名称" prop="planName" min-width="180" />
      <el-table-column label="年级" prop="gradeLevel" align="center" width="90" />
      <el-table-column label="学科" align="center" width="90"><template slot-scope="scope">{{ formatSubject(scope.row.subject) }}</template></el-table-column>
      <el-table-column label="起止日期" align="center" width="210"><template slot-scope="scope">{{ scope.row.startDate }} 至 {{ scope.row.endDate }}</template></el-table-column>
      <el-table-column label="默认期限" align="center" width="120"><template slot-scope="scope">{{ formatDue(scope.row.dueType) }}</template></el-table-column>
      <el-table-column label="任务数" prop="taskCount" align="center" width="80" />
      <el-table-column label="完成数" prop="finishedCount" align="center" width="80" />
      <el-table-column label="操作" align="center" width="190"><template slot-scope="scope"><el-button size="mini" type="text" icon="el-icon-tickets" @click="$router.push({ path: '/reading/task', query: { planId: scope.row.planId } })">任务</el-button><el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['reading:plan:edit']">修改</el-button><el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['reading:plan:remove']">删除</el-button></template></el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="760px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="计划名称" prop="planName"><el-input v-model="form.planName" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="年级" prop="gradeLevel"><el-select v-model="form.gradeLevel"><el-option v-for="grade in grades" :key="grade" :label="grade" :value="grade" /></el-select></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="学科" prop="subject"><el-select v-model="form.subject"><el-option v-for="item in subjects" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="开始日期"><el-date-picker v-model="form.startDate" value-format="yyyy-MM-dd" type="date" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="结束日期"><el-date-picker v-model="form.endDate" value-format="yyyy-MM-dd" type="date" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="默认期限"><el-select v-model="form.dueType"><el-option label="当天必须完成" value="today" /><el-option label="本周必须完成" value="week" /><el-option label="指定日期" value="custom" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio label="0">启用</el-radio><el-radio label="1">停用</el-radio></el-radio-group></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="适用学生"><el-input v-model="form.studentScope" placeholder="可填班级、学生姓名或说明" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="任务要求"><el-input v-model="form.requirement" type="textarea" :rows="3" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <div slot="footer"><el-button type="primary" @click="submitForm">确定</el-button><el-button @click="cancel">取消</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { listPlan, getPlan, addPlan, updatePlan, delPlan } from '@/api/reading/plan'

export default {
  name: 'ReadingPlan',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0, planList: [], open: false, title: '',
      grades: ['一年级', '二年级', '三年级', '四年级', '五年级', '六年级', '七年级', '八年级', '九年级'],
      subjects: [{ label: '语文', value: 'chinese' }, { label: '英语', value: 'english' }, { label: '数学', value: 'math' }, { label: '科学', value: 'science' }, { label: '历史', value: 'history' }],
      queryParams: { pageNum: 1, pageSize: 10, planName: undefined, gradeLevel: undefined, subject: undefined },
      form: {},
      rules: { planName: [{ required: true, message: '计划名称不能为空', trigger: 'blur' }], gradeLevel: [{ required: true, message: '年级不能为空', trigger: 'change' }], subject: [{ required: true, message: '学科不能为空', trigger: 'change' }] }
    }
  },
  created() { this.getList() },
  methods: {
    getList() { this.loading = true; listPlan(this.queryParams).then(res => { this.planList = res.rows; this.total = res.total; this.loading = false }) },
    formatSubject(v) { const item = this.subjects.find(i => i.value === v); return item ? item.label : v },
    formatDue(v) { return { today: '当天必须完成', week: '本周必须完成', custom: '指定日期' }[v] || v },
    reset() { this.form = { planId: undefined, gradeLevel: '三年级', subject: 'chinese', dueType: 'today', status: '0' }; this.resetForm('form') },
    cancel() { this.open = false; this.reset() },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.resetForm('queryForm'); this.handleQuery() },
    handleSelectionChange(selection) { this.ids = selection.map(i => i.planId); this.single = selection.length !== 1; this.multiple = !selection.length },
    handleAdd() { this.reset(); this.open = true; this.title = '新增阅读计划' },
    handleUpdate(row) { this.reset(); getPlan(row.planId || this.ids).then(res => { this.form = res.data; this.open = true; this.title = '修改阅读计划' }) },
    submitForm() { this.$refs.form.validate(valid => { if (!valid) return; const req = this.form.planId ? updatePlan(this.form) : addPlan(this.form); req.then(() => { this.$modal.msgSuccess('保存成功'); this.open = false; this.getList() }) }) },
    handleDelete(row) { const ids = row.planId || this.ids; this.$modal.confirm('确认删除计划编号为 "' + ids + '" 的数据项？').then(() => delPlan(ids)).then(() => { this.getList(); this.$modal.msgSuccess('删除成功') }).catch(() => {}) }
  }
}
</script>
