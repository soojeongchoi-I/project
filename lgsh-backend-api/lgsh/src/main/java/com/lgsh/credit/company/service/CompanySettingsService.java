package com.lgsh.credit.company.service;

import com.lgsh.credit.company.dto.CompanySettingsResponse;
import com.lgsh.credit.company.dto.LicenseUpdateRequest;
import com.lgsh.credit.company.mapper.CompanySettingsMapper;
import com.lgsh.credit.company.vo.CompanySettingsVO;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 원청사 설정(라이선스) Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanySettingsService {

    private final CompanySettingsMapper companySettingsMapper;

    /**
     * 원청사 설정 목록 조회 (SP 호출)
     * @param keyword 검색어 (원청사명, 사업자번호)
     * @param companyType 원청사 유형
     * @param contractStatus 계약상태
     * @param useYn 사용여부
     * @param page 페이지 번호 (0부터)
     * @param size 페이지 크기
     * @return 원청사 설정 목록 및 전체 건수
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getSettingsList(
            String keyword,
            String companyType,
            String contractStatus,
            String useYn,
            int page,
            int size) {
        log.info("[CompanySettings] 원청사 설정 목록 조회 - keyword: {}, companyType: {}, contractStatus: {}, useYn: {}, page: {}, size: {}",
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
        companySettingsMapper.callGetSettingsList(params);

        // 결과 추출 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        @SuppressWarnings("unchecked")
        List<CompanySettingsVO> voList = (List<CompanySettingsVO>) params.get("result");
        Object totalCountObj = params.get("totalCount");
        Integer totalCount = totalCountObj != null ? ((Number) totalCountObj).intValue() : 0;

        log.info("[CompanySettings] 조회 결과 건수: {}", voList != null ? voList.size() : 0);

        // VO -> Response 변환
        List<CompanySettingsResponse> list = voList != null
                ? voList.stream().map(CompanySettingsResponse::from).collect(Collectors.toList())
                : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("content", list);
        result.put("totalCount", totalCount);
        return result;
    }

    /**
     * 원청사 라이선스 정보 조회 (SP 호출)
     * @param companyId 원청사 ID
     * @return 라이선스 정보
     */
    @Transactional(readOnly = true)
    public CompanySettingsResponse getLicense(String companyId) {
        log.info("[CompanySettings] 라이선스 정보 조회 - companyId: {}", companyId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);

        // SP 호출
        companySettingsMapper.callGetLicense(params);

        // 결과 추출 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        @SuppressWarnings("unchecked")
        List<CompanySettingsVO> voList = (List<CompanySettingsVO>) params.get("result");
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 1 || voList == null || voList.isEmpty()) {
            log.error("[CompanySettings] 라이선스 정보 조회 실패 - code: {}, msg: {}", resultCode, resultMsg);
            throw new BusinessException(ErrorCode.COMPANY_NOT_FOUND);
        }

        return CompanySettingsResponse.from(voList.get(0));
    }

    /**
     * 원청사 라이선스 정보 수정 (SP 호출)
     * @param companyId 원청사 ID
     * @param request 수정 요청 DTO (최대 사용자 수, 계약기간)
     * @param updUserId 수정자 ID
     */
    // SP 내부에서 COMMIT/ROLLBACK을 처리하므로 @Transactional 제거
    public void updateLicense(String companyId, LicenseUpdateRequest request, String updUserId) {
        log.info("[CompanySettings] 라이선스 정보 수정 - companyId: {}, maxUsers: {}, contractStartDt: {}, contractEndDt: {}",
                companyId, request.getMaxUsers(), request.getContractStartDt(), request.getContractEndDt());

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);
        params.put("maxUsers", request.getMaxUsers());
        params.put("contractStartDt", request.getContractStartDt());
        params.put("contractEndDt", request.getContractEndDt());
        params.put("updUserId", updUserId);

        // SP 호출
        companySettingsMapper.callUpdateLicense(params);

        // 결과 처리 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        log.info("[CompanySettings] SP 결과 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);

        if (resultCode == null || resultCode != 1) {
            log.error("[CompanySettings] 라이선스 수정 실패 - code: {}, msg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.COMPANY_NOT_FOUND);
            } else if (resultCode != null && resultCode == -3) {
                throw new BusinessException(ErrorCode.LICENSE_LIMIT_EXCEEDED);
            }
            throw new BusinessException(ErrorCode.LICENSE_UPDATE_FAILED);
        }

        log.info("[CompanySettings] 라이선스 수정 완료 - companyId: {}", companyId);
    }

    /**
     * 사용자 등록 전 라이선스 체크 (SP 호출)
     * 사용자 등록/회원가입 시 호출하여 라이선스 초과 여부 확인
     *
     * @param companyId 원청사 ID
     * @throws BusinessException 라이선스 초과 시 예외 발생
     */
    @Transactional(readOnly = true)
    public void checkLicense(String companyId) {
        log.info("[CompanySettings] 라이선스 체크 - companyId: {}", companyId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);

        // SP 호출
        companySettingsMapper.callCheckLicense(params);

        // 결과 처리 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");
        Object maxUsersObj = params.get("maxUsers");
        Integer maxUsers = maxUsersObj != null ? ((Number) maxUsersObj).intValue() : null;
        Object currentUsersObj = params.get("currentUsers");
        Integer currentUsers = currentUsersObj != null ? ((Number) currentUsersObj).intValue() : null;

        log.info("[CompanySettings] 라이선스 체크 결과 - code: {}, maxUsers: {}, currentUsers: {}",
                resultCode, maxUsers, currentUsers);

        if (resultCode == null || resultCode != 1) {
            if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.COMPANY_NOT_FOUND);
            } else if (resultCode != null && resultCode == -3) {
                // 라이선스 초과
                throw new BusinessException(ErrorCode.LICENSE_LIMIT_EXCEEDED,
                        String.format("최대 사용자 수(%d명)를 초과하여 등록할 수 없습니다. 현재: %d명",
                                maxUsers != null ? maxUsers : 0,
                                currentUsers != null ? currentUsers : 0));
            }
            throw new BusinessException(ErrorCode.LICENSE_CHECK_FAILED);
        }
    }

    /**
     * 라이선스 사용률 계산
     * @param maxUsers 최대 사용자 수
     * @param currentUsers 현재 사용자 수
     * @return 사용률 (%)
     */
    public double calculateUsageRate(int maxUsers, int currentUsers) {
        if (maxUsers <= 0) return 0;
        return Math.round((currentUsers * 100.0 / maxUsers) * 100.0) / 100.0;
    }
}
