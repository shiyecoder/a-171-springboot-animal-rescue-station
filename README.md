# 基于SpringBoot+Vue的流浪动物救助驿站管理系统

**项目编号** `A-171`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-171，基于SpringBoot+Vue的流浪动物救助驿站管理系统」。具体材料以回复为准。

## 项目简介

为管理员提供记录、动物、捐赠、角色、帖子、菜单等后台管理能力，保证基础数据可维护、业务记录可追溯。

**功能范围覆盖**　救助登记、动物档案维护、在线领养申请、领养审核、爱心捐赠、志愿者申请审批。

后端由 DonationRecordController、PortalController 承载，对应前端页面 1 个。

#### 适用角色

- **超级管理员（admin）**　拥有系统全部权限，管理角色、菜单、用户等。
- **工作人员（staff）**　负责动物管理、救助记录、领养审核等日常业务。
- **普通用户（user）**　前台注册用户，可浏览动物信息、申请领养、发布求助等。
- **列表展示**　角色名称、角色标识、描述、状态、创建时间。
- **搜索条件**　角色名称（输入框）、状态（下拉框）。
- **操作**　新增、编辑、删除、分配菜单权限。
- **分配菜单**　弹窗中展示菜单树形结构，勾选分配。

#### 核心功能

流浪动物救助驿站管理系统。

- **配色方案**　以深蓝（#1B3A5C）、白色（#FFFFFF）、浅灰（#F5F7FA）、强调色青蓝（#2196F3）为主，禁止使用紫色和橙色。

**注册页面**

- **页面设计**　与登录页统一风格，分步或单页注册。
- 表单验证（用户名唯一性校验、密码强度、手机号格式）。

**用户管理**

- **列表展示**　用户名、昵称、头像、手机号、邮箱、角色、状态、创建时间。
- **搜索条件**　用户名（输入框）、状态（下拉框）、角色（下拉框）。

**菜单管理**

- **树形表格展示**　菜单名称、图标、路由路径、组件路径、排序、类型、权限标识、状态。
- **菜单类型支持**　目录、菜单、按钮（权限粒度到按钮级）。

**动物信息管理**

- **列表展示**　照片缩略图、名称、分类、品种、性别、年龄、健康状态、领养状态、救助时间。
- **搜索条件**　动物名称（输入框）、分类（下拉框，宽度充足）、健康状态（下拉框）、领养状态（下拉框）。

**救助记录管理**

- **列表展示**　关联动物、救助人、救助地点、救助时间、费用、处理状态、创建时间。
- **搜索条件**　救助人（输入框）、处理状态（下拉框）、救助时间范围（日期选择器）。
- **新增/编辑表单**　现场照片使用图片上传组件，关联动物使用下拉选择。

**领养申请管理**

- **列表展示**　申请人、动物信息、联系电话、地址、审核状态、申请时间。
- **搜索条件**　申请人姓名（输入框）、审核状态（下拉框）、申请时间范围（日期选择器）。
- 审核通过后自动生成领养记录，更新动物领养状态。

- **列表展示**　领养人、动物信息、领养时间、回访状态、回访时间。

- **列表展示**　标题、发布人、位置、联系方式、状态、发布时间。

- **列表展示**　反馈人、标题、状态、创建时间、回复时间。

**捐赠记录管理**

- **列表展示**　捐赠人、捐赠类型、金额/物资描述、状态、捐赠时间。
- **搜索条件**　捐赠人（输入框）、捐赠类型（下拉框）、状态（下拉框）。

- **列表展示**　申请人、真实姓名、联系电话、特长、审核状态、申请时间。

**公告通知管理**

- **列表展示**　标题、类型、是否置顶、状态、创建人、创建时间。
- **搜索条件**　标题（输入框）、类型（下拉框）、状态（下拉框）。

统计数据展示（已救助动物数、已成功领养数、志愿者人数）。

后端通过 Jackson 全局配置统一序列化格式。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:33](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/01.jpg)
[![演示视频 00:45](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/02.jpg)

[![演示视频 00:53](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/03.jpg)
[![用户登录界面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/04.jpg)

[![前台门户首页](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/05.jpg)
[![动物列表页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/06.jpg)

[![爱心捐赠页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/07.jpg)
[![管理员仪表盘](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/08.jpg)

[![用户管理页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/09.jpg)
[![动物信息管理页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-171/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-171」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
