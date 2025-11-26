package com.itzhihao.demo.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class Follow implements Serializable {
    private Long id;
    private Long followerUid;
    private Long spaceSid;
    private LocalDateTime createdAt;
    // 关联查询字段
    private String spaceName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFollowerUid() {
        return followerUid;
    }

    public void setFollowerUid(Long followerUid) {
        this.followerUid = followerUid;
    }

    public Long getSpaceSid() {
        return spaceSid;
    }

    public void setSpaceSid(Long spaceSid) {
        this.spaceSid = spaceSid;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getSpaceName() {
        return spaceName;
    }

    public void setSpaceName(String spaceName) {
        this.spaceName = spaceName;
    }

    /**
     * 将 LocalDateTime 转换为 Date，用于 JSP 的 fmt:formatDate 标签
     */
    public Date getCreatedAtAsDate() {
        if (createdAt == null) {
            return null;
        }
        return Date.from(createdAt.atZone(ZoneId.systemDefault()).toInstant());
    }
}


