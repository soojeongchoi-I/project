package com.lgsh.credit.company.service;

import com.lgsh.credit.code.service.CommonCodeService;
import com.lgsh.credit.company.dto.CompanyRequest;
import com.lgsh.credit.company.dto.CompanyResponse;
import com.lgsh.credit.company.mapper.CompanyMapper;
import com.lgsh.credit.company.vo.CompanyVO;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 원청사 Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyMapper companyMapper;
    private final CommonCodeService commonCodeService;

    /**
     * 원청사 목록 조회 (SP 호출)
     * @param keyword 검색어 (원청사명, 사업자번호)
     * @param companyType 원청사 유형
     * @param contractStatus 계약상태
     * @param useYn 사용여부
     * @param page 페이지 번호
     * @param size 페이지 크기
     * @return 원청사 목록 및 전체 건수
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getCompanyListSP(
            String keyword,
            String companyType,
            String contractStatus,
            String useYn,
            int page,
            int size) {
        log.info("[Company] 원청사 목록 조회 - keyword: {}, companyType: {}, contractStatus: {}, useYn: {}, page: {}, size: {}",
                keyword, companyType, contractStatus, useYn, page, size);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", keyword);
        params.put("companyType", companyType);
        params.put("contractStatus", contractStatus);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        // SP 호출
        companyMapper.selectCompanyListSP(params);

        // 결과 추출
        @SuppressWarnings("unchecked")
        List<CompanyVO> voList = (List<CompanyVO>) params.get("result");
        Integer totalCount = (Integer) params.get("totalCount");

        log.info("[Company] 조회 결과 건수: {}", voList != null ? voList.size() : 0);

        // VO -> Response 변환
        List<CompanyResponse> list = voList != null
                ? voList.stream().map(CompanyResponse::from).collect(Collectors.toList())
                : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("content", list);
        result.put("totalCount", totalCount != null ? totalCount : 0);
        return result;
    }

    /**
     * 원청사 목록 조회 (콤보박스용)
     * @param useYn 사용여부 (null이면 전체 조회, 'Y'/'N' 필터링 가능)
     * @return 원청사 목록
     */
    @Transactional(readOnly = true)
    public List<CompanyResponse> getCompanyList(String useYn) {
        log.info("[Company] 원청사 목록 조회 - useYn: {}", useYn);

        List<CompanyVO> voList = companyMapper.selectCompanyList(useYn);

        log.info("[Company] 조회 결과 건수: {}", voList != null ? voList.size() : 0);

        return voList.stream()
                .map(CompanyResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 원청사 단건 조회
     * @param companyId 원청사 ID
     * @return 원청사 정보
     */
    @Transactional(readOnly = true)
    public CompanyResponse getCompany(String companyId) {
        log.info("[Company] 원청사 단건 조회 - companyId: {}", companyId);

        CompanyVO vo = companyMapper.selectCompany(companyId);

        if (vo == null) {
            throw new BusinessException(ErrorCode.COMPANY_NOT_FOUND);
        }

        return CompanyResponse.from(vo);
    }

    /**
     * 원청사 상세 조회 (SP 호출)
     * @param companyId 원청사 ID
     * @return 원청사 정보
     */
    @Transactional(readOnly = true)
    public CompanyResponse getCompanyDetailSP(String companyId) {
        log.info("[Company] 원청사 상세 조회 (SP) - companyId: {}", companyId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);

        // SP 호출
        companyMapper.selectCompanyDetailSP(params);

        // 결과 추출
        @SuppressWarnings("unchecked")
        List<CompanyVO> voList = (List<CompanyVO>) params.get("result");
        String resultCode = (String) params.get("resultCode");

        if (!"SUCCESS".equals(resultCode) || voList == null || voList.isEmpty()) {
            throw new BusinessException(ErrorCode.COMPANY_NOT_FOUND);
        }

        return CompanyResponse.from(voList.get(0));
    }

    /**
     * 원청사 등록 (SP 호출)
     * @param request 등록 요청 DTO
     * @param regUserId 등록자 ID
     * @return 생성된 원청사 ID
     */
    @Transactional
    public String createCompany(CompanyRequest request, String regUserId) {
        log.info("[Company] 원청사 등록 시도: ID={}, Name={}", request.getCompanyId(), request.getCompanyNm());

        // 공통코드 기반 유효성 검증
        validateCompanyRequest(request);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", request.getCompanyId());
        params.put("companyNm", request.getCompanyNm());
        params.put("companyType", request.getCompanyType());
        params.put("businessNo", request.getBusinessNo());
        params.put("ceoNm", request.getCeoNm());
        params.put("telNo", request.getTelNo());
        params.put("email", request.getEmail());
        params.put("address", request.getAddress());
        params.put("dbConnectionInfo", request.getDbConnectionInfo());
        params.put("serviceUrl", request.getServiceUrl());
        params.put("contractStartDt", request.getContractStartDt());
        params.put("contractEndDt", request.getContractEndDt());
        params.put("contractStatus", request.getContractStatus() != null ? request.getContractStatus() : "ACTIVE");
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("regUserId", regUserId);

        // SP 호출
        companyMapper.insertCompany(params);

        // 결과 처리
        Integer resultCode = (Integer) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 1) {
            log.error("[Company] 원청사 등록 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.DUPLICATE_COMPANY_ID);
            } else if (resultCode != null && resultCode == -6) {
                throw new BusinessException(ErrorCode.DUPLICATE_BUSINESS_NO);
            }
            throw new BusinessException(ErrorCode.COMPANY_CREATE_FAILED);
        }

        log.info("[Company] 원청사 등록 완료: {}", request.getCompanyId());
        return request.getCompanyId();
    }

    /**
     * 원청사 수정 (SP 호출)
     * @param companyId 원청사 ID
     * @param request 수정 요청 DTO
     * @param updUserId 수정자 ID
     */
    @Transactional
    public void updateCompany(String companyId, CompanyRequest request, String updUserId) {
        log.info("[Company] 원청사 수정 시도: ID={}", companyId);

        // 공통코드 기반 유효성 검증
        validateCompanyRequest(request);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);
        params.put("companyNm", request.getCompanyNm());
        params.put("companyType", request.getCompanyType());
        params.put("businessNo", request.getBusinessNo());
        params.put("ceoNm", request.getCeoNm());
        params.put("telNo", request.getTelNo());
        params.put("email", request.getEmail());
        params.put("address", request.getAddress());
        params.put("dbConnectionInfo", request.getDbConnectionInfo());
        params.put("serviceUrl", request.getServiceUrl());
        params.put("contractStartDt", request.getContractStartDt());
        params.put("contractEndDt", request.getContractEndDt());
        params.put("contractStatus", request.getContractStatus() != null ? request.getContractStatus() : "ACTIVE");
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("updUserId", updUserId);

        // SP 호출
        companyMapper.updateCompany(params);

        // 결과 처리
        Integer resultCode = (Integer) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 1) {
            log.error("[Company] 원청사 수정 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.COMPANY_NOT_FOUND);
            } else if (resultCode != null && resultCode == -6) {
                throw new BusinessException(ErrorCode.DUPLICATE_BUSINESS_NO);
            }
            throw new BusinessException(ErrorCode.COMPANY_UPDATE_FAILED);
        }

        log.info("[Company] 원청사 수정 완료: {}", companyId);
    }

    /**
     * 원청사 삭제 (SP 호출)
     * @param companyId 원청사 ID
     * @param delUserId 삭제자 ID
     */
    @Transactional
    public void deleteCompany(String companyId, String delUserId) {
        log.info("[Company] 원청사 삭제 시도: ID={}", companyId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);
        params.put("delUserId", delUserId);

        // SP 호출
        companyMapper.deleteCompany(params);

        // 결과 처리
        Integer resultCode = (Integer) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 1) {
            log.error("[Company] 원청사 삭제 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.COMPANY_NOT_FOUND);
            } else if (resultCode != null && resultCode == -7) {
                throw new BusinessException(ErrorCode.COMPANY_HAS_USERS);
            }
            throw new BusinessException(ErrorCode.COMPANY_DELETE_FAILED);
        }

        log.info("[Company] 원청사 삭제 완료: {}", companyId);
    }

    /**
     * 활성 원청사 목록 조회 (사용여부 Y만)
     * @return 활성 원청사 목록
     */
    @Transactional(readOnly = true)
    public List<CompanyResponse> getActiveCompanies() {
        log.info("[Company] 활성 원청사 목록 조회");
        return getCompanyList("Y");
    }

    /**
     * 원청사 요청 유효성 검증 (공통코드 기반)
     */
    private void validateCompanyRequest(CompanyRequest request) {
        // 원청사 유형 검증
        if (request.getCompanyType() != null &&
                !commonCodeService.isValidMinorCode("COMPANY_TYPE", request.getCompanyType())) {
            log.error("[Company] 유효하지 않은 원청사 유형: {}", request.getCompanyType());
            throw new BusinessException(ErrorCode.INVALID_COMPANY_TYPE);
        }

        // 계약상태 검증
        if (request.getContractStatus() != null &&
                !commonCodeService.isValidMinorCode("CONTRACT_STATUS", request.getContractStatus())) {
            log.error("[Company] 유효하지 않은 계약상태: {}", request.getContractStatus());
            throw new BusinessException(ErrorCode.INVALID_CONTRACT_STATUS);
        }

        // 계약일 검증: 종료일이 있는 경우 시작일보다 이후여야 함
        if (request.getContractStartDt() != null && request.getContractEndDt() != null
                && !request.getContractEndDt().isEmpty()) {
            LocalDate startDt = LocalDate.parse(request.getContractStartDt());
            LocalDate endDt = LocalDate.parse(request.getContractEndDt());
            if (endDt.isBefore(startDt)) {
                log.error("[Company] 계약 종료일이 시작일보다 이전: startDt={}, endDt={}",
                        request.getContractStartDt(), request.getContractEndDt());
                throw new BusinessException(ErrorCode.INVALID_CONTRACT_DATE);
            }
        }
    }
}
