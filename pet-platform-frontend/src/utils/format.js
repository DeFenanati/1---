/**
 * 日期格式化
 * @param {string|number|Date} date - 日期
 * @param {string} fmt - 格式，默认 YYYY-MM-DD HH:mm:ss
 * @returns {string}
 */
export function formatDate(date, fmt = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''

  const map = {
    'YYYY': d.getFullYear(),
    'MM': String(d.getMonth() + 1).padStart(2, '0'),
    'DD': String(d.getDate()).padStart(2, '0'),
    'HH': String(d.getHours()).padStart(2, '0'),
    'mm': String(d.getMinutes()).padStart(2, '0'),
    'ss': String(d.getSeconds()).padStart(2, '0')
  }

  let result = fmt
  for (const [key, value] of Object.entries(map)) {
    result = result.replace(key, value)
  }
  return result
}

/**
 * 金额格式化
 * @param {number} amount - 金额
 * @returns {string}
 */
export function formatMoney(amount) {
  if (amount === null || amount === undefined) return '¥0.00'
  return '¥' + Number(amount).toFixed(2)
}

/**
 * 订单状态文字映射
 * @param {string} status
 * @returns {string}
 */
export function getOrderStatusText(status) {
  const map = {
    'pending': '待付款',
    'paid': '已付款',
    'shipped': '已发货',
    'completed': '已完成',
    'cancelled': '已取消',
    'refunded': '已退款'
  }
  return map[status] || '未知状态'
}

/**
 * 预约状态文字映射
 * @param {string} status
 * @returns {string}
 */
export function getAppointmentStatusText(status) {
  const map = {
    'pending': '待确认',
    'confirmed': '已确认',
    'in_progress': '进行中',
    'completed': '已完成',
    'cancelled': '已取消',
    'rejected': '已拒绝'
  }
  return map[status] || '未知状态'
}

/**
 * 审核状态文字映射
 * @param {string} status
 * @returns {string}
 */
export function getAuditStatusText(status) {
  const map = {
    'pending': '待审核',
    'approved': '已通过',
    'rejected': '已拒绝'
  }
  return map[status] || '未知状态'
}
