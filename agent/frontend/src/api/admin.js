import request from './request'

/**
 * 管理员API
 */

export function uploadDocument(data) {
  return request({
    url: '/api/document/upload',
    method: 'post',
    data
  })
}

export function uploadPdfDocument(formData) {
  return request({
    url: '/api/document/upload/pdf',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function getPromptConfig() {
  return request({
    url: '/api/admin/prompt',
    method: 'get'
  })
}

export function updatePromptConfig(data) {
  return request({
    url: '/api/admin/prompt',
    method: 'put',
    data
  })
}

// 用户管理
export function listUsers(params) {
  return request({
    url: '/api/admin/user',
    method: 'get',
    params
  })
}

export function createUser(data) {
  return request({
    url: '/api/admin/user',
    method: 'post',
    data
  })
}

export function deleteUser(username) {
  return request({
    url: `/api/admin/user/${username}`,
    method: 'delete'
  })
}

export function updateUser(username, data) {
  return request({
    url: `/api/admin/user/${username}`,
    method: 'put',
    data
  })
}

// 文档管理
export function listDocuments() {
  return request({
    url: '/api/document/list',
    method: 'get'
  })
}

export function deleteDocument(documentId) {
  return request({
    url: `/api/document/${documentId}`,
    method: 'delete'
  })
}

export function updateDocument(documentId, data) {
  return request({
    url: `/api/document/${documentId}`,
    method: 'put',
    data
  })
}

// 只更新文档元数据（标题和metadata），不修改内容
export function updateDocumentMetadata(documentId, data) {
  return request({
    url: `/api/document/${documentId}/metadata`,
    method: 'put',
    data
  })
}

// 下载文档
export function downloadDocument(documentId) {
  return request({
    url: `/api/document/download/${documentId}`,
    method: 'get',
    responseType: 'blob'
  })
}

// 预览文档
export function previewDocument(documentId) {
  return `/api/document/preview/${documentId}`
}

// 查询文档处理状态
export function getDocumentStatus(documentId) {
  return request({
    url: `/api/document/status/${documentId}`,
    method: 'get'
  })
}
