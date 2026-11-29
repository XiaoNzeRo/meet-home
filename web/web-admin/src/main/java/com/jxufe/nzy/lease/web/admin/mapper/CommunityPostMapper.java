package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostQueryVo;
import org.apache.ibatis.annotations.Param;

/**
 * 圈子帖子 Mapper（管理端）。
 */
public interface CommunityPostMapper extends BaseMapper<Post> {

    /**
     * 分页查询帖子列表
     */
    IPage<CommunityPostItemVo> pageCommunityPost(Page<CommunityPostItemVo> page,
                                                 @Param("queryVo") CommunityPostQueryVo queryVo);

    /**
     * 查询帖子详情
     */
    CommunityPostDetailVo selectDetailById(@Param("id") Long id);
}
