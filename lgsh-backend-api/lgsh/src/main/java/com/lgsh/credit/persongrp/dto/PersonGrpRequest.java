package com.lgsh.credit.persongrp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리그룹 등록/수정 요청 DTO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonGrpRequest {

    @NotBlank(message = "그룹 코드는 필수입니다.")
    @Size(max = 20, message = "그룹 코드는 20자 이내여야 합니다.")
    private String personGrp;

    @NotBlank(message = "사용자 ID는 필수입니다.")
    @Size(max = 50, message = "사용자 ID는 50자 이내여야 합니다.")
    private String userId;

    @NotBlank(message = "원청사 ID는 필수입니다.")
    @Size(max = 20, message = "원청사 ID는 20자 이내여야 합니다.")
    private String companyId;

    @NotBlank(message = "그룹명은 필수입니다.")
    @Size(max = 100, message = "그룹명은 100자 이내여야 합니다.")
    private String personGrpNm;

    @Size(max = 200, message = "영문명은 200자 이내여야 합니다.")
    private String personNmEng;

    @Size(max = 1, message = "사용여부는 1자여야 합니다.")
    private String useYn;
}
