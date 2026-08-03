import axios from 'axios'
import {authConfig} from '../utils/storage'

export function fetchBlogs(currentPage) {
  return axios.get("/blogs", {params: {currentPage}})
}

export function fetchBlog(blogId) {
  return axios.get('/blog/' + blogId)
}

export function saveBlog(blog) {
  return axios.post('/blog/edit', blog, authConfig())
}
