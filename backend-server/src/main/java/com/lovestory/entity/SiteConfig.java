package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("config")
public class SiteConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String boy;
    private String girl;
    private String title;
    private String logo;
    private String writing;
    private String boyimg;
    private String girlimg;
    @TableField("startTime")
    private String startTime;
    private String icp;
    @TableField("Copyright")
    private String copyright;
    private String card1;
    private String card2;
    private String card3;
    private String card4;
    private String card5;
    private String deci1;
    private String deci2;
    private String deci3;
    private String deci4;
    private String deci5;
    private String bgimg;
}
