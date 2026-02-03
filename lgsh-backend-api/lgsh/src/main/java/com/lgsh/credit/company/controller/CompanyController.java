package com.lgsh.credit.company.controller;

import com.lgsh.credit.company.dto.CompanyRequest;
import com.lgsh.credit.company.dto.CompanyResponse;
import com.lgsh.credit.company.service.CompanyService;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.security.domain.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 원청사 API Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /**
     * 원청사 목록 조회 (페이징, 검색 지원)
     * GET /api/v1/companies?keyword={}&companyType={}&contractStatus={}&useYn={}&page={}&size={}
     *
     * @param keyword 검색어 (원청사명, 사업자번호)
     * @param companyType 원청사 유형 (SELF/DEMO/PROD)
     * @param contractStatus 계약상태 (ACTIVE/EXPIRED/WAITING)
     * @param useYn 사용여부 (Y/N)
     * @param page 페이지 번호 (0-based)
     * @param size 페이지 크기
     * @return 원청사 목록 및 전체 건수
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCompanyList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String companyType,
            @RequestParam(required = false) String contractStatus,
            @RequestParam(required = false) String useYn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("[API] GET /api/v1/companies - keyword: {}, companyType: {}, contractStatus: {}, useYn: {}, page: {}, size: {}",
                keyword, companyType, contractStatus, useYn, page, size);

        Map<String, Object> result = companyService.getCompanyListSP(
                keyword, companyType, contractStatus, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_COMPANY_001", "원청사 목록 조회 성공", result)
        );
    }

    /**
     * 원청사 목록 조회 (콤보박스용)
     * GET /api/v1/companies/combo?useYn={useYn}
     *
     * @param useYn 사용여부 필터 (null=전체, Y=사용중, N=미사용)
     * @return 원청사 목록
     */
    @GetMapping("/combo")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getCompanyComboList(
            @RequestParam(required = false, defaultValue = "Y") String useYn
    ) {
        log.info("[API] GET /api/v1/companies/combo - useYn: {}", useYn);

        List<CompanyResponse> list = companyService.getCompanyList(useYn);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_COMPANY_002", "원청사 목록 조회 성공", list)
        );
    }

    /**
     * 원청사 단건 조회
     * GET /api/v1/companies/{companyId}
     *
     * @param companyId 원청사 ID
     * @return 원청사 정보
     */
    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompany(
            @PathVariable String companyId
    ) {
        log.info("[API] GET /api/v1/companies/{}", companyId);

        CompanyResponse company = companyService.getCompany(companyId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_COMPANY_003", "원청사 조회 성공", company)
        );
    }

    /**
     * 원청사 등록
     * POST /api/v1/companies
     *
     * @param request 등록 요청 DTO
     * @param userDetails 인증된 사용자 정보
     * @return 생성된 원청사 ID
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> createCompany(
            @Valid @RequestBody CompanyRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/companies - companyId: {}", request.getCompanyId());

        String regUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        String createdCompanyId = companyService.createCompany(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_COMPANY_004", "원청사가 성공적으로 등록되었습니다.",
                        Map.of("companyId", createdCompanyId)));
    }

    /**
     * 원청사 수정
     * PUT /api/v1/companies/{companyId}
     *
     * @param companyId 원청사 ID
     * @param request 수정 요청 DTO
     * @param userDetails 인증된 사용자 정보
     * @return 성공 메시지
     */
    @PutMapping("/{companyId}")
    public ResponseEntity<ApiResponse<Void>> updateCompany(
            @PathVariable String companyId,
            @RequestBody CompanyRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/companies/{}", companyId);

        String updUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        companyService.updateCompany(companyId, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_COMPANY_005", "원청사 정보가 수정되었습니다.", null)
        );
    }

    /**
     * 원청사 삭제
     * DELETE /api/v1/companies/{companyId}
     *
     * @param companyId 원청사 ID
     * @param userDetails 인증된 사용자 정보
     * @return 성공 메시지
     */
    @DeleteMapping("/{companyId}")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(
            @PathVariable String companyId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        log.info("[API] DELETE /api/v1/companies/{}", companyId);

        String delUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        companyService.deleteCompany(companyId, delUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_COMPANY_006", "원청사가 삭제되었습니다.", null)
        );
    }
}
