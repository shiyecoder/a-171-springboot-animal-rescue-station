/**
 * API接口统一管理
 * 集中管理所有后端接口请求，便于维护和调用
 */
import request from '../utils/request'

/* ==================== 认证相关 ==================== */
/** 用户登录 */
export const login = (data) => request.post('/api/auth/login', data)
/** 用户注册 */
export const register = (data) => request.post('/api/auth/register', data)
/** 获取当前用户信息 */
export const getUserInfo = () => request.get('/api/auth/info')

/* ==================== 用户管理 ==================== */
/** 分页查询用户列表 */
export const getUserPage = (params) => request.get('/api/user/page', { params })
/** 根据ID获取用户详情 */
export const getUserById = (id) => request.get(`/api/user/${id}`)
/** 新增或修改用户 */
export const saveUser = (data) => request.post('/api/user', data)
/** 删除用户 */
export const deleteUser = (id) => request.delete(`/api/user/${id}`)
/** 修改密码 */
export const updatePassword = (data) => request.put('/api/user/password', data)
/** 修改个人信息 */
export const updateProfile = (data) => request.put('/api/user/profile', data)

/* ==================== 角色管理 ==================== */
/** 获取所有角色 */
export const getAllRoles = () => request.get('/api/role/all')
/** 分页查询角色列表 */
export const getRolePage = (params) => request.get('/api/role/page', { params })
/** 根据ID获取角色详情 */
export const getRoleById = (id) => request.get(`/api/role/${id}`)
/** 新增或修改角色 */
export const saveRole = (data) => request.post('/api/role', data)
/** 删除角色 */
export const deleteRole = (id) => request.delete(`/api/role/${id}`)
/** 获取角色已分配的菜单ID列表 */
export const getRoleMenuIds = (roleId) => request.get(`/api/role/${roleId}/menus`)
/** 为角色分配菜单 */
export const assignRoleMenus = (roleId, menuIds) => request.post(`/api/role/${roleId}/menus`, menuIds)

/* ==================== 菜单管理 ==================== */
/** 获取所有菜单（平铺） */
export const getAllMenus = () => request.get('/api/menu/all')
/** 获取菜单树 */
export const getMenuTree = () => request.get('/api/menu/tree')
/** 根据角色获取菜单树 */
export const getMenuTreeByRole = () => request.get('/api/menu/tree/role')
/** 根据ID获取菜单详情 */
export const getMenuById = (id) => request.get(`/api/menu/${id}`)
/** 新增或修改菜单 */
export const saveMenu = (data) => request.post('/api/menu', data)
/** 删除菜单 */
export const deleteMenu = (id) => request.delete(`/api/menu/${id}`)

/* ==================== 动物分类 ==================== */
/** 获取所有分类 */
export const getAllCategories = () => request.get('/api/category/all')
/** 分页查询分类列表 */
export const getCategoryPage = (params) => request.get('/api/category/page', { params })
/** 根据ID获取分类详情 */
export const getCategoryById = (id) => request.get(`/api/category/${id}`)
/** 新增或修改分类 */
export const saveCategory = (data) => request.post('/api/category', data)
/** 删除分类 */
export const deleteCategory = (id) => request.delete(`/api/category/${id}`)

/* ==================== 动物信息 ==================== */
/** 分页查询动物列表 */
export const getAnimalPage = (params) => request.get('/api/animal/page', { params })
/** 根据ID获取动物详情 */
export const getAnimalById = (id) => request.get(`/api/animal/${id}`)
/** 新增或修改动物信息 */
export const saveAnimal = (data) => request.post('/api/animal', data)
/** 删除动物信息 */
export const deleteAnimal = (id) => request.delete(`/api/animal/${id}`)
/** 按状态统计动物数量 */
export const getAnimalCountByStatus = () => request.get('/api/animal/countByStatus')
/** 统计动物总数 */
export const getAnimalCountTotal = () => request.get('/api/animal/countTotal')
/** 按分类统计动物数量 */
export const getAnimalCountByCategory = () => request.get('/api/animal/countByCategory')
/** 按月统计动物数量 */
export const getAnimalCountByMonth = () => request.get('/api/animal/countByMonth')

/* ==================== 救助记录 ==================== */
/** 分页查询救助记录 */
export const getRescuePage = (params) => request.get('/api/rescue/page', { params })
/** 根据ID获取救助记录详情 */
export const getRescueById = (id) => request.get(`/api/rescue/${id}`)
/** 新增或修改救助记录 */
export const saveRescue = (data) => request.post('/api/rescue', data)
/** 删除救助记录 */
export const deleteRescue = (id) => request.delete(`/api/rescue/${id}`)
/** 统计救助总数 */
export const getRescueCountTotal = () => request.get('/api/rescue/countTotal')
/** 按月统计救助数量 */
export const getRescueCountByMonth = () => request.get('/api/rescue/countByMonth')

/* ==================== 领养申请 ==================== */
/** 分页查询领养申请 */
export const getAdoptionApplyPage = (params) => request.get('/api/adoption/apply/page', { params })
/** 根据ID获取领养申请详情 */
export const getAdoptionApplyById = (id) => request.get(`/api/adoption/apply/${id}`)
/** 新增领养申请 */
export const saveAdoptionApply = (data) => request.post('/api/adoption/apply', data)
/** 审核领养申请 */
export const auditAdoptionApply = (data) => request.put('/api/adoption/apply/audit', data)
/** 删除领养申请 */
export const deleteAdoptionApply = (id) => request.delete(`/api/adoption/apply/${id}`)

/* ==================== 领养记录 ==================== */
/** 分页查询领养记录 */
export const getAdoptionRecordPage = (params) => request.get('/api/adoption/record/page', { params })
/** 删除领养记录 */
export const deleteAdoptionRecord = (id) => request.delete(`/api/adoption/record/${id}`)
/** 统计领养总数 */
export const getAdoptionCountTotal = () => request.get('/api/adoption/record/countTotal')
/** 按月统计领养数量 */
export const getAdoptionCountByMonth = () => request.get('/api/adoption/record/countByMonth')

/* ==================== 求助帖 ==================== */
/** 分页查询求助帖 */
export const getHelpPostPage = (params) => request.get('/api/help/page', { params })
/** 根据ID获取求助帖详情 */
export const getHelpPostById = (id) => request.get(`/api/help/${id}`)
/** 新增或修改求助帖 */
export const saveHelpPost = (data) => request.post('/api/help', data)
/** 删除求助帖 */
export const deleteHelpPost = (id) => request.delete(`/api/help/${id}`)

/* ==================== 捐赠记录 ==================== */
/** 分页查询捐赠记录 */
export const getDonationPage = (params) => request.get('/api/donation/page', { params })
/** 根据ID获取捐赠记录详情 */
export const getDonationById = (id) => request.get(`/api/donation/${id}`)
/** 新增或修改捐赠记录 */
export const saveDonation = (data) => request.post('/api/donation', data)
/** 删除捐赠记录 */
export const deleteDonation = (id) => request.delete(`/api/donation/${id}`)
/** 统计捐赠总额 */
export const getDonationSumTotal = () => request.get('/api/donation/sumTotal')
/** 按月统计捐赠金额 */
export const getDonationCountByMonth = () => request.get('/api/donation/countByMonth')

/* ==================== 志愿者申请 ==================== */
/** 分页查询志愿者申请 */
export const getVolunteerPage = (params) => request.get('/api/volunteer/page', { params })
/** 根据ID获取志愿者申请详情 */
export const getVolunteerById = (id) => request.get(`/api/volunteer/${id}`)
/** 新增志愿者申请 */
export const saveVolunteer = (data) => request.post('/api/volunteer', data)
/** 审核志愿者申请 */
export const auditVolunteer = (data) => request.put('/api/volunteer/audit', data)
/** 删除志愿者申请 */
export const deleteVolunteer = (id) => request.delete(`/api/volunteer/${id}`)

/* ==================== 公告管理 ==================== */
/** 分页查询公告 */
export const getNoticePage = (params) => request.get('/api/notice/page', { params })
/** 根据ID获取公告详情 */
export const getNoticeById = (id) => request.get(`/api/notice/${id}`)
/** 新增或修改公告 */
export const saveNotice = (data) => request.post('/api/notice', data)
/** 删除公告 */
export const deleteNotice = (id) => request.delete(`/api/notice/${id}`)

/* ==================== 用户反馈 ==================== */
/** 分页查询反馈 */
export const getFeedbackPage = (params) => request.get('/api/feedback/page', { params })
/** 根据ID获取反馈详情 */
export const getFeedbackById = (id) => request.get(`/api/feedback/${id}`)
/** 新增反馈 */
export const saveFeedback = (data) => request.post('/api/feedback', data)
/** 回复反馈 */
export const replyFeedback = (data) => request.put('/api/feedback/reply', data)
/** 删除反馈 */
export const deleteFeedback = (id) => request.delete(`/api/feedback/${id}`)

/* ==================== 文件上传 ==================== */
/** 上传文件 */
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/* ==================== 前台门户接口 ==================== */
/** 获取前台动物列表 */
export const getPortalAnimals = (params) => request.get('/api/portal/animals', { params })
/** 获取动物详情 */
export const getPortalAnimalDetail = (id) => request.get(`/api/portal/animals/${id}`)
/** 获取前台公告 */
export const getPortalNotices = (params) => request.get('/api/portal/notices', { params })
/** 获取前台求助帖 */
export const getPortalHelpPosts = (params) => request.get('/api/portal/helpPosts', { params })
/** 获取前台捐赠记录 */
export const getPortalDonations = (params) => request.get('/api/portal/donations', { params })
/** 获取前台统计数据 */
export const getPortalStats = () => request.get('/api/portal/stats')
/** 获取前台动物分类 */
export const getPortalCategories = () => request.get('/api/portal/categories')
