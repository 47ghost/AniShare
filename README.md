# AniShare

AniShare 是一个基于 Spring Boot 的动漫图片分享后端服务，支持用户注册、登录、图片上传、标签管理、点赞等功能。

## 主要功能
- 用户注册与登录（JWT 认证）
- 图片上传、浏览、删除
- 图片标签管理
- 图片点赞与取消点赞
- 用户个人信息管理
- 全局异常处理

## 技术栈
- Java 17+
- Spring Boot
- Spring Security + JWT
- Spring Data JPA
- MySQL（或其他兼容数据库）
- Maven

## 目录结构
```
├── src/main/java/com/anishare/
│   ├── AniShareApplication.java         # 启动类
│   ├── config/                         # 配置类
│   ├── controller/                     # 控制器
│   ├── dto/                            # 数据传输对象
│   ├── entity/                         # 实体类
│   ├── exception/                      # 异常处理
│   ├── repository/                     # 数据访问层
│   ├── security/                       # 安全相关
│   ├── service/                        # 业务逻辑
│   └── util/                           # 工具类
├── src/main/resources/
│   ├── application.yml                 # 主配置文件
│   ├── application-dev.yml             # 开发环境配置
│   ├── application-prod.yml            # 生产环境配置
│   └── logback-spring.xml              # 日志配置
└── ...
```


## 配置说明
- `src/main/resources/application.yml` 为主配置文件。
- `application-dev.yml`、`application-prod.yml` 分别为开发和生产环境配置。
- 需根据实际数据库、JWT 密钥等修改相关配置。



## 贡献说明
欢迎提交 issue 和 PR 参与项目改进。

## License
MIT

