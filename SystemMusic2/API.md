# 音乐 API 接口文档

## 基础信息

- 基础路径: `http://121.40.239.49:8080/api`
- 数据格式: JSON
- 请求方式: GET

---

## 接口列表

### 1. 获取推荐数据

获取轮播图、官方推荐和最新音乐。

**请求**

```
GET /api/recommend
```

**响应**

| 字段 | 类型 | 说明 |
|------|------|------|
| swiperList | string[] | 轮播图图片 URL 列表 |
| recommendList | object[] | 官方推荐歌单 |
| dailyRecommend | object[] | 最新音乐推荐 |

**recommendList 字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| img | string | 歌单封面图 URL |
| title | string | 歌单标题 |
| count | string | 播放次数 |

**dailyRecommend 字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| img | string | 封面图 URL |
| title | string | 标题 |
| type | string | 类型标签（每日推荐/私人漫游/华语流行/私人雷达） |
| top | string | 顶部渐变色（十六进制） |
| bottom | string | 底部渐变色（十六进制） |

**响应示例**

```json
{
  "swiperList": [
    "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/banner1.png",
    "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/banner2.png"
  ],
  "recommendList": [
    {
      "img": "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/list1.jpg",
      "title": "每日推荐 | 今天从《不得不爱》听起 | 私人雷达",
      "count": "270.9万"
    }
  ],
  "dailyRecommend": [
    {
      "img": "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/recommend1.png",
      "title": "每日推荐 | 今天从《不得不爱》听起 | 私人雷达",
      "type": "每日推荐",
      "top": "#660000",
      "bottom": "#382e2f"
    }
  ]
}
```

---

### 2. 获取歌曲列表

获取所有歌曲数据。

**请求**

```
GET /api/songs
```

**响应**

| 字段 | 类型 | 说明 |
|------|------|------|
| songList | object[] | 歌曲列表 |

**songList 字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| img | string | 歌曲封面图 URL |
| name | string | 歌曲名称 |
| author | string | 歌手 |
| url | string | 音频文件 URL |
| id | string | 歌曲 ID |

**响应示例**

```json
{
  "songList": [
    {
      "img": "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/0.jpg",
      "name": "直到世界的尽头",
      "author": "WANDS",
      "url": "http://yjy-teach-oss.oss-cn-beijing.aliyuncs.com/HeimaCloudMusic/0.m4a",
      "id": "0000"
    }
  ]
}
```

---

## 快速开始

### 启动服务

```bash
java -jar backend-0.0.1-SNAPSHOT.jar
```

### 调用示例

**curl**
```bash
# 获取推荐数据
curl http://121.40.239.49:8080/api/recommend

# 获取歌曲列表
curl http://121.40.239.49:8080/api/songs
```

**JavaScript (fetch)**
```javascript
// 获取推荐数据
fetch('http://121.40.239.49:8080/api/recommend')
  .then(res => res.json())
  .then(data => {
    console.log(data.swiperList);      // 轮播图
    console.log(data.recommendList);   // 官方推荐
    console.log(data.dailyRecommend);  // 最新音乐
  });

// 获取歌曲列表
fetch('http://121.40.239.49:8080/api/songs')
  .then(res => res.json())
  .then(data => {
    console.log(data.songList);        // 歌曲列表
  });
```

**Axios**
```javascript
// 获取推荐数据
axios.get('http://121.40.239.49:8080/api/recommend')
  .then(response => {
    const { swiperList, recommendList, dailyRecommend } = response.data;
  });

// 获取歌曲列表
axios.get('http://121.40.239.49:8080/api/songs')
  .then(response => {
    const { songList } = response.data;
  });
```

---

## 部署

### 运行

```bash
java -jar backend-0.0.1-SNAPSHOT.jar
```

### 后台运行

```bash
nohup java -jar backend-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
```

### 修改端口

```bash
java -jar backend-0.0.1-SNAPSHOT.jar --server.port=80
```
