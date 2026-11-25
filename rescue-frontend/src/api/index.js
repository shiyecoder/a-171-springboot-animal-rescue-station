/**
 * API接口统一管理
 * 按模块组织所有后端接口请求
 */
import request from '../utils/request'

// ==================== 认证接口 ====================
/** 登录 */
export const login = (data) => request.post('/api/auth/login', data)
/** 注册 */
export const register = (data) => request.post('/api/auth/register', data)

// ==================== 用户管理接口 ====================
/** 获取用户列表 */
export const getUserList = (params) => request.get('/api/user/list', { params })
/** 获取用户详情 */
export const getUserById = (id) => request.get(`/api/user/${id}`)
/** 新增用户 */
export const addUser = (data) => request.post('/api/user', data)
/** 编辑用户 */
export const updateUser = (data) => request.put('/api/user', data)
/** 删除用户 */
export const deleteUser = (id) => request.delete(`/api/user/${id}`)
/** 获取当前登录用户信息 */
export const getUserInfo = () => request.get('/api/user/info')
/** 修改密码 */
export const updatePassword = (data) => request.put('/api/user/password', data)

// ==================== 角色管理接口 ====================
/** 获取角色列表（分页） */
export const getRoleList = (params) => request.get('/api/role/list', { params })
/** 获取所有角色（下拉框用） */
export const getAllRoles = () => request.get('/api/role/all')
/** 获取角色详情 */
export const getRoleById = (id) => request.get(`/api/role/${id}`)
/** 新增角色 */
export const addRole = (data) => request.post('/api/role', data)
/** 编辑角色 */
export const updateRole = (data) => request.put('/api/role', data)
/** 删除角色 */
export const deleteRole = (id) => request.delete(`/api/role/${id}`)
/** 为角色分配菜单 */
export const assignMenu = (data) => request.post('/api/role/assignMenu', data)

// ==================== 菜单管理接口 ====================
/** 获取菜单列表（树形） */
export const getMenuList = () => request.get('/api/menu/list')
/** 获取菜单树（分配用） */
export const getMenuTree = () => request.get('/api/menu/tree')
/** 获取菜单详情 */
export const getMenuById = (id) => request.get(`/api/menu/${id}`)
/** 新增菜单 */
export const addMenu = (data) => request.post('/api/menu', data)
/** 编辑菜单 */
export const updateMenu = (data) => request.put('/api/menu', data)
/** 删除菜单 */
export const deleteMenu = (id) => request.delete(`/api/menu/${id}`)

// ==================== 动物分类接口 ====================
/** 获取分类列表（分页） */
export const getCategoryList = (params) => request.get('/api/category/list', { params })
/** 获取所有分类（下拉框用） */
export const getAllCategories = () => request.get('/api/category/all')
/** 新增分类 */
export const addCategory = (data) => request.post('/api/category', data)
/** 编辑分类 */
export const updateCategory = (data) => request.put('/api/category', data)
/** 删除分类 */
export const deleteCategory = (id) => request.delete(`/api/category/${id}`)

// ==================== 动物信息接口 ====================
/** 获取动物列表（分页） */
export const getAnimalList = (params) => request.get('/api/animal/list', { params })
/** 获取动物详情 */
export const getAnimalById = (id) => request.get(`/api/animal/${id}`)
/** 新增动物 */
export const addAnimal = (data) => request.post('/api/animal', data)
/** 编辑动物 */
export const updateAnimal = (data) => request.put('/api/animal', data)
/** 删除动物 */
export const deleteAnimal = (id) => request.delete(`/api/animal/${id}`)
/** 获取最新待领养动物 */
export const getLatestAnimals = (limit = 8) => request.get('/api/animal/latest', { params: { limit } })

// ==================== 救助记录接口 ====================
/** 获取救助记录列表 */
export const getRescueList = (params) => request.get('/api/rescue/list', { params })
/** 获取救助记录详情 */
export const getRescueById = (id) => request.get(`/api/rescue/${id}`)
/** 新增救助记录 */
export const addRescue = (data) => request.post('/api/rescue', data)
/** 编辑救助记录 */
export const updateRescue = (data) => request.put('/api/rescue', data)
/** 删除救助记录 */
export const deleteRescue = (id) => request.delete(`/api/rescue/${id}`)

// ==================== 领养申请接口 ====================
/** 获取领养申请列表 */
export const getAdoptionApplyList = (params) => request.get('/api/adoption/apply/list', { params })
/** 获取领养申请详情 */
export const getAdoptionApplyById = (id) => request.get(`/api/adoption/apply/${id}`)
/** 提交领养申请 */
export const submitAdoptionApply = (data) => request.post('/api/adoption/apply', data)
/** 审核领养申请 */
export const auditAdoptionApply = (data) => request.put('/api/adoption/apply/audit', data)
/** 我的领养申请 */
export const getMyAdoptionApply = (params) => request.get('/api/adoption/apply/my', { params })

// ==================== 领养记录接口 ====================
/** 获取领养记录列表 */
export const getAdoptionRecordList = (params) => request.get('/api/adoption/record/list', { params })
/** 获取领养记录详情 */
export const getAdoptionRecordById = (id) => request.get(`/api/adoption/record/${id}`)
/** 填写回访记录 */
export const followAdoptionRecord = (data) => request.put('/api/adoption/record/follow', data)

// ==================== 求助帖接口 ====================
/** 获取求助帖列表 */
export const getHelpList = (params) => request.get('/api/help/list', { params })
/** 获取求助帖详情 */
export const getHelpById = (id) => request.get(`/api/help/${id}`)
/** 发布求助帖 */
export const addHelp = (data) => request.post('/api/help', data)
/** 编辑求助帖 */
export const updateHelp = (data) => request.put('/api/help', data)
/** 删除求助帖 */
export const deleteHelp = (id) => request.delete(`/api/help/${id}`)
/** 获取最新求助帖 */
export const getLatestHelps = (limit = 5) => request.get('/api/help/latest', { params: { limit } })
/** 我的求助帖 */
export const getMyHelps = (params) => request.get('/api/help/my', { params })

// ==================== 捐赠接口 ====================
/** 获取捐赠列表 */
export const getDonationList = (params) => request.get('/api/donation/list', { params })
/** 获取捐赠详情 */
export const getDonationById = (id) => request.get(`/api/donation/${id}`)
/** 新增捐赠 */
export const addDonation = (data) => request.post('/api/donation', data)
/** 确认捐赠 */
export const confirmDonation = (id) => request.put(`/api/donation/confirm/${id}`)
/** 删除捐赠 */
export const deleteDonation = (id) => request.delete(`/api/donation/${id}`)
/** 我的捐赠 */
export const getMyDonations = (params) => request.get('/api/donation/my', { params })
/** 公开捐赠列表 */
export const getPublicDonations = (params) => request.get('/api/donation/public', { params })

// ==================== 志愿者接口 ====================
/** 获取志愿者申请列表 */
export const getVolunteerList = (params) => request.get('/api/volunteer/list', { params })
/** 获取志愿者申请详情 */
export const getVolunteerById = (id) => request.get(`/api/volunteer/${id}`)
/** 提交志愿者申请 */
export const submitVolunteer = (data) => request.post('/api/volunteer', data)
/** 审核志愿者申请 */
export const auditVolunteer = (data) => request.put('/api/volunteer/audit', data)
/** 删除志愿者申请 */
export const deleteVolunteer = (id) => request.delete(`/api/volunteer/${id}`)
/** 我的志愿者申请 */
export const getMyVolunteers = (params) => request.get('/api/volunteer/my', { params })

// ==================== 公告接口 ====================
/** 获取公告列表 */
export const getNoticeList = (params) => request.get('/api/notice/list', { params })
/** 获取公告详情 */
export const getNoticeById = (id) => request.get(`/api/notice/${id}`)
/** 新增公告 */
export const addNotice = (data) => request.post('/api/notice', data)
/** 编辑公告 */
export const updateNotice = (data) => request.put('/api/notice', data)
/** 删除公告 */
export const deleteNotice = (id) => request.delete(`/api/notice/${id}`)
/** 获取已发布公告 */
export const getPublishedNotices = (limit = 10) => request.get('/api/notice/published', { params: { limit } })

// ==================== 用户反馈接口 ====================
/** 获取反馈列表 */
export const getFeedbackList = (params) => request.get('/api/feedback/list', { params })
/** 获取反馈详情 */
export const getFeedbackById = (id) => request.get(`/api/feedback/${id}`)
/** 提交反馈 */
export const addFeedback = (data) => request.post('/api/feedback', data)
/** 回复反馈 */
export const replyFeedback = (data) => request.put('/api/feedback/reply', data)
/** 删除反馈 */
export const deleteFeedback = (id) => request.delete(`/api/feedback/${id}`)
/** 我的反馈 */
export const getMyFeedbacks = (params) => request.get('/api/feedback/my', { params })

// ==================== 仪表盘接口 ====================
/** 获取统计卡片数据 */
export const getDashboardStats = () => request.get('/api/dashboard/stats')
/** 获取图表数据 */
export const getDashboardCharts = () => request.get('/api/dashboard/charts')

// ==================== 文件上传接口 ====================
/** 文件上传地址 */
export const uploadUrl = '/api/file/upload'
