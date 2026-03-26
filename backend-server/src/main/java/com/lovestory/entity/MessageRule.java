package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("leavSet")
public class MessageRule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String jiequ;
    private String lanjie;
    private String lanjiezf;
}
