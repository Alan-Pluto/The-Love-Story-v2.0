package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("lovelist")
public class LovelistEvent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer icon;
    private String eventname;
    private String imgurl;
}
