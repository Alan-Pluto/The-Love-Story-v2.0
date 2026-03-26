package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("loveImg")
public class AlbumPhoto {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("imgDatd")
    private String imgDatd;
    @TableField("imgText")
    private String imgText;
    @TableField("imgUrl")
    private String imgUrl;
}
