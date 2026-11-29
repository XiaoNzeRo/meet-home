package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.web.app.vo.post.PostDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostQueryVo;
import org.apache.ibatis.annotations.Param;

/**
 * 帖子Mapper
 */
public interface PostMapper extends BaseMapper<Post> {

    /**
     * 分页查询帖子列表
     * @param page 分页对象
     * @param queryVo 查询条件
     * @param currentUserId 当前用户ID
     * @return 帖子列表
     */
    IPage<PostItemVo> pagePostItemVo(Page<PostItemVo> page, 
                                     @Param("queryVo") PostQueryVo queryVo,
                                     @Param("currentUserId") Long currentUserId);

    /**
     * 根据ID查询帖子详情
     * @param id 帖子ID
     * @param currentUserId 当前用户ID
     * @return 帖子详情
     */
    PostDetailVo selectDetailById(@Param("id") Long id, 
                                   @Param("currentUserId") Long currentUserId);
}

