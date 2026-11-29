package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.model.enums.PostStatus;
import com.jxufe.nzy.lease.web.admin.dto.community.PostStatusUpdateDto;
import com.jxufe.nzy.lease.web.admin.mapper.CommunityPostMapper;
import com.jxufe.nzy.lease.web.admin.service.CommunityPostService;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostQueryVo;
import org.springframework.stereotype.Service;

/**
 * 圈子帖子服务实现（管理端）。
 */
@Service
public class CommunityPostServiceImpl extends ServiceImpl<CommunityPostMapper, Post>
        implements CommunityPostService {

    private final CommunityPostMapper communityPostMapper;

    public CommunityPostServiceImpl(CommunityPostMapper communityPostMapper) {
        this.communityPostMapper = communityPostMapper;
    }

    @Override
    public IPage<CommunityPostItemVo> pageCommunityPost(Page<CommunityPostItemVo> page,
                                                        CommunityPostQueryVo queryVo) {
        return communityPostMapper.pageCommunityPost(page, queryVo);
    }

    @Override
    public CommunityPostDetailVo getDetailById(Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "帖子 id 不能为空");
        }
        return communityPostMapper.selectDetailById(id);
    }

    @Override
    public void updateStatus(PostStatusUpdateDto dto) {
        if (dto == null || dto.getPostId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "帖子 id 不能为空");
        }
        if (dto.getStatus() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "目标状态不能为空");
        }

        // 仅允许切换“正常/封禁”两种状态
        Integer targetStatus = dto.getStatus();
        if (!PostStatus.NORMAL.getCode().equals(targetStatus)
                && !PostStatus.BANNED.getCode().equals(targetStatus)) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "帖子状态不合法");
        }

        Post post = this.getById(dto.getPostId());
        if (post == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在");
        }

        LambdaUpdateWrapper<Post> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Post::getId, dto.getPostId())
                .set(Post::getStatus, targetStatus);
        this.update(wrapper);
    }
}
