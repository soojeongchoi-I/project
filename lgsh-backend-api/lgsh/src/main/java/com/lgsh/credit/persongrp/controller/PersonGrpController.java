package com.lgsh.credit.persongrp.controller;

import com.lgsh.credit.persongrp.dto.PersonGrpBatchRequest;
import com.lgsh.credit.persongrp.dto.PersonGrpRequest;
import com.lgsh.credit.persongrp.dto.PersonGrpResponse;
import com.lgsh.credit.persongrp.service.PersonGrpService;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 관리그룹 Controller
 * REST API 엔드포인트: /api/v1/person-grps
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/person-grps")
@RequiredArgsConstructor
public class PersonGrpController {

    private final PersonGrpService personGrpService;

    /**
     * 관리그룹 목록 조회 (페이징 지원)
     * GET /api/v1/person-grps?personGrp={personGrp}&personGrpNm={personGrpNm}&companyId={companyId}&userId={userId}&useYn={useYn}&page={page}&size={size}
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PersonGrpResponse>>> getPersonGrpList(
            @RequestParam(required = false) String personGrp,
            @RequestParam(required = false) String personGrpNm,
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false, defaultValue = "Y") String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size
    ) {
        log.info("[API] GET /api/v1/person-grps - personGrp: {}, personGrpNm: {}, companyId: {}, page: {}, size: {}",
                personGrp, personGrpNm, companyId, page, size);

        List<PersonGrpResponse> list = personGrpService.getPersonGrpList(
                personGrp, personGrpNm, companyId, userId, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_PSN_GRP_001", "관리그룹 목록 조회 성공", list)
        );
    }

    /**
     * 관리그룹 단건 조회
     * GET /api/v1/person-grps/{personGrp}/{userId}
     */
    @GetMapping("/{personGrp}/{userId}")
    public ResponseEntity<ApiResponse<PersonGrpResponse>> getPersonGrp(
            @PathVariable String personGrp,
            @PathVariable String userId
    ) {
        log.info("[API] GET /api/v1/person-grps/{}/{}", personGrp, userId);

        PersonGrpResponse response = personGrpService.getPersonGrp(personGrp, userId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_PSN_GRP_002", "관리그룹 조회 성공", response)
        );
    }

    /**
     * 관리그룹 등록
     * POST /api/v1/person-grps
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createPersonGrp(
            @Valid @RequestBody PersonGrpRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/person-grps - personGrp: {}", request.getPersonGrp());

        String regUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        personGrpService.createPersonGrp(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_PSN_GRP_003", "관리그룹 등록 성공"));
    }

    /**
     * 관리그룹 수정
     * PUT /api/v1/person-grps/{personGrp}/{userId}
     */
    @PutMapping("/{personGrp}/{userId}")
    public ResponseEntity<ApiResponse<Void>> updatePersonGrp(
            @PathVariable String personGrp,
            @PathVariable String userId,
            @Valid @RequestBody PersonGrpRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/person-grps/{}/{}", personGrp, userId);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        personGrpService.updatePersonGrp(personGrp, userId, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_PSN_GRP_004", "관리그룹 수정 성공")
        );
    }

    /**
     * 관리그룹 삭제
     * - 참조 데이터 없음: 물리 삭제
     * - 참조 데이터 있음: 논리 삭제 (USE_YN = 'N')
     * DELETE /api/v1/person-grps/{personGrp}/{userId}
     */
    @DeleteMapping("/{personGrp}/{userId}")
    public ResponseEntity<ApiResponse<Void>> deletePersonGrp(
            @PathVariable String personGrp,
            @PathVariable String userId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] DELETE /api/v1/person-grps/{}/{}", personGrp, userId);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        int deleteType = personGrpService.deletePersonGrp(personGrp, userId, updUserId);

        String message = (deleteType == 1) ? "관리그룹이 삭제되었습니다." : "관리그룹이 미사용 처리되었습니다.";

        return ResponseEntity.ok(
                ApiResponse.success("SUC_PSN_GRP_005", message)
        );
    }

    /**
     * 관리그룹 배치 등록
     * POST /api/v1/person-grps/batch
     */
    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<Map<String, Object>>> batchCreatePersonGrp(
            @Valid @RequestBody PersonGrpBatchRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/person-grps/batch - 건수: {}", request.getItems().size());

        String regUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        Map<String, Object> result = personGrpService.batchCreatePersonGrp(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_PSN_GRP_006", "관리그룹 일괄 등록 완료", result));
    }
}
