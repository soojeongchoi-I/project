package com.lgsh.credit.persongrp.service;

import com.lgsh.credit.persongrp.dto.PersonGrpBatchRequest;
import com.lgsh.credit.persongrp.dto.PersonGrpRequest;
import com.lgsh.credit.persongrp.dto.PersonGrpResponse;
import com.lgsh.credit.persongrp.mapper.PersonGrpMapper;
import com.lgsh.credit.persongrp.vo.PersonGrpVO;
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
 * 관리그룹 Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonGrpService {

    private final PersonGrpMapper personGrpMapper;

    /**
     * 관리그룹 목록 조회 (페이징 지원)
     */
    @Transactional(readOnly = true)
    public List<PersonGrpResponse> getPersonGrpList(
            String personGrp,
            String personGrpNm,
            String companyId,
            String userId,
            String useYn,
            int page,
            int size) {
        log.info("[PersonGrp] 관리그룹 목록 조회 - personGrp: {}, personGrpNm: {}, companyId: {}, userId: {}, useYn: {}, page: {}, size: {}",
                personGrp, personGrpNm, companyId, userId, useYn, page, size);

        Map<String, Object> params = new HashMap<>();
        params.put("personGrp", personGrp);
        params.put("personGrpNm", personGrpNm);
        params.put("companyId", companyId);
        params.put("userId", userId);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        personGrpMapper.selectPersonGrpList(params);

        @SuppressWarnings("unchecked")
        List<PersonGrpVO> voList = (List<PersonGrpVO>) params.get("result");

        log.info("[PersonGrp] 조회 결과 건수: {}", voList != null ? voList.size() : "null");

        if (voList == null) {
            return new ArrayList<>();
        }

        return voList.stream()
                .map(PersonGrpResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 관리그룹 단건 조회
     */
    @Transactional(readOnly = true)
    public PersonGrpResponse getPersonGrp(String personGrp, String userId) {
        log.info("[PersonGrp] 관리그룹 단건 조회 - personGrp: {}, userId: {}", personGrp, userId);

        PersonGrpVO vo = personGrpMapper.selectPersonGrp(personGrp, userId);

        if (vo == null) {
            throw new BusinessException(ErrorCode.PERSON_GRP_NOT_FOUND);
        }

        return PersonGrpResponse.from(vo);
    }

    /**
     * 관리그룹 등록
     */
    @Transactional
    public void createPersonGrp(PersonGrpRequest request, String regUserId) {
        log.info("[PersonGrp] 관리그룹 등록 - personGrp: {}", request.getPersonGrp());

        Map<String, Object> params = new HashMap<>();
        params.put("personGrp", request.getPersonGrp());
        params.put("userId", request.getUserId());
        params.put("companyId", request.getCompanyId());
        params.put("personGrpNm", request.getPersonGrpNm());
        params.put("personNmEng", request.getPersonNmEng());
        params.put("regUserId", regUserId);

        personGrpMapper.insertPersonGrp(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.PERSON_GRP_INSERT_FAILED);
        } else if (result == -1) {
            throw new BusinessException(ErrorCode.DUPLICATE_PERSON_GRP);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.PERSON_GRP_INSERT_FAILED);
        }

        log.info("[PersonGrp] 관리그룹 등록 성공 - personGrp: {}", request.getPersonGrp());
    }

    /**
     * 관리그룹 수정
     */
    @Transactional
    public void updatePersonGrp(String personGrp, String userId, PersonGrpRequest request, String updUserId) {
        log.info("[PersonGrp] 관리그룹 수정 - personGrp: {}", personGrp);

        Map<String, Object> params = new HashMap<>();
        params.put("personGrp", personGrp);
        params.put("userId", userId);
        params.put("personGrpNm", request.getPersonGrpNm());
        params.put("personNmEng", request.getPersonNmEng());
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("updUserId", updUserId);

        personGrpMapper.updatePersonGrp(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.PERSON_GRP_UPDATE_FAILED);
        } else if (result == -2) {
            throw new BusinessException(ErrorCode.PERSON_GRP_NOT_FOUND);
        } else if (result != 1) {
            throw new BusinessException(ErrorCode.PERSON_GRP_UPDATE_FAILED);
        }

        log.info("[PersonGrp] 관리그룹 수정 성공 - personGrp: {}", personGrp);
    }

    /**
     * 관리그룹 삭제
     * - 참조 데이터 없음: 물리 삭제 (result=1)
     * - 참조 데이터 있음: 논리 삭제 (result=2)
     * @return 삭제 유형 (1: 물리삭제, 2: 논리삭제)
     */
    @Transactional
    public int deletePersonGrp(String personGrp, String userId, String updUserId) {
        log.info("[PersonGrp] 관리그룹 삭제 - personGrp: {}, userId: {}", personGrp, userId);

        Map<String, Object> params = new HashMap<>();
        params.put("personGrp", personGrp);
        params.put("userId", userId);
        params.put("updUserId", updUserId);

        personGrpMapper.deletePersonGrp(params);

        Integer result = (Integer) params.get("result");

        if (result == null) {
            throw new BusinessException(ErrorCode.PERSON_GRP_DELETE_FAILED);
        } else if (result == -2) {
            throw new BusinessException(ErrorCode.PERSON_GRP_NOT_FOUND);
        } else if (result != 1 && result != 2) {
            throw new BusinessException(ErrorCode.PERSON_GRP_DELETE_FAILED);
        }

        String deleteType = (result == 1) ? "물리삭제" : "논리삭제";
        log.info("[PersonGrp] 관리그룹 {} 성공 - personGrp: {}, userId: {}", deleteType, personGrp, userId);

        return result;
    }

    /**
     * 관리그룹 배치 등록
     */
    @Transactional
    public Map<String, Object> batchCreatePersonGrp(PersonGrpBatchRequest request, String regUserId) {
        log.info("[PersonGrp] 관리그룹 배치 등록 - 건수: {}", request.getItems().size());

        // XML 생성
        StringBuilder xml = new StringBuilder("<items>");
        for (PersonGrpRequest item : request.getItems()) {
            xml.append("<item>")
                    .append("<personGrp>").append(escapeXml(item.getPersonGrp())).append("</personGrp>")
                    .append("<userId>").append(escapeXml(item.getUserId())).append("</userId>")
                    .append("<companyId>").append(escapeXml(item.getCompanyId())).append("</companyId>")
                    .append("<personGrpNm>").append(escapeXml(item.getPersonGrpNm())).append("</personGrpNm>")
                    .append("<personNmEng>").append(escapeXml(item.getPersonNmEng())).append("</personNmEng>")
                    .append("<regUserId>").append(escapeXml(regUserId)).append("</regUserId>")
                    .append("</item>");
        }
        xml.append("</items>");

        Map<String, Object> params = new HashMap<>();
        params.put("dataXml", xml.toString());

        personGrpMapper.batchInsertPersonGrp(params);

        Integer successCnt = (Integer) params.get("successCnt");
        Integer failCnt = (Integer) params.get("failCnt");

        log.info("[PersonGrp] 관리그룹 배치 등록 완료 - 성공: {}, 실패: {}", successCnt, failCnt);

        return Map.of(
                "totalCount", request.getItems().size(),
                "successCount", successCnt != null ? successCnt : 0,
                "failCount", failCnt != null ? failCnt : 0
        );
    }

    /**
     * XML 특수문자 이스케이프 처리
     */
    private String escapeXml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
