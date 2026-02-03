package com.lgsh.credit.role.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleRequest {
    private String roleId;
    private String roleNm;
    private String roleDesc;
    private String useYn;
}
