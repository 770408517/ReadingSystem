<template>
  <div class="app-container reading-workspace">
    <el-row :gutter="16">
      <el-col :span="7">
        <el-card shadow="never">
          <div slot="header">阅读任务</div>
          <el-form size="small" label-width="72px">
            <el-form-item label="学生">
              <el-select v-model="activeStudentId" filterable placeholder="选择学生" @change="loadCheckins">
                <el-option v-for="student in studentOptions" :key="student.studentId" :label="student.studentName + ' / ' + student.gradeLevel" :value="student.studentId" />
              </el-select>
            </el-form-item>
          </el-form>
          <el-table :data="taskList" height="560" @row-click="selectTask" highlight-current-row>
            <el-table-column label="任务" prop="taskTitle" min-width="140" />
            <el-table-column label="期限" width="92"><template slot-scope="scope">{{ formatDue(scope.row.dueType) }}</template></el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="17">
        <el-card shadow="never" v-if="activeTask">
          <div slot="header" class="workspace-header">
            <span>{{ activeTask.taskTitle }}</span>
            <el-tag size="mini">{{ activeTask.planName }}</el-tag>
          </div>
          <el-descriptions :column="3" border size="small">
            <el-descriptions-item label="文章">{{ article.title }}</el-descriptions-item>
            <el-descriptions-item label="学科">{{ formatSubject(article.subject) }}</el-descriptions-item>
            <el-descriptions-item label="年级">{{ article.gradeLevel }}</el-descriptions-item>
            <el-descriptions-item label="完成要求" :span="3">{{ activeTask.requirement }}</el-descriptions-item>
          </el-descriptions>

          <el-divider content-position="left">标准阅读示范</el-divider>
          <div class="demo-box">
            <audio v-if="article.demoAudioUrl" :src="article.demoAudioUrl" controls />
            <span v-else class="muted">未配置示范音频</span>
            <p>{{ article.demoText || '老师可在文章管理中维护标准朗读文案和音频。' }}</p>
          </div>

          <el-divider content-position="left">阅读正文</el-divider>
          <div class="mode-summary">
            <el-alert :title="modeSummary" type="info" :closable="false" show-icon />
          </div>
          <div v-if="submitForm.readMode !== 'silent'" class="reader-player">
            <div class="player-toolbar">
              <div class="player-actions">
                <el-button type="primary" size="mini" icon="el-icon-video-play" :disabled="!canPlaySpeech" @click="playSpeech">{{ submitForm.readMode === 'follow' ? '系统读一句' : '播放' }}</el-button>
                <el-button size="mini" icon="el-icon-video-pause" :disabled="!isSpeechPlaying" @click="pauseSpeech">暂停</el-button>
                <el-button size="mini" icon="el-icon-refresh-right" :disabled="!isSpeechPaused" @click="resumeSpeech">继续</el-button>
                <el-button size="mini" icon="el-icon-close" :disabled="speechState === 'idle'" @click="stopSpeech">停止</el-button>
                <el-button v-if="submitForm.readMode === 'follow'" type="success" size="mini" icon="el-icon-right" :disabled="!canConfirmFollow" @click="confirmFollowSentence">我已跟读，下一句</el-button>
              </div>
              <div class="player-status">
                <span v-if="!speechSupported" class="muted">当前浏览器不支持 Web Speech API</span>
                <span v-else>{{ speechProgressText }}</span>
              </div>
            </div>
            <div v-if="submitForm.readMode === 'listen'" class="player-settings">
              <span>语速</span>
              <el-slider v-model="speechRate" :min="0.6" :max="1.4" :step="0.1" :show-tooltip="false" class="rate-slider" />
              <el-checkbox v-model="loopPlay">循环播放</el-checkbox>
            </div>
            <div v-if="submitForm.readMode === 'follow'" class="follow-tip">
              系统每次只朗读当前句。听完后请小朋友跟读，再点击“我已跟读，下一句”。
            </div>
          </div>
          <div class="article-content">
            <p
              v-for="(sentence, index) in articleSentences"
              :key="index"
              class="sentence-line"
              :class="{ active: index === currentSentenceIndex, read: index < currentSentenceIndex, clickable: submitForm.readMode !== 'silent' }"
              @click="playFromSentence(index)"
            >
              <span class="sentence-index">{{ index + 1 }}</span>
              <span>{{ sentence }}</span>
            </p>
            <p v-if="!articleSentences.length" class="muted">暂无正文内容</p>
          </div>

          <el-divider content-position="left">提交阅读</el-divider>
          <el-form ref="submitForm" :model="submitForm" label-width="96px">
            <el-form-item label="阅读模式">
              <el-radio-group v-model="submitForm.readMode">
                <el-radio-button label="silent">自主阅读</el-radio-button>
                <el-radio-button label="listen">听读模式</el-radio-button>
                <el-radio-button label="follow" :disabled="activeTask.followRequired === '1'">跟读模式</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="阅读时长">
              <el-input-number v-model="submitForm.durationSeconds" :min="0" :max="7200" controls-position="right" /> 秒
            </el-form-item>
            <el-form-item label="答题结果">
              <el-input-number v-model="submitForm.correctCount" :min="0" :max="99" controls-position="right" /> /
              <el-input-number v-model="submitForm.totalCount" :min="0" :max="99" controls-position="right" />
            </el-form-item>
            <el-form-item label="阅读音频">
              <el-input v-model="submitForm.audioUrl" placeholder="上传后自动填入，或手动填写音频URL">
                <el-upload slot="append" :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false" :on-success="handleUploadSuccess">
                  <el-button icon="el-icon-upload">上传</el-button>
                </el-upload>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-check" @click="submitReading">提交完成</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        <el-empty v-else description="请选择左侧阅读任务" />
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'
import { listStudent } from '@/api/reading/student'
import { listTask } from '@/api/reading/task'
import { getArticle } from '@/api/reading/article'
import { addCheckin } from '@/api/reading/checkin'

export default {
  name: 'ReadingWorkspace',
  data() {
    return {
      studentOptions: [],
      taskList: [],
      activeStudentId: undefined,
      activeTask: null,
      article: {},
      uploadUrl: process.env.VUE_APP_BASE_API + '/common/upload',
      uploadHeaders: { Authorization: 'Bearer ' + getToken() },
      submitForm: { readMode: 'follow', durationSeconds: 0, correctCount: 0, totalCount: 0, audioUrl: '' },
      speechState: 'idle',
      currentSentenceIndex: -1,
      currentUtterance: null,
      speechSessionId: 0,
      speechRate: 1,
      speechPitch: 1,
      loopPlay: false,
      waitingFollow: false,
      voiceOptions: [],
      subjects: [{ label: '语文', value: 'chinese' }, { label: '英语', value: 'english' }, { label: '数学', value: 'math' }, { label: '科学', value: 'science' }, { label: '历史', value: 'history' }]
    }
  },
  computed: {
    articleSentences() {
      return this.splitSentences(this.article.content)
    },
    speechSupported() {
      return typeof window !== 'undefined' && 'speechSynthesis' in window && 'SpeechSynthesisUtterance' in window
    },
    canPlaySpeech() {
      return this.speechSupported && this.articleSentences.length > 0 && this.speechState !== 'playing'
    },
    isSpeechPlaying() {
      return this.speechState === 'playing'
    },
    isSpeechPaused() {
      return this.speechState === 'paused'
    },
    speechProgressText() {
      if (!this.articleSentences.length) return '暂无可朗读内容'
      if (this.currentSentenceIndex < 0) return '准备播放'
      if (this.submitForm.readMode === 'follow' && this.waitingFollow) {
        return `第 ${this.currentSentenceIndex + 1} 句：等待跟读`
      }
      return `第 ${this.currentSentenceIndex + 1} / ${this.articleSentences.length} 句`
    },
    modeSummary() {
      const map = {
        silent: '自主阅读：小朋友自己阅读正文，不显示系统播放按钮。',
        listen: '听读模式：系统连续朗读全文，可调整语速，也可以循环播放。',
        follow: '跟读模式：系统先读一句，小朋友跟读一句，再进入下一句。'
      }
      return map[this.submitForm.readMode] || ''
    },
    canConfirmFollow() {
      return this.submitForm.readMode === 'follow' && this.waitingFollow && this.currentSentenceIndex >= 0
    }
  },
  watch: {
    'submitForm.readMode'() {
      this.stopSpeech()
    }
  },
  created() {
    listStudent({ pageNum: 1, pageSize: 300, status: '0' }).then(res => { this.studentOptions = res.rows || []; if (this.studentOptions.length) this.activeStudentId = this.studentOptions[0].studentId })
    this.loadCheckins()
  },
  mounted() {
    this.loadVoiceOptions()
    if (this.speechSupported) {
      window.speechSynthesis.onvoiceschanged = this.loadVoiceOptions
    }
  },
  beforeDestroy() {
    this.stopSpeech()
    if (this.speechSupported) {
      window.speechSynthesis.onvoiceschanged = null
    }
  },
  methods: {
    loadCheckins() {
      listTask({ pageNum: 1, pageSize: 300 }).then(res => { this.taskList = res.rows || [] })
    },
    selectTask(row) {
      this.stopSpeech()
      this.activeTask = row
      this.submitForm = { readMode: row.followRequired === '1' ? 'listen' : 'follow', durationSeconds: 0, correctCount: 0, totalCount: 0, audioUrl: '' }
      getArticle(row.articleId).then(res => {
        this.article = res.data || {}
        this.currentSentenceIndex = -1
      })
    },
    formatDue(v) { return { today: '今日', week: '本周', custom: '指定' }[v] || v },
    formatSubject(v) { const item = this.subjects.find(i => i.value === v); return item ? item.label : v },
    splitSentences(text) {
      if (!text) return []
      const matches = String(text)
        .replace(/\r\n/g, '\n')
        .match(/[^。！？!?；;\n]+[。！？!?；;]?/g)
      return (matches || []).map(item => item.trim()).filter(Boolean)
    },
    loadVoiceOptions() {
      if (!this.speechSupported) return
      const voices = window.speechSynthesis.getVoices() || []
      this.voiceOptions = voices
    },
    getSelectedVoice() {
      return this.voiceOptions.find(item => item.voiceURI === this.article.speechVoiceUri)
    },
    playSpeech() {
      const startIndex = this.currentSentenceIndex >= 0 && this.currentSentenceIndex < this.articleSentences.length ? this.currentSentenceIndex : 0
      this.playFromSentence(startIndex)
    },
    playFromSentence(index) {
      if (!this.speechSupported || !this.articleSentences.length) return
      if (this.submitForm.readMode === 'silent') return
      this.speechSessionId += 1
      this.waitingFollow = false
      window.speechSynthesis.cancel()
      this.speakSentence(index, this.speechSessionId)
    },
    speakSentence(index, sessionId) {
      if (!this.speechSupported || index >= this.articleSentences.length) {
        this.finishSpeech()
        return
      }
      this.currentSentenceIndex = index
      this.speechState = 'playing'
      const utterance = new SpeechSynthesisUtterance(this.articleSentences[index])
      const voice = this.getSelectedVoice()
      if (voice) {
        utterance.voice = voice
        utterance.lang = voice.lang
      } else {
        utterance.lang = this.article.subject === 'english' ? 'en-US' : 'zh-CN'
      }
      utterance.rate = this.speechRate
      utterance.pitch = this.speechPitch
      utterance.onend = () => {
        if (this.speechState === 'playing' && sessionId === this.speechSessionId && this.submitForm.readMode === 'follow') {
          this.speechState = 'idle'
          this.currentUtterance = null
          this.waitingFollow = true
          return
        }
        if (this.speechState === 'playing' && sessionId === this.speechSessionId && this.submitForm.readMode === 'listen') {
          this.speakSentence(index + 1, sessionId)
        }
      }
      utterance.onerror = () => {
        if (sessionId !== this.speechSessionId) return
        this.speechState = 'idle'
        this.currentUtterance = null
        this.$modal.msgError('朗读播放失败，请检查浏览器语音支持')
      }
      this.currentUtterance = utterance
      window.speechSynthesis.speak(utterance)
    },
    confirmFollowSentence() {
      if (!this.canConfirmFollow) return
      const nextIndex = this.currentSentenceIndex + 1
      if (nextIndex >= this.articleSentences.length) {
        this.finishSpeech()
        return
      }
      this.playFromSentence(nextIndex)
    },
    pauseSpeech() {
      if (!this.speechSupported || this.speechState !== 'playing') return
      window.speechSynthesis.pause()
      this.speechState = 'paused'
    },
    resumeSpeech() {
      if (!this.speechSupported || this.speechState !== 'paused') return
      window.speechSynthesis.resume()
      this.speechState = 'playing'
    },
    stopSpeech() {
      if (this.speechSupported) {
        this.speechSessionId += 1
        window.speechSynthesis.cancel()
      }
      this.speechState = 'idle'
      this.currentSentenceIndex = -1
      this.currentUtterance = null
      this.waitingFollow = false
    },
    finishSpeech() {
      if (this.submitForm.readMode === 'listen' && this.loopPlay && this.articleSentences.length) {
        this.playFromSentence(0)
        return
      }
      this.speechState = 'idle'
      this.currentUtterance = null
      this.waitingFollow = false
      this.currentSentenceIndex = this.articleSentences.length ? this.articleSentences.length - 1 : -1
    },
    handleUploadSuccess(res) {
      if (res && res.code === 200) {
        this.submitForm.audioUrl = res.url
        this.$modal.msgSuccess('上传成功')
      } else {
        this.$modal.msgError(res.msg || '上传失败')
      }
    },
    submitReading() {
      if (!this.activeStudentId) return this.$modal.msgWarning('请先选择学生')
      const student = this.studentOptions.find(i => i.studentId === this.activeStudentId) || {}
      const payload = {
        planId: this.activeTask.planId,
        taskId: this.activeTask.taskId,
        studentId: student.studentId,
        studentName: student.studentName,
        gradeLevel: student.gradeLevel,
        className: student.className,
        articleId: this.activeTask.articleId,
        subject: this.article.subject,
        checkinDate: this.parseTime(new Date(), '{y}-{m}-{d}'),
        completionStatus: 'done',
        readMode: this.submitForm.readMode,
        durationSeconds: this.submitForm.durationSeconds,
        correctCount: this.submitForm.correctCount,
        totalCount: this.submitForm.totalCount,
        pointsEarned: 10 + Number(this.submitForm.correctCount || 0) * 5,
        audioUrl: this.submitForm.audioUrl
      }
      addCheckin(payload).then(() => this.$modal.msgSuccess('阅读记录已提交'))
    }
  }
}
</script>

<style scoped>
.workspace-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.demo-box {
  line-height: 1.8;
}
.demo-box audio {
  width: 100%;
  margin-bottom: 8px;
}
.mode-summary {
  margin-bottom: 12px;
}
.reader-player {
  margin-bottom: 12px;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #f8fafc;
}
.player-toolbar,
.player-settings {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.player-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.player-actions .el-button + .el-button {
  margin-left: 0;
}
.player-status {
  min-width: 130px;
  color: #606266;
  text-align: right;
}
.player-settings {
  margin-top: 10px;
  justify-content: flex-start;
  color: #606266;
}
.follow-tip {
  margin-top: 10px;
  color: #606266;
}
.rate-slider {
  width: 180px;
}
.article-content {
  white-space: pre-wrap;
  line-height: 2;
  font-size: 16px;
  color: #303133;
}
.sentence-line {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin: 0 0 8px;
  padding: 8px 10px;
  border-radius: 4px;
  transition: background-color 0.2s ease, color 0.2s ease;
}
.sentence-line.clickable {
  cursor: pointer;
}
.sentence-line.clickable:hover {
  background: #eef5ff;
}
.sentence-line.active {
  background: #e6f7ff;
  color: #096dd9;
  font-weight: 600;
}
.sentence-line.read {
  color: #909399;
}
.sentence-index {
  flex: 0 0 24px;
  height: 24px;
  margin-top: 4px;
  border-radius: 50%;
  background: #edf2f7;
  color: #606266;
  font-size: 12px;
  line-height: 24px;
  text-align: center;
}
.sentence-line.active .sentence-index {
  background: #1890ff;
  color: #fff;
}
.muted {
  color: #909399;
}
</style>
