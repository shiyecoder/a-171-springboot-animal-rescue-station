/**
 * 全局时间格式化工具函数
 * 统一处理系统中所有时间格式化需求
 */

/**
 * 格式化时间为指定格式
 * @param {string|Date|number} time - 时间值，支持字符串、Date对象、时间戳
 * @param {string} format - 格式化模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return ''
  const date = time instanceof Date ? time : new Date(time)
  if (isNaN(date.getTime())) return ''

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化为日期（不含时间）
 * @param {string|Date|number} time - 时间值
 * @returns {string} YYYY-MM-DD格式的日期字符串
 */
export function formatDate(time) {
  return formatTime(time, 'YYYY-MM-DD')
}

/**
 * 获取相对时间描述（如"3分钟前"、"2小时前"）
 * @param {string|Date|number} time - 时间值
 * @returns {string} 相对时间描述
 */
export function timeAgo(time) {
  if (!time) return ''
  const date = time instanceof Date ? time : new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  const month = 30 * day

  if (diff < minute) return '刚刚'
  if (diff < hour) return Math.floor(diff / minute) + '分钟前'
  if (diff < day) return Math.floor(diff / hour) + '小时前'
  if (diff < month) return Math.floor(diff / day) + '天前'
  return formatTime(time, 'YYYY-MM-DD')
}
