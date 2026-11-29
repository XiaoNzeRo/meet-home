package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.web.app.mapper.UserNoticeMapper;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import com.jxufe.nzy.lease.web.app.vo.notice.UserNoticeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserNoticeServiceImpl extends ServiceImpl<UserNoticeMapper, UserNotice> implements UserNoticeService {

    private final UserNoticeMapper userNoticeMapper;

    @Override
    public IPage<UserNoticeVo> pageNotice(long current, long size) {
        Long userId = LoginUserHolder.get().getUserId();
        Page<UserNoticeVo> page = new Page<>(current, size);
        return userNoticeMapper.pageNotice(page, userId);
    }

    @Override
    public void saveNotice(UserNotice notice) {
        this.save(notice);
    }

    @Override
    public void markReadById(Long noticeId) {
        // 只允许当前用户将自己的通知标记为已读
        Long userId = LoginUserHolder.get().getUserId();
        LambdaUpdateWrapper<UserNotice> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserNotice::getId, noticeId)
                .eq(UserNotice::getUserId, userId)
                .eq(UserNotice::getIsDeleted, 0)
                .set(UserNotice::getIsRead, true);
        this.update(wrapper);
    }
}

