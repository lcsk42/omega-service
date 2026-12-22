package com.lcsk42.biz.cs.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.cs.mapper.ChatRecordMapper;
import com.lcsk42.biz.cs.model.ChatRecordPO;
import com.lcsk42.biz.cs.model.dto.ChatRecordPageDTO;
import com.lcsk42.biz.cs.service.ChatRecordService;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatRecordServiceImpl
        extends ServiceImpl<ChatRecordMapper, ChatRecordPO>
        implements ChatRecordService {

    private static final long DEFAULT_PAGE_SIZE = 10L;
    private static final long MAX_PAGE_SIZE = 100L;

    @Override
    public Page<ChatRecordPO> page(ChatRecordPageDTO chatRecordPageDTO) {
        long current = chatRecordPageDTO.getCurrent() == null || chatRecordPageDTO.getCurrent() < 1
                ? 1L
                : chatRecordPageDTO.getCurrent();
        long size = chatRecordPageDTO.getSize() == null || chatRecordPageDTO.getSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(chatRecordPageDTO.getSize(), MAX_PAGE_SIZE);
        return lambdaQuery()
                .orderByDesc(ChatRecordPO::getCreateTime)
                .page(new Page<>(current, size));
    }
}
