<template>
  <div class="page">
    <header class="topbar">
      <div class="left">
        <h2>使用情况</h2>
        <p class="desc">展示您最近7天的每日使用次数（每发送一条消息计 1 次）。</p>
      </div>
      <div class="right">
        <router-link class="btn btn-ghost" to="/home">返回总览</router-link>
        <router-link class="btn btn-ghost" to="/chat">返回聊天</router-link>
      </div>
    </header>

    <div class="card">
      <h3 class="section-title">每日使用次数</h3>
      <div class="chart-container">
        <div ref="chartRef" class="chart"></div>
        <div v-if="loading" class="loading-overlay">
          <div class="loading-spinner">加载中...</div>
        </div>
        <div v-if="error" class="error-overlay">
          <div class="message err">{{ error }}</div>
        </div>
      </div>
      <div v-if="debugInfo && !loading && !error" class="debug-info">
        <p>数据点数量: {{ debugInfo.dataCount }}</p>
        <p>日期范围: {{ debugInfo.dateRange }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getDailyUsage } from '../api/usage'

const chartRef = ref(null)
const loading = ref(true)
const error = ref('')
const debugInfo = ref(null)
let chartInstance = null

function formatDateLabel(dateStr) {
  const d = new Date(dateStr)
  const m = d.getMonth() + 1
  const day = d.getDate()
  const week = ['日', '一', '二', '三', '四', '五', '六'][d.getDay()]
  return `${m}/${day} 周${week}`
}

async function loadChart() {
  loading.value = true
  error.value = ''
  debugInfo.value = null
  
  // 显示最近7天
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 6)
  const startStr = start.toISOString().slice(0, 10)
  const endStr = end.toISOString().slice(0, 10)

  console.log('请求使用统计数据:', { startStr, endStr })

  try {
    const res = await getDailyUsage(startStr, endStr)
    console.log('使用统计响应:', res)
    
    if (res.code !== 200) {
      error.value = res.message || '加载失败'
      loading.value = false
      return
    }
    
    const list = res.data || []
    console.log('使用统计数据:', list)
    
    // 生成完整的7天数据结构
    const finalList = []
    for (let i = 6; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      const dateStr = date.toISOString().slice(0, 10)
      
      // 查找后端返回的数据中是否有这一天的记录
      const found = list.find(item => item.date === dateStr)
      
      finalList.push({
        date: dateStr,
        count: found ? found.count : 0
      })
    }
    console.log('补全后的7天数据:', finalList)
    
    const xData = finalList.map((item) => formatDateLabel(item.date))
    const yData = finalList.map((item) => item.count)
    
    debugInfo.value = {
      dataCount: finalList.length,
      dateRange: `${startStr} 至 ${endStr}`
    }
    
    console.log('图表数据:', { xData, yData })

    // 等待DOM更新
    await new Promise(resolve => setTimeout(resolve, 100))
    
    if (!chartRef.value) {
      console.error('chartRef.value 不存在')
      error.value = '图表容器未找到'
      loading.value = false
      return
    }
    
    console.log('图表容器尺寸:', {
      width: chartRef.value.offsetWidth,
      height: chartRef.value.offsetHeight
    })
    
    console.log('初始化图表...')
    if (!chartInstance) {
      chartInstance = echarts.init(chartRef.value)
      console.log('图表实例已创建')
    } else {
      chartInstance.clear()
    }
    
    const option = {
      title: {
        text: '最近7天使用统计',
        left: 'center',
        textStyle: {
          fontSize: 15,
          fontWeight: '600',
          color: '#18181b',
          fontFamily: '-apple-system, BlinkMacSystemFont, "SF Pro Display", sans-serif'
        }
      },
      tooltip: {
        trigger: 'axis',
        formatter: '{b}<br/>使用次数: {c}',
        backgroundColor: 'rgba(255, 255, 255, 0.98)',
        borderColor: '#e4e4e7',
        borderWidth: 1,
        textStyle: {
          color: '#18181b',
          fontSize: 13
        },
        padding: [12, 16],
        extraCssText: 'box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.06), 0 2px 4px -1px rgba(0, 0, 0, 0.04); border-radius: 10px;'
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: xData,
        axisLabel: {
          rotate: 45,
          color: '#71717a',
          fontSize: 12,
          fontFamily: '-apple-system, BlinkMacSystemFont, sans-serif'
        },
        axisLine: {
          lineStyle: {
            color: '#e4e4e7'
          }
        },
        axisTick: {
          show: false
        }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        name: '使用次数',
        nameTextStyle: {
          color: '#71717a',
          fontSize: 12,
          fontFamily: '-apple-system, BlinkMacSystemFont, sans-serif'
        },
        axisLabel: {
          color: '#71717a',
          fontSize: 12
        },
        axisLine: {
          show: false
        },
        axisTick: {
          show: false
        },
        splitLine: {
          lineStyle: {
            color: '#f4f4f5',
            type: 'solid'
          }
        }
      },
      series: [
        {
          name: '使用次数',
          data: yData,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          itemStyle: {
            color: '#8b5cf6',
            borderWidth: 2,
            borderColor: '#fff'
          },
          lineStyle: {
            width: 3,
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 1,
              y2: 0,
              colorStops: [
                { offset: 0, color: '#8b5cf6' },
                { offset: 1, color: '#06b6d4' }
              ]
            }
          },
          areaStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(139, 92, 246, 0.2)' },
                { offset: 1, color: 'rgba(6, 182, 212, 0.05)' }
              ]
            }
          },
          emphasis: {
            itemStyle: {
              color: '#8b5cf6',
              borderColor: '#fff',
              borderWidth: 3,
              shadowBlur: 10,
              shadowColor: 'rgba(139, 92, 246, 0.4)'
            }
          }
        }
      ]
    }
    
    console.log('设置图表配置:', option)
    chartInstance.setOption(option)
    console.log('图表渲染完成')
    
  } catch (e) {
    console.error('加载图表失败:', e)
    error.value = e.message || '加载失败'
  } finally {
    loading.value = false
  }
}

const onResize = () => {
  if (chartInstance) {
    console.log('调整图表大小')
    chartInstance.resize()
  }
}

onMounted(() => {
  console.log('Usage组件已挂载')
  loadChart()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  console.log('Usage组件即将卸载')
  window.removeEventListener('resize', onResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: var(--space-8);
  position: relative;
  overflow: hidden;
  background: 
    radial-gradient(at 0% 0%, var(--aurora-1) 0px, transparent 50%),
    radial-gradient(at 100% 0%, var(--aurora-2) 0px, transparent 50%),
    radial-gradient(at 100% 100%, var(--aurora-3) 0px, transparent 50%),
    radial-gradient(at 0% 100%, var(--aurora-4) 0px, transparent 50%),
    var(--gray-50);
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-4);
  margin-bottom: var(--space-8);
  padding: var(--space-6) var(--space-8);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  border: var(--glass-border);
  box-shadow: var(--glass-shadow);
  color: var(--text-primary);
}

.left h2 {
  margin: 0;
  font-size: var(--text-2xl);
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.02em;
}

.desc {
  margin: var(--space-1) 0 0;
  color: var(--text-secondary);
  font-size: var(--text-sm);
}

.right {
  display: flex;
  gap: var(--space-3);
}

.card {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  padding: var(--space-8);
  box-shadow: var(--glass-shadow);
  border: var(--glass-border);
  margin-bottom: var(--space-6);
}

.section-title {
  margin: 0 0 var(--space-8);
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--text-primary);
  text-align: center;
  letter-spacing: -0.01em;
}

.chart-container {
  position: relative;
  width: 100%;
}

.chart {
  width: 100%;
  height: 500px;
}

.loading-overlay,
.error-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--glass-bg);
  backdrop-filter: blur(var(--blur-sm));
  z-index: 10;
  border-radius: var(--radius-lg);
}

.loading-spinner {
  padding: var(--space-10);
  text-align: center;
  color: var(--text-secondary);
  font-size: var(--text-base);
  font-weight: 500;
}

.btn {
  padding: var(--space-2) var(--space-6);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-full);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  color: var(--text-primary) !important;
  cursor: pointer;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-sm);
  font-weight: 600;
  transition: all var(--transition-base);
  font-family: var(--font-system);
}

.btn:hover {
  background: var(--color-white);
  color: #000 !important;
  border-color: var(--color-white);
  transform: translateY(-1px);
}

.message.err {
  margin-top: var(--space-3);
  padding: var(--space-3) var(--space-4);
  border-radius: var(--radius-md);
  font-size: var(--text-sm);
  background: rgba(239, 68, 68, 0.08);
  color: var(--color-error);
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.debug-info {
  margin-top: var(--space-6);
  padding: var(--space-4);
  background: rgba(255, 255, 255, 0.05);
  border-radius: var(--radius-md);
  font-size: var(--text-sm);
  color: var(--text-muted);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.debug-info p {
  margin: var(--space-1) 0;
}

@media (max-width: 1200px) {
  .chart {
    height: 450px;
  }
}

@media (max-width: 768px) {
  .page {
    padding: var(--space-4);
  }
  
  .topbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .chart {
    height: 350px;
  }
}

@media (max-width: 480px) {
  .chart {
    height: 300px;
  }
}
</style>
