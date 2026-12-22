package com.lcsk42.biz.cs.service.impl;

import com.lcsk42.biz.cs.common.constant.CsRedisKeyConstant;
import com.lcsk42.biz.cs.common.exception.CsErrorCode;
import com.lcsk42.biz.cs.mapper.ChatConfigMapper;
import com.lcsk42.biz.cs.model.ChatConfigPO;
import com.lcsk42.biz.cs.model.dto.ChatConfigDTO;
import com.lcsk42.biz.cs.service.ChatConfigService;
import com.lcsk42.frameworks.starter.cache.core.Cache;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatConfigServiceImpl
        extends ServiceImpl<ChatConfigMapper, ChatConfigPO>
        implements ChatConfigService {

    private static final String CHAT_CONFIG_CACHE_KEY = CsRedisKeyConstant.getChatConfigKey(0L);
    private static final Duration CHAT_CONFIG_CACHE_TIMEOUT = Duration.ofDays(1);
    private static final long SINGLETON_CONFIG_ID = 1L;

    private final Cache cache;

    @Override
    public ChatConfigPO getOrCreate() {
        ChatConfigPO cached = cache.get(CHAT_CONFIG_CACHE_KEY, ChatConfigPO.class);
        if (cached != null) {
            return cached;
        }
        ChatConfigPO configPO = findConfig().orElseGet(this::createDefaultConfig);
        cache.put(CHAT_CONFIG_CACHE_KEY, configPO, CHAT_CONFIG_CACHE_TIMEOUT);
        return configPO;
    }

    @Override
    public ChatConfigPO update(ChatConfigDTO chatConfigDTO) {
        ChatConfigPO existing = findConfig().orElseGet(this::createDefaultConfig);
        if (chatConfigDTO.getConnectRule() != null) {
            existing.setConnectRule(chatConfigDTO.getConnectRule());
        }
        if (chatConfigDTO.getAutoInvitation() != null) {
            existing.setAutoInvitation(chatConfigDTO.getAutoInvitation());
        }
        if (chatConfigDTO.getAutoInvitationWaitingTime() != null) {
            existing.setAutoInvitationWaitingTime(chatConfigDTO.getAutoInvitationWaitingTime());
        }
        if (chatConfigDTO.getComfort() != null) {
            existing.setComfort(chatConfigDTO.getComfort());
        }
        if (chatConfigDTO.getComfortTimeoutSecond() != null) {
            existing.setComfortTimeoutSecond(chatConfigDTO.getComfortTimeoutSecond());
        }
        if (chatConfigDTO.getComfortMultiple() != null) {
            existing.setComfortMultiple(chatConfigDTO.getComfortMultiple());
        }
        if (chatConfigDTO.getComfortRandom() != null) {
            existing.setComfortRandom(chatConfigDTO.getComfortRandom());
        }
        if (chatConfigDTO.getTimeoutCloseAndPrompt() != null) {
            existing.setTimeoutCloseAndPrompt(chatConfigDTO.getTimeoutCloseAndPrompt());
        }
        if (chatConfigDTO.getCloseSecond() != null) {
            existing.setCloseSecond(chatConfigDTO.getCloseSecond());
        }
        if (chatConfigDTO.getPromptSecond() != null) {
            existing.setPromptSecond(chatConfigDTO.getPromptSecond());
        }
        if (chatConfigDTO.getLeaveClose() != null) {
            existing.setLeaveClose(chatConfigDTO.getLeaveClose());
        }
        if (chatConfigDTO.getLeaveSecond() != null) {
            existing.setLeaveSecond(chatConfigDTO.getLeaveSecond());
        }
        if (existing.getPromptSecond() != null && existing.getCloseSecond() != null
                && existing.getPromptSecond() > existing.getCloseSecond()) {
            throw CsErrorCode.INVALID_CHAT_CONFIG.toException();
        }
        updateById(existing);
        cache.put(CHAT_CONFIG_CACHE_KEY, existing, CHAT_CONFIG_CACHE_TIMEOUT);
        return existing;
    }

    private Optional<ChatConfigPO> findConfig() {
        return lambdaQuery()
                .orderByAsc(ChatConfigPO::getId)
                .last("LIMIT 1")
                .oneOpt();
    }

    private ChatConfigPO createDefaultConfig() {
        ChatConfigPO configPO = new ChatConfigPO();
        configPO.setId(SINGLETON_CONFIG_ID);
        try {
            save(configPO);
            return configPO;
        } catch (DuplicateKeyException e) {
            return findConfig().orElseThrow(CsErrorCode.INVALID_CHAT_CONFIG::toException);
        }
    }
}
