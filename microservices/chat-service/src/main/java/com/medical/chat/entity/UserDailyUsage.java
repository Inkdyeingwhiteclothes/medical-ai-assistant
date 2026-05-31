package com.medical.chat.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@TableName("user_daily_usage")
public class UserDailyUsage implements Serializable {

    private Long userId;

    private LocalDate usageDate;

    private Integer count;
}
