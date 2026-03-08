package com.foodshare.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageQuery {

    @Min(Constants.Pagination.DEFAULT_PAGE_NUM)
    private long pageNum = Constants.Pagination.DEFAULT_PAGE_NUM;

    @Min(Constants.Pagination.DEFAULT_PAGE_NUM)
    @Max(Constants.Pagination.MAX_PAGE_SIZE)
    private long pageSize = Constants.Pagination.DEFAULT_PAGE_SIZE;
}
