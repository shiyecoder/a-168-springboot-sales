/**
 * 日期格式化工具模块
 * 提供通用的日期格式化方法
 */

/**
 * 通用日期格式化函数
 * @param {Date|string|number} date - 日期对象、日期字符串或时间戳
 * @param {string} format - 格式模板，如 'yyyy-MM-dd HH:mm:ss'
 * @returns {string} 格式化后的日期字符串
 */
export function formatDate(date, format = 'yyyy-MM-dd') {
  if (!date) return ''
  // 支持字符串和时间戳类型
  if (typeof date === 'string' || typeof date === 'number') {
    date = new Date(date)
  }
  // 无效日期返回空字符串
  if (isNaN(date.getTime())) return ''

  const padZero = (num, len = 2) => String(num).padStart(len, '0')

  const map = {
    'yyyy': date.getFullYear(),
    'MM': padZero(date.getMonth() + 1),
    'dd': padZero(date.getDate()),
    'HH': padZero(date.getHours()),
    'mm': padZero(date.getMinutes()),
    'ss': padZero(date.getSeconds())
  }

  let result = format
  for (const [key, value] of Object.entries(map)) {
    result = result.replace(key, value)
  }
  return result
}

/**
 * 格式化为日期时间（yyyy-MM-dd HH:mm:ss）
 * @param {Date|string|number} date - 日期
 * @returns {string} 格式化后的日期时间字符串
 */
export function formatDateTime(date) {
  return formatDate(date, 'yyyy-MM-dd HH:mm:ss')
}

/**
 * 格式化为日期（yyyy-MM-dd）
 * @param {Date|string|number} date - 日期
 * @returns {string} 格式化后的日期字符串
 */
export function formatDateOnly(date) {
  return formatDate(date, 'yyyy-MM-dd')
}
