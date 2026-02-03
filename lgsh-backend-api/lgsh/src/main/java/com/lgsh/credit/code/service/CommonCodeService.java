package com.lgsh.credit.code.service;

import com.lgsh.credit.code.dto.MajorCodeRequest;
import com.lgsh.credit.code.dto.MajorCodeResponse;
import com.lgsh.credit.code.dto.MinorCodeRequest;
import com.lgsh.credit.code.dto.MinorCodeResponse;
import com.lgsh.credit.code.mapper.CommonCodeMapper;
import com.lgsh.credit.code.vo.MajorCodeVO;
import com.lgsh.credit.code.vo.MinorCodeVO;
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
 * 공통코드 Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommonCodeService {

    private final CommonCodeMapper commonCodeMapper;

    // ==================== MAJOR CODE ====================

    /**
     * 대분류 코드 목록 조회
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getMajorCodeList(
            String majorCode,
            String majorCodeNm,
            String useYn,
            int page,
            int size) {
        log.info("[CommonCode] 대분류 코드 목록 조회 - majorCode: {}, majorCodeNm: {}, useYn: {}, page: {}, size: {}",
                majorCode, majorCodeNm, useYn, page, size);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("majorCodeNm", majorCodeNm);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        commonCodeMapper.selectMajorCodeList(params);

        @SuppressWarnings("unchecked")
        List<MajorCodeVO> voList = (List<MajorCodeVO>) params.get("result");
        Integer totalCount = (Integer) params.get("totalCount");

        log.info("[CommonCode] 대분류 코드 조회 결과 건수: {}, 전체 건수: {}",
                voList != null ? voList.size() : "null", totalCount);

        List<MajorCodeResponse> list = voList != null
                ? voList.stream().map(MajorCodeResponse::from).collect(Collectors.toList())
                : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("content", list);
        result.put("totalCount", totalCount != null ? totalCount : 0);
        return result;
    }

    /**
     * 대분류 코드 단건 조회
     */
    @Transactional(readOnly = true)
    public MajorCodeResponse getMajorCode(String majorCode) {
        log.info("[CommonCode] 대분류 코드 단건 조회 - majorCode: {}", majorCode);

        MajorCodeVO vo = commonCodeMapper.selectMajorCode(majorCode);

        if (vo == null) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_NOT_FOUND);
        }

        return MajorCodeResponse.from(vo);
    }

    /**
     * 대분류 코드 등록
     */
    @Transactional
    public void createMajorCode(MajorCodeRequest request, String regUserId) {
        log.info("[CommonCode] 대분류 코드 등록 - majorCode: {}", request.getMajorCode());

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", request.getMajorCode());
        params.put("majorCodeNm", request.getMajorCodeNm());
        params.put("majorCodeDesc", request.getMajorCodeDesc());
        params.put("sysYn", request.getSysYn() != null ? request.getSysYn() : "N");
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("sortOrder", request.getSortOrder() != null ? request.getSortOrder() : 0);
        params.put("regUserId", regUserId);

        commonCodeMapper.insertMajorCode(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_INSERT_FAILED);
        } else if (result == -1) {
            throw new BusinessException(ErrorCode.DUPLICATE_MAJOR_CODE);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_INSERT_FAILED);
        }

        log.info("[CommonCode] 대분류 코드 등록 성공 - majorCode: {}", request.getMajorCode());
    }

    /**
     * 대분류 코드 수정
     */
    @Transactional
    public void updateMajorCode(String majorCode, MajorCodeRequest request, String updUserId) {
        log.info("[CommonCode] 대분류 코드 수정 - majorCode: {}", majorCode);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("majorCodeNm", request.getMajorCodeNm());
        params.put("majorCodeDesc", request.getMajorCodeDesc());
        params.put("sysYn", request.getSysYn());
        params.put("useYn", request.getUseYn());
        params.put("sortOrder", request.getSortOrder());
        params.put("updUserId", updUserId);

        commonCodeMapper.updateMajorCode(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_UPDATE_FAILED);
        } else if (result == -2) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_NOT_FOUND);
        } else if (result == -3) {
            throw new BusinessException(ErrorCode.SYSTEM_CODE_CANNOT_MODIFY);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_UPDATE_FAILED);
        }

        log.info("[CommonCode] 대분류 코드 수정 성공 - majorCode: {}", majorCode);
    }

    /**
     * 대분류 코드 삭제
     */
    @Transactional
    public void deleteMajorCode(String majorCode, String updUserId) {
        log.info("[CommonCode] 대분류 코드 삭제 - majorCode: {}", majorCode);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("updUserId", updUserId);

        commonCodeMapper.deleteMajorCode(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_DELETE_FAILED);
        } else if (result == -2) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_NOT_FOUND);
        } else if (result == -3) {
            throw new BusinessException(ErrorCode.SYSTEM_CODE_CANNOT_DELETE);
        } else if (result == -4) {
            throw new BusinessException(ErrorCode.MINOR_CODE_EXISTS);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_DELETE_FAILED);
        }

        log.info("[CommonCode] 대분류 코드 삭제 성공 - majorCode: {}", majorCode);
    }

    // ==================== MINOR CODE ====================

    /**
     * 소분류 코드 목록 조회 (대분류 코드별)
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getMinorCodeList(
            String majorCode,
            String minorCode,
            String minorCodeNm,
            String useYn,
            int page,
            int size) {
        log.info("[CommonCode] 소분류 코드 목록 조회 - majorCode: {}, minorCode: {}, minorCodeNm: {}, useYn: {}, page: {}, size: {}",
                majorCode, minorCode, minorCodeNm, useYn, page, size);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("minorCodeNm", minorCodeNm);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        commonCodeMapper.selectMinorCodeList(params);

        @SuppressWarnings("unchecked")
        List<MinorCodeVO> voList = (List<MinorCodeVO>) params.get("result");
        Integer totalCount = (Integer) params.get("totalCount");

        log.info("[CommonCode] 소분류 코드 조회 결과 건수: {}, 전체 건수: {}",
                voList != null ? voList.size() : "null", totalCount);

        List<MinorCodeResponse> list = voList != null
                ? voList.stream().map(MinorCodeResponse::from).collect(Collectors.toList())
                : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("content", list);
        result.put("totalCount", totalCount != null ? totalCount : 0);
        return result;
    }

    /**
     * 소분류 코드 단건 조회
     */
    @Transactional(readOnly = true)
    public MinorCodeResponse getMinorCode(String majorCode, String minorCode) {
        log.info("[CommonCode] 소분류 코드 단건 조회 - majorCode: {}, minorCode: {}", majorCode, minorCode);

        MinorCodeVO vo = commonCodeMapper.selectMinorCode(majorCode, minorCode);

        if (vo == null) {
            throw new BusinessException(ErrorCode.MINOR_CODE_NOT_FOUND);
        }

        return MinorCodeResponse.from(vo);
    }

    /**
     * 소분류 코드 등록
     */
    @Transactional
    public void createMinorCode(MinorCodeRequest request, String regUserId) {
        log.info("[CommonCode] 소분류 코드 등록 - majorCode: {}, minorCode: {}",
                request.getMajorCode(), request.getMinorCode());

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", request.getMajorCode());
        params.put("minorCode", request.getMinorCode());
        params.put("minorCodeNm", request.getMinorCodeNm());
        params.put("minorCodeDesc", request.getMinorCodeDesc());
        params.put("codeValue", request.getCodeValue());
        params.put("sysYn", request.getSysYn() != null ? request.getSysYn() : "N");
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("sortOrder", request.getSortOrder() != null ? request.getSortOrder() : 0);
        params.put("attr1", request.getAttr1());
        params.put("attr2", request.getAttr2());
        params.put("attr3", request.getAttr3());
        params.put("regUserId", regUserId);

        commonCodeMapper.insertMinorCode(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.MINOR_CODE_INSERT_FAILED);
        } else if (result == -1) {
            throw new BusinessException(ErrorCode.DUPLICATE_MINOR_CODE);
        } else if (result == -5) {
            throw new BusinessException(ErrorCode.MAJOR_CODE_NOT_FOUND);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.MINOR_CODE_INSERT_FAILED);
        }

        log.info("[CommonCode] 소분류 코드 등록 성공 - majorCode: {}, minorCode: {}",
                request.getMajorCode(), request.getMinorCode());
    }

    /**
     * 소분류 코드 수정
     */
    @Transactional
    public void updateMinorCode(String majorCode, String minorCode, MinorCodeRequest request, String updUserId) {
        log.info("[CommonCode] 소분류 코드 수정 - majorCode: {}, minorCode: {}", majorCode, minorCode);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("minorCodeNm", request.getMinorCodeNm());
        params.put("minorCodeDesc", request.getMinorCodeDesc());
        params.put("codeValue", request.getCodeValue());
        params.put("sysYn", request.getSysYn());
        params.put("useYn", request.getUseYn());
        params.put("sortOrder", request.getSortOrder());
        params.put("attr1", request.getAttr1());
        params.put("attr2", request.getAttr2());
        params.put("attr3", request.getAttr3());
        params.put("updUserId", updUserId);

        commonCodeMapper.updateMinorCode(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.MINOR_CODE_UPDATE_FAILED);
        } else if (result == -2) {
            throw new BusinessException(ErrorCode.MINOR_CODE_NOT_FOUND);
        } else if (result == -3) {
            throw new BusinessException(ErrorCode.SYSTEM_CODE_CANNOT_MODIFY);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.MINOR_CODE_UPDATE_FAILED);
        }

        log.info("[CommonCode] 소분류 코드 수정 성공 - majorCode: {}, minorCode: {}", majorCode, minorCode);
    }

    /**
     * 소분류 코드 삭제
     */
    @Transactional
    public void deleteMinorCode(String majorCode, String minorCode, String updUserId) {
        log.info("[CommonCode] 소분류 코드 삭제 - majorCode: {}, minorCode: {}", majorCode, minorCode);

        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("minorCode", minorCode);
        params.put("updUserId", updUserId);

        commonCodeMapper.deleteMinorCode(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.MINOR_CODE_DELETE_FAILED);
        } else if (result == -2) {
            throw new BusinessException(ErrorCode.MINOR_CODE_NOT_FOUND);
        } else if (result == -3) {
            throw new BusinessException(ErrorCode.SYSTEM_CODE_CANNOT_DELETE);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.MINOR_CODE_DELETE_FAILED);
        }

        log.info("[CommonCode] 소분류 코드 삭제 성공 - majorCode: {}, minorCode: {}", majorCode, minorCode);
    }

    // ==================== 공통 조회 (캐시/조회용) ====================

    /**
     * 공통코드 조회 (majorCode로 minorCode 목록 조회)
     * Select Box나 캐시용
     */
    @Transactional(readOnly = true)
    public List<MinorCodeResponse> getCodeListByMajorCode(String majorCode) {
        log.info("[CommonCode] 공통코드 조회 - majorCode: {}", majorCode);

        List<MinorCodeVO> voList = commonCodeMapper.selectCodeListByMajorCode(majorCode);

        return voList != null
                ? voList.stream().map(MinorCodeResponse::from).collect(Collectors.toList())
                : new ArrayList<>();
    }

    /**
     * 활성 공통코드 조회 (majorCode로 사용여부 Y인 minorCode 목록 조회)
     * 회원가입 등 공개 API용
     */
    @Transactional(readOnly = true)
    public List<MinorCodeResponse> getActiveMinorCodes(String majorCode) {
        log.info("[CommonCode] 활성 공통코드 조회 - majorCode: {}", majorCode);

        List<MinorCodeVO> voList = commonCodeMapper.selectCodeListByMajorCode(majorCode);

        return voList != null
                ? voList.stream()
                        .filter(vo -> "Y".equals(vo.getUseYn()))
                        .map(MinorCodeResponse::from)
                        .collect(Collectors.toList())
                : new ArrayList<>();
    }

    // ==================== 코드값 검증 ====================

    /**
     * 소분류 코드값 유효성 검증
     * @param majorCode 대분류 코드
     * @param minorCode 검증할 소분류 코드
     * @return 유효하면 true, 유효하지 않으면 false
     */
    @Transactional(readOnly = true)
    public boolean isValidMinorCode(String majorCode, String minorCode) {
        if (majorCode == null || minorCode == null) {
            return false;
        }

        MinorCodeVO vo = commonCodeMapper.selectMinorCode(majorCode, minorCode);
        return vo != null && "Y".equals(vo.getUseYn());
    }

    /**
     * 소분류 코드값 유효성 검증 (사용여부 무관)
     * @param majorCode 대분류 코드
     * @param minorCode 검증할 소분류 코드
     * @return 유효하면 true, 유효하지 않으면 false
     */
    @Transactional(readOnly = true)
    public boolean existsMinorCode(String majorCode, String minorCode) {
        if (majorCode == null || minorCode == null) {
            return false;
        }

        MinorCodeVO vo = commonCodeMapper.selectMinorCode(majorCode, minorCode);
        return vo != null;
    }
}
