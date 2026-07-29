export const formatNumber = (num: number | string): string => {
  const n = Number(num)
  if (isNaN(n)) return '0'
  return n.toLocaleString('zh-CN')
}

export const formatScore = (score: number | string): string => {
  const s = Number(score)
  if (isNaN(s)) return '0'
  return s.toFixed(0)
}

export const formatPercent = (value: number, total: number): string => {
  if (total === 0) return '0%'
  return ((value / total) * 100).toFixed(1) + '%'
}

export const formatDate = (date: string | Date, format = 'YYYY-MM-DD'): string => {
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

export const formatTimeAgo = (date: string | Date): string => {
  const d = new Date(date)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  
  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)
  
  if (days > 0) return `${days}天前`
  if (hours > 0) return `${hours}小时前`
  if (minutes > 0) return `${minutes}分钟前`
  return '刚刚'
}

export const debounce = <T extends (...args: any[]) => any>(
  func: T,
  wait: number = 300
): ((...args: Parameters<T>) => void) => {
  let timeout: ReturnType<typeof setTimeout> | null = null
  
  return function(this: any, ...args: Parameters<T>) {
    if (timeout) clearTimeout(timeout)
    timeout = setTimeout(() => {
      func.apply(this, args)
    }, wait)
  }
}

export const throttle = <T extends (...args: any[]) => any>(
  func: T,
  wait: number = 300
): ((...args: Parameters<T>) => void) => {
  let timeout: ReturnType<typeof setTimeout> | null = null
  let previous = 0
  
  return function(this: any, ...args: Parameters<T>) {
    const now = Date.now()
    const remaining = wait - (now - previous)
    
    if (remaining <= 0 || remaining > wait) {
      if (timeout) {
        clearTimeout(timeout)
        timeout = null
      }
      previous = now
      func.apply(this, args)
    } else if (!timeout) {
      timeout = setTimeout(() => {
        previous = Date.now()
        timeout = null
        func.apply(this, args)
      }, remaining)
    }
  }
}

export const generateUUID = (): string => {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const r = Math.random() * 16 | 0
    const v = c === 'x' ? r : (r & 0x3 | 0x8)
    return v.toString(16)
  })
}

export const cloneDeep = <T>(obj: T): T => {
  if (obj === null || typeof obj !== 'object') return obj
  if (obj instanceof Date) return new Date(obj.getTime()) as any
  if (obj instanceof Array) return obj.map(item => cloneDeep(item)) as any
  
  const clonedObj = {} as T
  for (const key in obj) {
    if (obj.hasOwnProperty(key)) {
      clonedObj[key] = cloneDeep(obj[key])
    }
  }
  return clonedObj
}

export const isValidPhone = (phone: string): boolean => {
  return /^1[3-9]\d{9}$/.test(phone)
}

export const isValidCode = (code: string): boolean => {
  return /^\d{4,6}$/.test(code)
}

export const isValidPassword = (password: string): boolean => {
  return password.length >= 6 && password.length <= 20
}

export const maskPhone = (phone: string): string => {
  if (!phone || phone.length !== 11) return phone
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

export const maskName = (name: string): string => {
  if (!name || name.length < 2) return name
  return name[0] + '*'.repeat(name.length - 1)
}

export const getAdmisssionRateLevel = (rate: number): 'low' | 'medium' | 'high' => {
  if (rate >= 80) return 'high'
  if (rate >= 50) return 'medium'
  return 'low'
}

export const getRiskLevelText = (level: 'low' | 'medium' | 'high'): string => {
  const map = {
    low: '低风险',
    medium: '中等风险',
    high: '高风险'
  }
  return map[level]
}

export const getRiskLevelColor = (level: 'low' | 'medium' | 'high'): string => {
  const map = {
    low: '#52c41a',
    medium: '#faad14',
    high: '#ff4d4f'
  }
  return map[level]
}

export const calculateMatchScore = (
  userScore: number,
  schoolMinScore: number,
  schoolAvgScore: number
): number => {
  if (userScore >= schoolAvgScore) return 100
  if (userScore >= schoolMinScore) {
    return Math.round(50 + ((userScore - schoolMinScore) / (schoolAvgScore - schoolMinScore)) * 50)
  }
  return Math.round((userScore / schoolMinScore) * 50)
}
