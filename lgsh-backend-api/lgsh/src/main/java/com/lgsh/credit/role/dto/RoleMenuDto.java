package com.lgsh.credit.role.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleMenuDto {
    private String menuId;
    private String menuNm;
    private String parentMenuId;
    private Integer sortOrder;
    private Integer menuLevel;

    // Permission Flags
    private String canRead;
    private String canWrite;
    private String canDelete;
    private String exportYn;

    // For Tree Structure
    private List<RoleMenuDto> children;
}
