package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("leaving")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    @TableField("QQ")
    private String qq;
    @TableField("text")
    private String text;
    private String time;
    private String ip;
    private String city;
}
