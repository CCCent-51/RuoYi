package com.ruoyi.common.flood.model;

import com.ruoyi.common.flood.enums.BlockType;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 黑名单条目
 *
 * @author ruoyi
 */
public class BlackListEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 封禁目标（IP/用户ID/设备ID）
     */
    private String target;

    /**
     * 封禁类型
     */
    private BlockType blockType;

    /**
     * 封禁原因
     */
    private String reason;

    /**
     * 封禁开始时间
     */
    private LocalDateTime startTime;

    /**
     * 封禁结束时间（null 表示永久封禁）
     */
    private LocalDateTime endTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    public BlackListEntry() {
    }

    public BlackListEntry(String target, BlockType blockType, String reason, LocalDateTime endTime) {
        this.target = target;
        this.blockType = blockType;
        this.reason = reason;
        this.endTime = endTime;
        this.startTime = LocalDateTime.now();
        this.createTime = LocalDateTime.now();
    }

    public boolean isExpired() {
        if (endTime == null) {
            return false; // 永久封禁
        }
        return LocalDateTime.now().isAfter(endTime);
    }

    // Getters and Setters
    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public BlockType getBlockType() {
        return blockType;
    }

    public void setBlockType(BlockType blockType) {
        this.blockType = blockType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "BlackListEntry{" +
                "target='" + target + '\'' +
                ", blockType=" + blockType +
                ", reason='" + reason + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                '}';
    }
}
