// ===== src/http.js =====
import axios from 'axios'

/**
 * 共享客户端(W10 原样):后端地址只住在这里一处。
 * 页面永远不认识 8080 —— 全项目唯一知道后端在哪的文件。
 */
export const http = axios.create({
    baseURL: 'http://localhost:8080',
})

/**
 * Result 助手(W10 原样):读信的拆包员。
 * 先读饭盒第一格(code),再拆第三格(data)。
 */
export async function getData(url, config) {
    const { data: body } = await http.get(url, config)
    if (body.code !== 0) {
        throw new Error(body.message || 'request failed')
    }
    return body.data
}

/**
 * ★ 本周新增:send —— 寄信的内部引擎。
 * 与 getData 同一套规矩:先读 Result 第一格(code),再拆第三格(data)。
 * 页面不直接认识 Result —— 写和读共用一个"契约读法"。
 */
async function send(method, url, payload) {
    const { data: body } = await http[method](url, payload)
    if (body.code !== 0) {                                    // ★ HTTP 200 ≠ 接受,先看 code
        throw new Error(body.message || 'request failed')      // ★ 守住"失败也 toast"的坑
    }
    return body.data                                         // ★ 失败抛错,成功才拆包放行
}

/**
 * ★ 本周新增:两个寄信出口。
 * 页面只调用这两个名字,和 getData 并排站在桥的同一侧。
 */
export const postData = (url, payload) => send('post', url, payload)   // ★ 发表文章走这里
export const putData  = (url, payload) => send('put',  url, payload)   // ★ 编辑文章走这里
export const deleteData = (url) => send('delete', url, null)   // ★ 一行:桥学会递"拆字条"

// http.js —— 追加一行:
export const API_BASE = 'http://localhost:8080'