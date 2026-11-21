package com.lifegrid.dto;

import java.util.List;

public class BulkDeleteRequestDto {
    private List<Long> ids;

    public BulkDeleteRequestDto() {}

    public BulkDeleteRequestDto(List<Long> ids) {
        this.ids = ids;
    }

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }
}
