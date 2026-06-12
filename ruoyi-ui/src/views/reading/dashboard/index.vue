<template>
  <div class="app-container reading-dashboard">
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :lg="6" v-for="item in cards" :key="item.label">
        <div class="metric-card">
          <div class="metric-icon" :class="item.type">
            <i :class="item.icon"></i>
          </div>
          <div class="metric-copy">
            <div class="metric-label">{{ item.label }}</div>
            <div class="metric-value">{{ item.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt16">
      <el-col :xs="24" :lg="14">
        <el-card shadow="never">
          <div slot="header" class="card-head">
            <span>内容结构</span>
            <el-tag size="mini">文章库</el-tag>
          </div>
          <div class="subject-bars">
            <div class="subject-row">
              <span>英语短文</span>
              <el-progress :percentage="englishPercent" color="#1b9aaa" />
            </div>
            <div class="subject-row">
              <span>语文短文</span>
              <el-progress :percentage="chinesePercent" color="#f76c5e" />
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card shadow="never">
          <div slot="header" class="card-head">
            <span>学习质量</span>
            <el-tag size="mini" type="success">近况</el-tag>
          </div>
          <div class="quality-box">
            <div>
              <div class="quality-number">{{ dashboard.averageAccuracy || 0 }}%</div>
              <div class="quality-label">平均答题正确率</div>
            </div>
            <el-progress type="circle" :percentage="Number(dashboard.averageAccuracy || 0)" :width="128" color="#3fa66b" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getReadingDashboard } from '@/api/reading/dashboard'

export default {
  name: 'ReadingDashboard',
  data() {
    return {
      dashboard: {}
    }
  },
  computed: {
    cards() {
      return [
        { label: '文章总数', value: this.dashboard.articleCount || 0, icon: 'el-icon-reading', type: 'teal' },
        { label: '今日打卡', value: this.dashboard.todayCheckinCount || 0, icon: 'el-icon-date', type: 'green' },
        { label: '活跃学生', value: this.dashboard.activeStudentCount || 0, icon: 'el-icon-user', type: 'gold' },
        { label: '发放积分', value: this.dashboard.pointsIssued || 0, icon: 'el-icon-star-on', type: 'coral' }
      ]
    },
    englishPercent() {
      const total = Number(this.dashboard.articleCount || 0)
      if (!total) return 0
      return Math.round((Number(this.dashboard.englishArticleCount || 0) / total) * 100)
    },
    chinesePercent() {
      const total = Number(this.dashboard.articleCount || 0)
      if (!total) return 0
      return Math.round((Number(this.dashboard.chineseArticleCount || 0) / total) * 100)
    }
  },
  created() {
    this.getDashboard()
  },
  methods: {
    getDashboard() {
      getReadingDashboard().then(response => {
        this.dashboard = response.data || {}
      })
    }
  }
}
</script>

<style scoped>
.mt16 {
  margin-top: 16px;
}

.metric-card {
  min-height: 104px;
  margin-bottom: 16px;
  padding: 18px;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  background: #fff;
  display: flex;
  align-items: center;
  gap: 14px;
}

.metric-icon {
  width: 54px;
  height: 54px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
}

.metric-icon.teal {
  color: #0f6e79;
  background: #e3f6f8;
}

.metric-icon.green {
  color: #256342;
  background: #e8f7ee;
}

.metric-icon.gold {
  color: #785200;
  background: #fff6d8;
}

.metric-icon.coral {
  color: #9c342a;
  background: #fff0ee;
}

.metric-label {
  color: #667085;
  font-size: 13px;
}

.metric-value {
  margin-top: 8px;
  color: #17202a;
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.subject-row + .subject-row {
  margin-top: 22px;
}

.subject-row > span {
  display: block;
  margin-bottom: 10px;
  color: #17202a;
  font-weight: 600;
}

.quality-box {
  min-height: 186px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}

.quality-number {
  color: #17202a;
  font-size: 42px;
  font-weight: 700;
  line-height: 1;
}

.quality-label {
  margin-top: 12px;
  color: #667085;
}
</style>
