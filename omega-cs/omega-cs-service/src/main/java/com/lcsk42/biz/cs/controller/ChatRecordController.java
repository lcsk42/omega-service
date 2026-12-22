package com.lcsk42.biz.cs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.cs.common.exception.CsErrorCode;
import com.lcsk42.biz.cs.model.ChatRecordPO;
import com.lcsk42.biz.cs.model.convert.ChatRecordConverter;
import com.lcsk42.biz.cs.model.dto.ChatRecordDTO;
import com.lcsk42.biz.cs.model.dto.ChatRecordPageDTO;
import com.lcsk42.biz.cs.model.vo.ChatRecordVO;
import com.lcsk42.biz.cs.service.ChatRecordService;
import com.lcsk42.frameworks.starter.cache.core.Cache;
import com.lcsk42.frameworks.starter.convention.model.response.PageResult;
import com.lcsk42.frameworks.starter.core.util.CacheUtil;
import com.lcsk42.frameworks.starter.database.mybatisplus.model.page.PageResults;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Locale;

@Slf4j
@RestController
@RequestMapping("/chat/record")
@RequiredArgsConstructor
@Tag(description = "留言记录", name = "留言记录")
public class ChatRecordController {

    private static final int MAX_SUBMISSIONS = 5;
    private static final Duration RATE_LIMIT_WINDOW = Duration.ofMinutes(10);

    private final ChatRecordService chatRecordService;

    private final Cache cache;

    @PostMapping
    @Operation(summary = "留言信息", description = "新增留言")
    public ChatRecordVO add(@Valid @RequestBody ChatRecordDTO chatRecordDTO,
            HttpServletRequest request) {
        String identifier = StringUtils.defaultIfBlank(
                StringUtils.defaultIfBlank(chatRecordDTO.getEmail(), chatRecordDTO.getMobile()),
                request.getRemoteAddr());
        String rateLimitKey = CacheUtil.buildKey("cs", "chat-record", "limit",
                StringUtils.trimToEmpty(identifier).toLowerCase(Locale.ROOT));
        long attempts = cache.incr(rateLimitKey);
        if (attempts == 1) {
            cache.expire(rateLimitKey, RATE_LIMIT_WINDOW);
        }
        if (attempts > MAX_SUBMISSIONS) {
            throw CsErrorCode.CHAT_RECORD_SUBMIT_TOO_FREQUENT.toException();
        }
        ChatRecordPO po = ChatRecordConverter.INSTANCE.toP(chatRecordDTO);
        chatRecordService.save(po);
        return ChatRecordConverter.INSTANCE.toV(po);
    }

    @GetMapping("/page")
    @Operation(summary = "留言信息(page)", description = "列表查看")
    @PreAuthorize("@permissionChecker.has('admin:cs:record:list')")
    public PageResult<ChatRecordVO> page(
            @ModelAttribute @ParameterObject ChatRecordPageDTO chatRecordPageDTO) {
        Page<ChatRecordPO> page = chatRecordService.page(chatRecordPageDTO);
        return PageResults.of(page, ChatRecordConverter.INSTANCE::toV);
    }
}
