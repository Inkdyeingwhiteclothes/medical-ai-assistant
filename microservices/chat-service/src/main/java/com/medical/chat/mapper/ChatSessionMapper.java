package com.medical.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.chat.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
}
