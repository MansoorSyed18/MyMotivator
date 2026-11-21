package com.lifegrid.dto;

public class BulkDeleteResponseDto {
    private int deletedCount;
    private String message;

    public BulkDeleteResponseDto() {}

    public BulkDeleteResponseDto(int deletedCount, String message) {
        this.deletedCount = deletedCount;
        this.message = message;
    }

    public int getDeletedCount() {
        return deletedCount;
    }

    public void setDeletedCount(int deletedCount) {
        this.deletedCount = deletedCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
