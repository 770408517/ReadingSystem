<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="学生" prop="studentName"><el-input v-model="queryParams.studentName" placeholder="学生姓名" clearable @keyup.enter.native="handleQuery" /></el-form-item>
      <el-form-item label="年级" prop="gradeLevel"><el-select v-model="queryParams.gradeLevel" clearable><el-option v-for="grade in grades" :key="grade" :label="grade" :value="grade" /></el-select></el-form-item>
      <el-form-item label="班级" prop="className"><el-input v-model="queryParams.className" placeholder="班级" clearable @keyup.enter.native="handleQuery" /></el-form-item>
      <el-form-item><el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button><el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['reading:student:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['reading:student:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['reading:student:remove']">删除</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="studentList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="学生" prop="studentName" align="center" width="120" />
      <el-table-column label="年级" prop="gradeLevel" align="center" width="100" />
      <el-table-column label="班级" prop="className" align="center" width="140" />
      <el-table-column label="常用学科" prop="subjectTags" min-width="160" />
      <el-table-column label="监护人" prop="guardianName" align="center" width="120" />
      <el-table-column label="联系电话" prop="guardianPhone" align="center" width="140" />
      <el-table-column label="状态" align="center" width="80"><template slot-scope="scope"><el-tag :type="scope.row.status === '0' ? 'success' : 'info'" size="mini">{{ scope.row.status === '0' ? '正常' : '停用' }}</el-tag></template></el-table-column>
      <el-table-column label="操作" align="center" width="150"><template slot-scope="scope"><el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['reading:student:edit']">修改</el-button><el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['reading:student:remove']">删除</el-button></template></el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="620px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="学生姓名" prop="studentName"><el-input v-model="form.studentName" /></el-form-item>
        <el-form-item label="年级" prop="gradeLevel"><el-select v-model="form.gradeLevel"><el-option v-for="grade in grades" :key="grade" :label="grade" :value="grade" /></el-select></el-form-item>
        <el-form-item label="班级"><el-input v-model="form.className" /></el-form-item>
        <el-form-item label="常用学科"><el-input v-model="form.subjectTags" placeholder="语文,英语" /></el-form-item>
        <el-form-item label="监护人"><el-input v-model="form.guardianName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.guardianPhone" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio label="0">正常</el-radio><el-radio label="1">停用</el-radio></el-radio-group></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button type="primary" @click="submitForm">确定</el-button><el-button @click="cancel">取消</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { listStudent, getStudent, addStudent, updateStudent, delStudent } from '@/api/reading/student'

export default {
  name: 'ReadingStudent',
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      studentList: [],
      open: false,
      title: '',
      grades: ['一年级', '二年级', '三年级', '四年级', '五年级', '六年级', '七年级', '八年级', '九年级'],
      queryParams: { pageNum: 1, pageSize: 10, studentName: undefined, gradeLevel: undefined, className: undefined },
      form: {},
      rules: { studentName: [{ required: true, message: '学生姓名不能为空', trigger: 'blur' }], gradeLevel: [{ required: true, message: '年级不能为空', trigger: 'change' }] }
    }
  },
  created() { this.getList() },
  methods: {
    getList() { this.loading = true; listStudent(this.queryParams).then(res => { this.studentList = res.rows; this.total = res.total; this.loading = false }) },
    reset() { this.form = { studentId: undefined, gradeLevel: '三年级', status: '0' }; this.resetForm('form') },
    cancel() { this.open = false; this.reset() },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.resetForm('queryForm'); this.handleQuery() },
    handleSelectionChange(selection) { this.ids = selection.map(i => i.studentId); this.single = selection.length !== 1; this.multiple = !selection.length },
    handleAdd() { this.reset(); this.open = true; this.title = '新增学生' },
    handleUpdate(row) { this.reset(); getStudent(row.studentId || this.ids).then(res => { this.form = res.data; this.open = true; this.title = '修改学生' }) },
    submitForm() { this.$refs.form.validate(valid => { if (!valid) return; const req = this.form.studentId ? updateStudent(this.form) : addStudent(this.form); req.then(() => { this.$modal.msgSuccess('保存成功'); this.open = false; this.getList() }) }) },
    handleDelete(row) { const ids = row.studentId || this.ids; this.$modal.confirm('确认删除学生编号为 "' + ids + '" 的数据项？').then(() => delStudent(ids)).then(() => { this.getList(); this.$modal.msgSuccess('删除成功') }).catch(() => {}) }
  }
}
</script>
