package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.web.admin.dto.community.PostStatusUpdateDto;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostQueryVo;

/**
 * 圈子帖子服务（管理端）。
 */
public interface CommunityPostService extends IService<Post> {

    /**
     * 分页查询帖子列表
     */
    IPage<CommunityPostItemVo> pageCommunityPost(Page<CommunityPostItemVo> page,
                                                 CommunityPostQueryVo queryVo);

    /**
     * 查询帖子详情
     */
    CommunityPostDetailVo getDetailById(Long id);

    /**
     * 更新帖子状态（封禁/启用）
     */
    void updateStatus(PostStatusUpdateDto dto);
}
