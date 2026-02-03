package com.lgsh.credit.persongrp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 관리그룹 배치 등록 요청 DTO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PersonGrpBatchRequest {

    @NotEmpty(message = "등록할 데이터가 없습니다.")
    @Valid
    private List<PersonGrpRequest> items;
}
