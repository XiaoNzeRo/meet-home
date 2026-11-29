package com.jxufe.nzy.lease.web.app.controller.notice;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import com.jxufe.nzy.lease.web.app.vo.notice.UserNoticeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户通知管理")
@RestController
@RequestMapping("/app/notice")
@RequiredArgsConstructor
public class UserNoticeController {

    private final UserNoticeService userNoticeService;

    @Operation(summary = "分页获取通知列表")
    @GetMapping("page")
    public Result<IPage<UserNoticeVo>> pageNotice(@RequestParam long current, @RequestParam long size) {
        IPage<UserNoticeVo> result = userNoticeService.pageNotice(current, size);
        return Result.ok(result);
    }

    @Operation(summary = "标记通知为已读")
    @PostMapping("read")
    public Result<?> markRead(@RequestParam Long id) {
        userNoticeService.markReadById(id);
        return Result.ok();
    }
}

