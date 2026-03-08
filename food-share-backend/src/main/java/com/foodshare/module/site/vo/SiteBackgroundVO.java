package com.foodshare.module.site.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SiteBackgroundVO {

    private String configKey;

    private String label;

    private String configValue;
}
