# MelodySphere 音乐网站后端系统

这是一个基于Spring Boot开发的音乐网站后端系统，实现了用户认证、歌曲管理、歌单管理、评论、推荐、艺术家管理、关注系统、播放历史、收藏夹和后台管理等功能。

## 功能模块

1. **用户认证模块**
   - 用户注册/登录
   - JWT Token认证

2. **歌曲管理模块**
   - 歌曲上传、查询、更新、删除
   - 歌曲播放统计和点赞
   - 音频时长自动提取
   - 歌曲封面管理

3. **歌单管理模块**
   - 歌单创建、查询、更新、删除
   - 歌单歌曲管理
   - 歌单封面管理
   - 公开/私有歌单设置

4. **评论模块**
   - 歌曲评论和回复
   - 评论点赞

5. **推荐模块**
   - 每日推荐
   - 热门歌曲和歌单推荐
   - 个性化推荐

6. **艺术家管理模块**
   - 艺术家歌曲查询
   - 艺术家列表获取

7. **关注系统模块**
   - 用户关注/取消关注
   - 关注数和粉丝数统计

8. **播放历史模块**
   - 记录用户播放历史
   - 查询播放历史

9. **收藏夹模块**
   - 歌曲收藏/取消收藏
   - 收藏列表查询

10. **后台管理模块**
    - 歌曲审核
    - 用户管理
    - 歌单管理
    - 评论管理
    - 数据统计
    - 批量操作支持

## 技术栈

- Spring Boot 2.7.0
- Spring Security
- Spring Data JPA
- MySQL 8.0
- JWT (JSON Web Token)
- Apache Tika (音频元数据提取)
- Maven 3.8+

## 数据库配置

在 `src/main/resources/application.yml` 中配置数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/melodysphere?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
    username: root
    password: 1234
    driver-class-name: com.mysql.cj.jdbc.Driver
```

请确保：
1. MySQL服务正在运行
2. 已创建名为`melodysphere`的数据库
3. 用户名和密码正确（默认为root/1234）

## API接口

### 认证接口
- POST /api/auth/register - 用户注册
- POST /api/auth/login - 用户登录

### 用户接口
- GET /api/users/{id} - 获取用户信息
- PUT /api/users/{id} - 更新用户信息
- POST /api/users/{id}/avatar - 更新用户头像

### 歌曲接口
- GET /api/songs - 获取歌曲列表
- GET /api/songs/{id} - 获取歌曲详情
- POST /api/songs - 创建歌曲
- PUT /api/songs/{id} - 更新歌曲
- DELETE /api/songs/{id} - 删除歌曲
- GET /api/songs/search - 搜索歌曲
- GET /api/songs/search/all - 全字段搜索歌曲
- GET /api/songs/album/{albumName} - 根据专辑名获取歌曲
- GET /api/songs/artist/{artistName} - 根据艺术家名获取歌曲
- GET /api/songs/uploader/{uploaderId} - 根据上传者ID获取歌曲
- GET /api/songs/top-played - 获取播放量最高的歌曲
- GET /api/songs/top-liked - 获取点赞数最高的歌曲
- POST /api/songs/{id}/play - 增加播放次数
- POST /api/songs/{id}/like - 点赞歌曲

### 歌单接口
- GET /api/playlists/user/{userId} - 获取用户歌单
- GET /api/playlists/user/{userId}/with-songs - 获取用户歌单（包含歌曲数）
- GET /api/playlists/{id} - 获取歌单详情
- POST /api/playlists - 创建歌单
- POST /api/playlists/cover - 创建带封面的歌单
- PUT /api/playlists/{id} - 更新歌单
- DELETE /api/playlists/{id} - 删除歌单
- POST /api/playlists/{id}/songs - 添加歌曲到歌单
- DELETE /api/playlists/{id}/songs - 从歌单移除歌曲

### 评论接口
- GET /api/comments/song/{songId} - 获取歌曲评论
- GET /api/comments/user/{userId} - 获取用户评论
- POST /api/comments - 创建评论
- DELETE /api/comments/{id} - 删除评论
- POST /api/comments/{id}/like - 点赞评论

### 推荐接口
- GET /api/recommendations/daily - 每日推荐
- GET /api/recommendations/playlists - 推荐歌单
- GET /api/recommendations/songs - 热门歌曲
- GET /api/recommendations/user/{userId} - 用户个性化推荐

### 搜索接口
- GET /api/search - 综合搜索（歌曲、艺术家、专辑、歌单）
- GET /api/search/songs - 搜索歌曲
- GET /api/search/artists - 搜索艺术家
- GET /api/search/albums - 搜索专辑
- GET /api/search/playlists - 搜索歌单
- GET /api/search/artists/all - 获取所有艺术家列表

### 艺术家接口
- GET /api/artists/{artistName}/songs - 获取艺术家的所有歌曲
- GET /api/artists - 获取所有艺术家列表

### 关注接口
- POST /api/follow - 关注用户
- DELETE /api/follow - 取消关注用户
- GET /api/follow/check - 检查是否关注用户
- GET /api/follow/followers/count - 获取粉丝数
- GET /api/follow/following/count - 获取关注数
- GET /api/follow/following - 获取关注列表
- GET /api/follow/followers - 获取粉丝列表

### 收藏接口
- POST /api/favorites - 收藏歌曲
- DELETE /api/favorites - 取消收藏歌曲
- GET /api/favorites/user/{userId} - 获取用户收藏的歌曲
- GET /api/favorites/user/{userId}/with-time - 获取用户收藏的歌曲（包含收藏时间）
- GET /api/favorites/check - 检查歌曲是否已收藏

### 播放历史接口
- POST /api/history - 记录播放历史
- GET /api/history/user/{userId} - 获取用户播放历史
- GET /api/history/user/{userId}/songs - 获取用户播放过的歌曲

### 后台管理接口
- GET /api/admin/songs - 获取所有歌曲（支持分页、搜索、筛选）
- GET /api/admin/songs/pending - 获取待审核歌曲
- POST /api/admin/songs/review - 审核歌曲
- DELETE /api/admin/songs/{id} - 删除歌曲
- POST /api/admin/songs/bulk-review - 批量审核歌曲
- DELETE /api/admin/songs/bulk-delete - 批量删除歌曲
- GET /api/admin/users - 获取用户列表（支持分页、搜索、筛选）
- GET /api/admin/users/{id} - 获取指定用户信息
- POST /api/admin/users - 创建用户
- PUT /api/admin/users/{id} - 更新用户
- DELETE /api/admin/users/{id} - 删除用户
- POST /api/admin/users/{id}/ban - 封禁用户
- POST /api/admin/users/{id}/unban - 解封用户
- POST /api/admin/users/{id}/reset-password - 重置用户密码
- POST /api/admin/users/bulk-enable - 批量启用用户
- POST /api/admin/users/bulk-disable - 批量禁用用户
- GET /api/admin/users/{id}/admin - 检查用户是否为管理员
- POST /api/admin/users/{id}/avatar - 更新用户头像
- GET /api/admin/playlists - 获取所有歌单（支持分页、搜索、筛选）
- GET /api/admin/playlists/{id} - 获取指定歌单详情
- PUT /api/admin/playlists/{id} - 更新歌单
- POST /api/admin/playlists/{id}/cover - 更新歌单封面
- DELETE /api/admin/playlists/{id} - 删除歌单
- GET /api/admin/comments - 获取所有评论（支持分页、搜索）
- DELETE /api/admin/comments/{id} - 删除评论
- DELETE /api/admin/comments/bulk-delete - 批量删除评论
- GET /api/admin/songs/popular - 获取热门歌曲
- GET /api/admin/songs/count - 获取歌曲总数
- GET /api/admin/statistics/user-growth - 获取用户增长统计数据
- GET /api/admin/statistics/song-upload-trend - 获取歌曲上传趋势数据
- GET /api/admin/statistics/artist-distribution - 获取艺术家分布数据
- GET /api/admin/statistics/overview - 获取综合统计数据

## 运行项目

1. 确保已安装Java 11和Maven
2. 创建MySQL数据库 `melodysphere`
3. 修改 `application.yml` 中的数据库配置
4. 在项目根目录下运行以下命令：

```bash
mvn spring-boot:run
```

或者打包运行：

```bash
mvn clean package
java -jar target/melodysphere-1.0-SNAPSHOT.jar
```

## 项目结构

```
src/main/java/com/melodysphere
├── MelodySphereApplication.java  # 启动类
├── controller                     # 控制器层
├── service                        # 服务层
├── repository                     # 数据访问层
├── entity                         # 实体类
├── dto                            # 数据传输对象
├── config                         # 配置类
├── util                           # 工具类
└── exception                      # 异常处理类
```

## 注意事项

1. 本项目使用JWT进行身份验证，需要在请求头中添加 `Authorization: Bearer <token>`
2. 数据库表会根据实体类自动创建（通过Hibernate的ddl-auto: update配置）
3. 密码使用BCrypt加密存储
4. 文件上传功能使用本地存储，上传目录为项目根目录下的`static`文件夹
5. 开发环境下也可使用H2内存数据库进行快速测试
6. 服务监听地址配置为0.0.0.0，支持局域网设备访问

## 微信小程序接入指南

### 前提条件

1. 已注册微信小程序账号并获取AppID
2. 已安装微信开发者工具
3. 后端服务已正常运行（可通过 `mvn spring-boot:run` 启动）
4. 确保小程序服务器域名已配置（登录微信公众平台 -> 开发 -> 开发设置 -> 服务器域名）

### 配置步骤

1. **配置服务器域名**
   - 登录微信公众平台，在"开发设置"中添加以下域名：
     - request合法域名：`http://localhost:8080`（开发环境）或您的生产服务器域名
     - uploadFile合法域名：`http://localhost:8080`（如果需要上传文件）
     - downloadFile合法域名：`http://localhost:8080`（如果需要下载文件）

2. **小程序网络请求配置**
   - 在小程序的 `app.json` 文件中添加网络超时配置：

   ```json
   {
     "networkTimeout": {
       "request": 10000,
       "downloadFile": 10000
     }
   }
   ```

3. **身份认证实现**
   - 创建一个 `utils/api.js` 文件，封装API请求和身份认证：

   ```javascript
   // utils/api.js
   const BASE_URL = 'http://localhost:8080/api';
   
   // 存储token
   const setToken = (token) => {
     wx.setStorageSync('token', token);
   };
   
   const getToken = () => {
     return wx.getStorageSync('token');
   };
   
   // 封装请求
   const request = (url, method = 'GET', data = {}) => {
     const token = getToken();
     
     return new Promise((resolve, reject) => {
       wx.request({
         url: `${BASE_URL}${url}`,
         method,
         data,
         header: {
           'Content-Type': 'application/json',
           'Authorization': token ? `Bearer ${token}` : ''
         },
         success: (res) => {
           if (res.statusCode === 200) {
             resolve(res.data);
           } else {
             reject(res.data);
           }
         },
         fail: (err) => {
           reject(err);
         }
       });
     });
   };
   
   // 认证相关API
   const authApi = {
     // 用户登录
     login: (username, password) => {
       return request('/auth/login', 'POST', { username, password });
     },
     
     // 用户注册
     register: (userInfo) => {
       return request('/auth/register', 'POST', userInfo);
     }
   };
   
   // 歌曲相关API
   const songApi = {
     // 获取歌曲列表
     getSongs: (page = 0, size = 10) => {
       return request(`/songs?page=${page}&size=${size}`);
     },
     
     // 获取歌曲详情
     getSongById: (id) => {
       return request(`/songs/${id}`);
     },
     
     // 播放歌曲
     playSong: (id) => {
       return request(`/songs/${id}/play`, 'POST');
     },
     
     // 点赞歌曲
     likeSong: (id) => {
       return request(`/songs/${id}/like`, 'POST');
     },
     
     // 搜索歌曲
     searchSongs: (keyword, page = 0, size = 10) => {
       return request(`/songs/search?keyword=${encodeURIComponent(keyword)}&page=${page}&size=${size}`);
     }
   };
   
   // 歌单相关API
   const playlistApi = {
     // 获取用户歌单
     getUserPlaylists: (userId) => {
       return request(`/playlists/user/${userId}`);
     },
     
     // 获取歌单详情
     getPlaylistById: (id) => {
       return request(`/playlists/${id}`);
     }
   };
   
   // 评论相关API
   const commentApi = {
     // 获取歌曲评论
     getSongComments: (songId) => {
       return request(`/comments/song/${songId}`);
     },
     
     // 创建评论
     createComment: (commentData) => {
       return request('/comments', 'POST', commentData);
     }
   };
   
   // 推荐相关API
   const recommendationApi = {
     // 每日推荐
     getDailyRecommendations: () => {
       return request('/recommendations/daily');
     },
     
     // 热门歌曲
     getHotSongs: () => {
       return request('/recommendations/songs');
     }
   };
   
   // 收藏相关API
   const favoriteApi = {
     // 收藏歌曲
     addFavorite: (songId) => {
       return request('/favorites', 'POST', { songId });
     },
     
     // 取消收藏
     removeFavorite: (songId) => {
       return request('/favorites', 'DELETE', { songId });
     },
     
     // 获取用户收藏
     getUserFavorites: (userId) => {
       return request(`/favorites/user/${userId}`);
     }
   };
   
   // 播放历史相关API
   const historyApi = {
     // 记录播放历史
     addHistory: (songId) => {
       return request('/history', 'POST', { songId });
     },
     
     // 获取用户播放历史
     getUserHistory: (userId) => {
       return request(`/history/user/${userId}`);
     }
   };
   
   module.exports = {
     authApi,
     songApi,
     playlistApi,
     commentApi,
     recommendationApi,
     favoriteApi,
     historyApi,
     setToken,
     getToken
   };
   ```

4. **登录功能实现**
   - 在小程序的登录页面中使用封装的API：

   ```javascript
   // pages/login/login.js
   const { authApi, setToken } = require('../../utils/api');
   
   Page({
     data: {
       username: '',
       password: ''
     },
     
     // 登录
     async login() {
       try {
         wx.showLoading({ title: '登录中...' });
         
         const response = await authApi.login(this.data.username, this.data.password);
         
         if (response.token) {
           // 存储token
           setToken(response.token);
           
           // 跳转到首页
           wx.switchTab({
             url: '/pages/index/index'
           });
           
           wx.showToast({
             title: '登录成功',
             icon: 'success'
           });
         } else {
           wx.showToast({
             title: '登录失败',
             icon: 'none'
           });
         }
       } catch (error) {
         wx.showToast({
           title: error || '登录失败',
           icon: 'none'
         });
       } finally {
         wx.hideLoading();
       }
     }
   });
   ```

### 核心API调用示例

#### 1. 获取歌曲列表

```javascript
// pages/songs/songs.js
const { songApi } = require('../../utils/api');

Page({
  data: {
    songs: [],
    page: 0,
    loading: false
  },
  
  async onLoad() {
    await this.getSongs();
  },
  
  async getSongs() {
    if (this.data.loading) return;
    
    this.setData({ loading: true });
    
    try {
      const songs = await songApi.getSongs(this.data.page);
      this.setData({
        songs: [...this.data.songs, ...songs.content],
        page: this.data.page + 1
      });
    } catch (error) {
      wx.showToast({
        title: '获取歌曲失败',
        icon: 'none'
      });
    } finally {
      this.setData({ loading: false });
    }
  }
});
```

#### 2. 播放歌曲

```javascript
// 播放歌曲并记录播放历史
async playSong(songId) {
  try {
    // 记录播放
    await songApi.playSong(songId);
    
    // 记录播放历史
    await historyApi.addHistory(songId);
    
    // 播放音乐
    wx.playBackgroundAudio({
      dataUrl: songUrl,
      title: songTitle,
      coverImgUrl: songCover
    });
  } catch (error) {
    console.error('播放歌曲失败:', error);
  }
}
```

#### 3. 获取推荐歌曲

```javascript
// pages/recommend/recommend.js
const { recommendationApi } = require('../../utils/api');

Page({
  data: {
    dailySongs: [],
    hotSongs: []
  },
  
  async onLoad() {
    await Promise.all([
      this.getDailyRecommendations(),
      this.getHotSongs()
    ]);
  },
  
  async getDailyRecommendations() {
    try {
      const songs = await recommendationApi.getDailyRecommendations();
      this.setData({ dailySongs: songs });
    } catch (error) {
      console.error('获取每日推荐失败:', error);
    }
  },
  
  async getHotSongs() {
    try {
      const songs = await recommendationApi.getHotSongs();
      this.setData({ hotSongs: songs });
    } catch (error) {
      console.error('获取热门歌曲失败:', error);
    }
  }
});
```

### 微信小程序接入注意事项

1. **域名配置**：
   - 开发环境下，需要在微信开发者工具中开启"不校验合法域名"选项
   - 生产环境下，必须在微信公众平台配置合法的服务器域名

2. **HTTPS配置**：
   - 生产环境下，微信小程序要求所有网络请求必须使用HTTPS
   - 建议在生产服务器上配置SSL证书

3. **Token管理**：
   - 确保在每次请求时携带有效的JWT token
   - 实现token过期的处理逻辑，如自动重新登录

4. **错误处理**：
   - 对所有网络请求添加错误处理，提高用户体验
   - 显示友好的错误提示

5. **性能优化**：
   - 使用微信小程序的缓存机制，减少重复请求
   - 实现分页加载，避免一次性加载过多数据

6. **安全考虑**：
   - 不要在小程序端存储敏感信息
   - 所有用户输入必须进行验证

7. **音频播放**：
   - 使用微信小程序的 `wx.playBackgroundAudio` 或 `wx.createInnerAudioContext` 进行音频播放
   - 注意音频播放的权限配置

8. **文件上传**：
   - 如果需要上传歌曲或封面，使用 `wx.uploadFile` API
   - 确保文件大小不超过后端配置的限制（默认50MB）