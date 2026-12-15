# 基于SpringBoot+Vue的水果蔬菜销售管理系统的设计与实现

**项目编号** `A-168`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-168，基于SpringBoot+Vue的水果蔬菜销售管理系统的设计与实现」。具体材料以回复为准。

## 项目简介

本系统是一个基于Spring Boot + Vue3 + Element Plus的水果蔬菜销售管理系统，支持管理员、商家、供应商、普通用户四种角色，涵盖用户管理、产品分类、产品管理、采购管理、订单管理、库存管理等核心功能模块。

后端由 ProductController、ProductReviewController 承载，对应前端页面 1 个。

#### 适用角色

- **管理员(admin)**　系统最高权限，管理所有模块。
- **商家(merchant)**　发起采购申请，管理商品销售。
- **供应商(supplier)**　查看采购订单，反馈供货状态。
- **普通用户(user)**　浏览商品，下单购买，查询订单。
- 上传头像（同步在右上角显示）。

#### 核心功能

**登录注册模块**

用户注册（普通用户自行注册）。用户登录（四种角色统一登录入口）。登录页面样式优化（专业商业化设计）。

今日关键指标卡片（数字统计卡片）。

用户搜索（按用户名、角色、状态）。

隐藏菜单管理选项（在菜单管理和分配菜单中）。

供应商维护自己供应的商品。

采购单状态流转（待确认→已确认→发货中→已入库）。

订单状态管理（待支付→已支付→发货中→已完成→已取消）。

库存预警提醒（低于阈值标红）。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　用户名 / 密码(MD5加密) / 真实姓名 / 手机号 / 邮箱 / 头像地址 / 账户余额(元) / 支付密码(MD5加密)。

- **展示列**　产品名称 / 分类ID / 供应商ID(关联sys_user) / 单价(元) / 单位 / 产品描述 / 产品图片 / 状态(0下架 1上架)。

- **展示列**　采购单号 / 商家ID(关联sys_user) / 供应商ID(关联sys_user) / 产品ID / 采购数量 / 采购单价(元) / 总金额(元) / 状态(0待确认 1已确认 2发货中 3已入库 4已取消)。

- **展示列**　订单号 / 用户ID(关联sys_user) / 订单总金额(元) / 状态(0待支付 1已支付 2发货中 3已完成 4已取消 5已退款 6退款中) / 是否已评价(0否 1是) / 收货地址 / 联系电话 / 备注。

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

**性能优化**

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。
- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/02.jpg)

[![演示视频 00:20](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/03.jpg)
[![演示视频 00:39](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/04.jpg)

[![演示视频 00:59](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/05.jpg)
[![商品管理列表页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/06.jpg)

[![用户商城首页](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/07.jpg)
[![订单支付弹窗](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/08.jpg)

[![用户订单列表页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/09.jpg)
[![采购管理页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-168/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-168」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
