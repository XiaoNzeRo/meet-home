# 消息通知接口文档

## 1. 实体定义

### UserNotice (用户通知)

| 字段名 | 类型 | 说明 |
| --- | --- | --- |
| id | Long | 通知ID |
| userId | Long | 接收通知的用户ID |
| senderId | Long | 发送通知的用户ID |
| type | Integer | 通知类型：1-系统通知，2-点赞帖子，3-点赞评论，4-回复帖子，5-回复评论 |
| title | String | 通知标题 |
| content | String | 通知内容 |
| targetId | Long | 目标对象ID（帖子ID或评论ID） |
| postId | Long | 关联的帖子ID（用于跳转） |
| isRead | Boolean | 是否已读：0-未读，1-已读 |
| createTime | Date | 创建时间 |

### UserNoticeVo (前端展示VO)

| 字段名 | 类型 | 说明 |
| --- | --- | --- |
| id | Long | 通知ID |
| type | Integer | 通知类型 |
| title | String | 通知标题 |
| content | String | 通知内容 |
| targetId | Long | 目标对象ID |
| postId | Long | 关联的帖子ID |
| isRead | Boolean | 是否已读 |
| createTime | String | 创建时间 |
| senderId | Long | 发送人ID |
| senderNickname | String | 发送人昵称 |
| senderAvatarUrl | String | 发送人头像 |

## 2. 接口列表

### 2.1 分页获取通知列表

**接口地址**: `/app/notice/page`

**请求方式**: `GET`

**接口描述**: 分页获取当前用户的通知列表，包含系统通知、点赞、回复等。

**请求参数**:

| 参数名称 | 说明 | 类型 | 是否必须 | 示例值 |
| --- | --- | --- | --- | --- |
| current | 当前页码 | int | 是 | 1 |
| size | 每页大小 | int | 是 | 10 |

**响应结果**:

```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "records": [
      {
        "id": 1,
        "type": 2,
        "title": "收到新的点赞",
        "content": "赞了你的帖子",
        "targetId": 101,
        "postId": 101,
        "isRead": false,
        "createTime": "2023-10-27 10:00:00",
        "senderId": 2,
        "senderNickname": "张三",
        "senderAvatarUrl": "http://..."
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

## 3. 数据库变更

新增 `user_notice` 表，详情请参考 `doc/message_tables.sql`。

