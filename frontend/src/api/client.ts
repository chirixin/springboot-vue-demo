import axios from 'axios'

const api = axios.create({
  withCredentials: true
})

export function postForm(url: string, data: Record<string, any>) {
  const body = new URLSearchParams()
  Object.keys(data || {}).forEach((k) => {
    const v = data[k]
    if (v !== undefined && v !== null) body.append(k, String(v))
  })
  return api.post(url, body, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
    }
  })
}

// 新增：用于上传文件（multipart/form-data）
export function postFile(url: string, data: FormData) {
  return api.post(url, data, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}


// 在文件末尾添加
export function get(url: string, config?: any) {
  return api.get(url, config)
}

export default api