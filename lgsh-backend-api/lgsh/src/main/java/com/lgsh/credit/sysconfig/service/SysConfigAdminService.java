package com.lgsh.credit.sysconfig.service;

import com.lgsh.credit.sysconfig.dto.ConfigCodeCountResponse;
import com.lgsh.credit.sysconfig.dto.SysConfigRequest;
import com.lgsh.credit.sysconfig.dto.SysConfigResponse;
import com.lgsh.credit.sysconfig.mapper.SysConfigAdminMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 시스템 환경설정 관리 서비스
 * SP 호출 방식 (관리자 API용)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysConfigAdminService {

    private final SysConfigAdminMapper sysConfigAdminMapper;

    /**
     * 환경설정 목록 조회 (특정 마이너코드)
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public Map<String, Object> getConfigList(String majorCode, String minorCode,
                                              String configKey, String dataType, String useYn,
                                              int page, int size) {
        log.info("[SysConfig] 목록 조회 - majorCode: {}, minorCode: {}, page: {}, size: {}",
                majorCode, minorCode, page, size);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("configKey", configKey);
        params.put("dataType", dataType);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        // SP 호출
        sysConfigAdminMapper.callSelectConfigList(params);

        // 결과 추출
        List<SysConfigResponse> content = (List<SysConfigResponse>) params.get("result");
        int totalCount = 0;
        if (content != null && !content.isEmpty() && content.get(0).getTotalCount() != null) {
            totalCount = content.get(0).getTotalCount();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("content", content != null ? content : List.of());
        result.put("totalCount", totalCount);

        log.info("[SysConfig] 목록 조회 완료 - 조회건수: {}, 총건수: {}",
                content != null ? content.size() : 0, totalCount);
        return result;
    }

    /**
     * 환경설정 전체 목록 조회
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public Map<String, Object> getConfigAll(String majorCode, String minorCode,
                                             String configKey, String dataType, String useYn,
                                             int page, int size) {
        log.info("[SysConfig] 전체 목록 조회 - majorCode: {}, minorCode: {}, configKey: {}",
                majorCode, minorCode, configKey);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("configKey", configKey);
        params.put("dataType", dataType);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        // SP 호출
        sysConfigAdminMapper.callSelectConfigAll(params);

        // 결과 추출
        List<SysConfigResponse> content = (List<SysConfigResponse>) params.get("result");
        int totalCount = 0;
        if (content != null && !content.isEmpty() && content.get(0).getTotalCount() != null) {
            totalCount = content.get(0).getTotalCount();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("content", content != null ? content : List.of());
        result.put("totalCount", totalCount);

        return result;
    }

    /**
     * 환경설정 단건 조회
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public SysConfigResponse getConfigDetail(String majorCode, String minorCode, String configKey) {
        log.info("[SysConfig] 단건 조회 - majorCode: {}, minorCode: {}, configKey: {}",
                majorCode, minorCode, configKey);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("configKey", configKey);

        // SP 호출
        sysConfigAdminMapper.callSelectConfigDetail(params);

        List<SysConfigResponse> resultList = (List<SysConfigResponse>) params.get("result");
        if (resultList == null || resultList.isEmpty()) {
            return null;
        }

        return resultList.get(0);
    }

    /**
     * 환경설정 등록
     */
    @Transactional
    public void createConfig(SysConfigRequest request, String regUserId) {
        log.info("[SysConfig] 등록 - majorCode: {}, minorCode: {}, configKey: {}, regUserId: {}",
                request.getMajorCode(), request.getMinorCode(), request.getConfigKey(), regUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", request.getMajorCode());
        params.put("minorCode", request.getMinorCode());
        params.put("configKey", request.getConfigKey());
        params.put("configValue", request.getConfigValue());
        params.put("configDesc", request.getConfigDesc());
        params.put("dataType", request.getDataType() != null ? request.getDataType() : "STRING");
        params.put("minValue", request.getMinValue());
        params.put("maxValue", request.getMaxValue());
        params.put("validValues", request.getValidValues());
        params.put("defaultValue", request.getDefaultValue());
        params.put("editableYn", request.getEditableYn() != null ? request.getEditableYn() : "Y");
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("regUserId", regUserId);

        // SP 호출
        sysConfigAdminMapper.callInsertConfig(params);

        // 결과 확인
        Integer resultCode = (Integer) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[SysConfig] 등록 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.DUPLICATE_CONFIG);
            }
            if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.INVALID_CODE);
            }
            throw new BusinessException(ErrorCode.CONFIG_CREATE_FAILED);
        }

        log.info("[SysConfig] 등록 완료 - majorCode: {}, minorCode: {}, configKey: {}",
                request.getMajorCode(), request.getMinorCode(), request.getConfigKey());
    }

    /**
     * 환경설정 수정
     */
    @Transactional
    public void updateConfig(String majorCode, String minorCode, String configKey,
                              SysConfigRequest request, String updUserId) {
        log.info("[SysConfig] 수정 - majorCode: {}, minorCode: {}, configKey: {}, updUserId: {}",
                majorCode, minorCode, configKey, updUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("configKey", configKey);
        params.put("configValue", request.getConfigValue());
        params.put("configDesc", request.getConfigDesc());
        params.put("dataType", request.getDataType());
        params.put("minValue", request.getMinValue());
        params.put("maxValue", request.getMaxValue());
        params.put("validValues", request.getValidValues());
        params.put("defaultValue", request.getDefaultValue());
        params.put("editableYn", request.getEditableYn());
        params.put("useYn", request.getUseYn());
        params.put("updUserId", updUserId);

        // SP 호출
        sysConfigAdminMapper.callUpdateConfig(params);

        // 결과 확인
        Integer resultCode = (Integer) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || (resultCode != 0 && resultCode != 1)) {
            log.error("[SysConfig] 수정 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.CONFIG_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.CONFIG_UPDATE_FAILED);
        }

        log.info("[SysConfig] 수정 완료 - majorCode: {}, minorCode: {}, configKey: {}",
                majorCode, minorCode, configKey);
    }

    /**
     * 환경설정 삭제
     */
    @Transactional
    public void deleteConfig(String majorCode, String minorCode, String configKey, String delUserId) {
        log.info("[SysConfig] 삭제 - majorCode: {}, minorCode: {}, configKey: {}, delUserId: {}",
                majorCode, minorCode, configKey, delUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("configKey", configKey);
        params.put("delUserId", delUserId);

        // SP 호출
        sysConfigAdminMapper.callDeleteConfig(params);

        // 결과 확인
        Integer resultCode = (Integer) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[SysConfig] 삭제 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.CONFIG_NOT_FOUND);
            }
            if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.CONFIG_NOT_EDITABLE);
            }
            throw new BusinessException(ErrorCode.CONFIG_DELETE_FAILED);
        }

        log.info("[SysConfig] 삭제 완료 - majorCode: {}, minorCode: {}, configKey: {}",
                majorCode, minorCode, configKey);
    }

    /**
     * 환경설정이 있는 마이너코드 목록 조회
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<ConfigCodeCountResponse> getMinorCodesWithConfig(String majorCode) {
        log.info("[SysConfig] 마이너코드 목록 조회 - majorCode: {}", majorCode);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);

        // SP 호출
        sysConfigAdminMapper.callSelectMinorCodesWithConfig(params);

        List<ConfigCodeCountResponse> result = (List<ConfigCodeCountResponse>) params.get("result");

        log.info("[SysConfig] 마이너코드 조회 완료 - 건수: {}", result != null ? result.size() : 0);
        return result != null ? result : List.of();
    }

    /**
     * 환경설정이 있는 메이저코드 목록 조회
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<ConfigCodeCountResponse> getMajorCodesWithConfig() {
        log.info("[SysConfig] 메이저코드 목록 조회");

        Map<String, Object> params = new HashMap<>();

        // SP 호출
        sysConfigAdminMapper.callSelectMajorCodesWithConfig(params);

        List<ConfigCodeCountResponse> result = (List<ConfigCodeCountResponse>) params.get("result");

        log.info("[SysConfig] 메이저코드 조회 완료 - 건수: {}", result != null ? result.size() : 0);
        return result != null ? result : List.of();
    }
}
