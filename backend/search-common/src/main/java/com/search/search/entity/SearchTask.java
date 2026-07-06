package com.search.search.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.search.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_task")
public class SearchTask extends BaseEntity {

    private String name;

    private Long sourceId;

    private Long configId;

    private String taskType;

    private String schedule;

    private LocalDateTime lastRunTime;

    private LocalDateTime nextRunTime;

    private Integer status;

    private Integer executeStatus;

    private Long totalPages;

    private Long processedPages;

    private Integer successCount;

    private Integer failCount;

    private String errorMsg;

    private String executeLog;
}