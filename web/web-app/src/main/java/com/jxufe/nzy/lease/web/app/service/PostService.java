package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.web.app.vo.post.PostDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostPublishVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostQueryVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportVo;

/**
 * 帖子Service接口
 */
public interface PostService extends IService<Post> {

    /**
     * 分页查询帖子列表
     * @param page 分页对象
     * @param queryVo 查询条件
     * @return 帖子列表
     */
    IPage<PostItemVo> pagePostItemVo(Page<PostItemVo> page, PostQueryVo queryVo);

    /**
     * 根据ID查询帖子详情
     * @param id 帖子ID
     * @return 帖子详情
     */
    PostDetailVo getDetailById(Long id);

    /**
     * 发布帖子
     * @param publishVo 发布请求
     * @return 帖子ID
     */
    Long publishPost(PostPublishVo publishVo);

    /**
     * 删除帖子
     * @param id 帖子ID
     */
    void deletePost(Long id);

    /**
     * 点赞/取消点赞帖子
     * @param id 帖子ID
     * @return 是否点赞成功（true-点赞，false-取消点赞）
     */
    Boolean toggleLikePost(Long id);

    /**
     * 举报帖子
     * @param id 帖子ID
     * @param reportVo 举报信息
     */
    void reportPost(Long id, PostReportVo reportVo);

    /**
     * 增加浏览次数
     * @param id 帖子ID
     */
    void incrementViewCount(Long id);
}

