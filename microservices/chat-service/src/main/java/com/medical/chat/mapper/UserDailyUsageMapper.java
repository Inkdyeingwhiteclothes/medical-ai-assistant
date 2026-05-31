package com.medical.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.chat.entity.UserDailyUsage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface UserDailyUsageMapper extends BaseMapper<UserDailyUsage> {
    
    /**
     * 根据用户ID和日期查询
     */
    @Select("SELECT user_id, usage_date, count FROM user_daily_usage " +
            "WHERE user_id = #{userId} AND usage_date = #{usageDate}")
    UserDailyUsage selectByUserIdAndDate(@Param("userId") Long userId, 
                                         @Param("usageDate") LocalDate usageDate);
    
    /**
     * 插入或增加计数（使用ON DUPLICATE KEY UPDATE）
     */
    @Insert("INSERT INTO user_daily_usage (user_id, usage_date, count) " +
            "VALUES (#{userId}, #{usageDate}, 1) " +
            "ON DUPLICATE KEY UPDATE count = count + 1")
    int insertOrIncrement(UserDailyUsage usage);
}

