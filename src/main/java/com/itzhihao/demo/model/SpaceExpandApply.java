package com.itzhihao.demo.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class SpaceExpandApply implements Serializable {
    private Long applyId;
    private Long sid;
    private Long uid;
    private Integer downloadCount;
    private Long currentSize;
    private Long applySize;
    private String reason;
    private String status;
    private Long reviewerId;
    private String reviewRemark;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public Long getApplyId() {
        return applyId;
    }

    public void setApplyId(Long applyId) {
        this.applyId = applyId;
    }

    public Long getSid() {
        return sid;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Integer getDownloadCount() {
        return downloadCount;
    }

    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
    }

    public Long getCurrentSize() {
        return currentSize;
    }

    public void setCurrentSize(Long currentSize) {
        this.currentSize = currentSize;
    }

    public Long getApplySize() {
        return applySize;
    }

    public void setApplySize(Long applySize) {
        this.applySize = applySize;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getReviewRemark() {
        return reviewRemark;
    }

    public void setReviewRemark(String reviewRemark) {
        this.reviewRemark = reviewRemark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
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

    /**
     * 将 LocalDateTime 转换为 Date，用于 JSP 的 fmt:formatDate 标签
     */
    public Date getReviewedAtAsDate() {
        if (reviewedAt == null) {
            return null;
        }
        return Date.from(reviewedAt.atZone(ZoneId.systemDefault()).toInstant());
    }
}



