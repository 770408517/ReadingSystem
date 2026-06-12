<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="学生" prop="studentName"><el-input v-model="queryParams.studentName" placeholder="学生姓名" clearable @keyup.enter.native="handleQuery" /></el-form-item>
      <el-form-item label="年级" prop="gradeLevel"><el-select v-model="queryParams.gradeLevel" clearable><el-option v-for="grade in grades" :key="grade" :label="grade" :value="grade" /></el-select></el-form-item>
      <el-form-item label="学科" prop="subject"><el-select v-model="queryParams.subject" clearable><el-option v-for="item in subjects" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item>
      <el-form-item label="模式" prop="readMode"><el-select v-model="queryParams.readMode" clearable><el-option label="自主阅读" value="silent" /><el-option label="跟读模式" value="follow" /><el-option label="听读模式" value="listen" /></el-select></el-form-item>
      <el-form-item label="日期" prop="checkinDate"><el-date-picker v-model="queryParams.checkinDate" value-format="yyyy-MM-dd" type="date" placeholder="选择日期" /></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['reading:checkin:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['reading:checkin:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="checkinList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="学生" align="center" prop="studentName" width="110" />
      <el-table-column label="年级" align="center" prop="gradeLevel" width="90" />
      <el-table-column label="班级" align="center" prop="className" width="120" />
      <el-table-column label="计划" align="left" prop="planName" min-width="140" :show-overflow-tooltip="true" />
      <el-table-column label="任务" align="left" prop="taskTitle" min-width="150" :show-overflow-tooltip="true" />
      <el-table-column label="文章" align="left" prop="articleTitle" min-width="160" :show-overflow-tooltip="true" />
      <el-table-column label="模式" align="center" prop="readMode" width="90"><template slot-scope="scope">{{ formatMode(scope.row.readMode) }}</template></el-table-column>
      <el-table-column label="状态" align="center" prop="completionStatus" width="90"><template slot-scope="scope">{{ formatStatus(scope.row.completionStatus) }}</template></el-table-column>
      <el-table-column label="音频" align="center" width="80"><template slot-scope="scope"><el-link v-if="scope.row.audioUrl" :href="scope.row.audioUrl" target="_blank">查看</el-link><span v-else>-</span></template></el-table-column>
      <el-table-column label="正确率" align="center" width="90"><template slot-scope="scope">{{ formatAccuracy(scope.row.correctCount, scope.row.totalCount) }}</template></el-table-column>
      <el-table-column label="日期" align="center" prop="checkinDate" width="110" />
      <el-table-column label="操作" align="center" width="90"><template slot-scope="scope"><el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['reading:checkin:remove']">删除</el-button></template></el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script>
import { listCheckin, delCheckin } from '@/api/reading/checkin'

export default {
  name: 'ReadingCheckin',
  data() {
    return {
      loading: true,
      ids: [],
      multiple: true,
      showSearch: true,
      total: 0,
      checkinList: [],
      grades: ['一年级', '二年级', '三年级', '四年级', '五年级', '六年级', '七年级', '八年级', '九年级'],
      subjects: [{ label: '语文', value: 'chinese' }, { label: '英语', value: 'english' }, { label: '数学', value: 'math' }, { label: '科学', value: 'science' }, { label: '历史', value: 'history' }],
      queryParams: { pageNum: 1, pageSize: 10, studentName: undefined, gradeLevel: undefined, subject: undefined, readMode: undefined, checkinDate: undefined }
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listCheckin(this.queryParams).then(res => {
        this.checkinList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    formatMode(value) {
      return { silent: '自主阅读', follow: '跟读模式', listen: '听读模式' }[value] || value
    },
    formatStatus(value) {
      return { todo: '待完成', done: '已完成', late: '逾期完成' }[value] || value
    },
    formatAccuracy(correct, total) {
      const c = Number(correct || 0)
      const t = Number(total || 0)
      return t ? Math.round((c / t) * 100) + '%' : '0%'
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.resetForm('queryForm'); this.handleQuery() },
    handleSelectionChange(selection) { this.ids = selection.map(item => item.checkinId); this.multiple = !selection.length },
    handleDelete(row) {
      const checkinIds = row.checkinId || this.ids
      this.$modal.confirm('确认删除打卡编号为 "' + checkinIds + '" 的数据项？').then(() => delCheckin(checkinIds)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('reading/checkin/export', { ...this.queryParams }, `reading_checkin_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
