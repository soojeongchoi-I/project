package com.lgsh.credit.person.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.lgsh.credit.person.mapper.PersonMapper;
import com.lgsh.credit.person.dto.PersonDto;
import com.lgsh.credit.person.dto.PersonDetailResponse;
import com.lgsh.credit.person.dto.ScoreHistoryResponse;
import com.lgsh.credit.person.dto.CreditEvaluationTargetResponse;
import com.lgsh.credit.person.vo.PersonVo;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.common.response.PageResponse;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class PersonService {
    private final PersonMapper personMapper;

    @Transactional
    public ApiResponse<PersonDto> registerPerson(PersonDto dto, String userId) {
        PersonVo vo = mapDtoToVo(dto);
        vo.setRegUserId(userId);

        personMapper.registerPerson(vo);

        if ("SUCCESS".equals(vo.getOErrCode())) {
            dto.setPersonId(vo.getOPersonId());
            return ApiResponse.success(dto);
        } else {
            return ApiResponse.error(vo.getOErrCode(), vo.getOErrMsg());
        }
    }

    @Transactional
    public ApiResponse<Void> updatePerson(String personId, PersonDto dto, String userId) {
        PersonVo vo = mapDtoToVo(dto);
        vo.setPersonId(personId);
        vo.setUpdUserId(userId);

        personMapper.updatePerson(vo);

        if ("SUCCESS".equals(vo.getOErrCode())) {
            return ApiResponse.success(null);
        } else {
            return ApiResponse.error(vo.getOErrCode(), vo.getOErrMsg());
        }
    }

    @Transactional
    public ApiResponse<Void> deletePerson(String personId, String userId) {
        PersonVo vo = new PersonVo();
        vo.setPersonId(personId);
        vo.setUpdUserId(userId);

        personMapper.deletePerson(vo);

        if ("SUCCESS".equals(vo.getOErrCode())) {
            return ApiResponse.success(null);
        } else {
            return ApiResponse.error(vo.getOErrCode(), vo.getOErrMsg());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<PersonDto>> getPersonList(String companyId, String personNm) {
        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);
        params.put("personNm", personNm);
        params.put("personId", null);

        // Output params handling by MyBatis usually puts result in specific key or
        // mapping
        // But for Cursor, MyBatis might fill a List in the params if configured, or
        // return it.
        // In the xml I mapped oCursor to resultMap.
        // When calling SP with Cursor out param, usually we need to access the results
        // differently depending on config.
        // Assuming standard behavior where the list is returned or put in the map.
        // Let's modify the mapper signature to return void and check the map, OR rely
        // on basic list return.
        // Actually for Cursor, it's often easiest to handle via Map retrieval.

        personMapper.selectPersonList(params);

        String errCode = (String) params.get("oErrCode");
        String errMsg = (String) params.get("oErrMsg");

        if ("SUCCESS".equals(errCode)) {
            List<PersonDto> list = (List<PersonDto>) params.get("oCursor");
            return ApiResponse.success(list != null ? list : new ArrayList<>());
        } else {
            return ApiResponse.error(errCode, errMsg);
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<PersonDto> getPersonDetail(String personId) {
        Map<String, Object> params = new HashMap<>();
        params.put("personId", personId);

        personMapper.selectPersonList(params);

        String errCode = (String) params.get("oErrCode");

        if ("SUCCESS".equals(errCode)) {
            List<PersonDto> list = (List<PersonDto>) params.get("oCursor");
            if (list != null && !list.isEmpty()) {
                return ApiResponse.success(list.get(0));
            } else {
                return ApiResponse.error("ERR_NOT_FOUND", "Data not found");
            }
        } else {
            return ApiResponse.error(errCode, (String) params.get("oErrMsg"));
        }
    }

    // PERSON-003: 360 Detail (SP_PSN_GET_DETAIL)
    @Transactional(readOnly = true)
    public ApiResponse<PersonDetailResponse> getPersonDetail360(String personId) {
        Map<String, Object> params = new HashMap<>();
        params.put("personId", personId);

        personMapper.getPersonDetail(params);

        List<PersonDetailResponse> list = (List<PersonDetailResponse>) params.get("oCursor");
        if (list != null && !list.isEmpty()) {
            return ApiResponse.success(list.get(0));
        } else {
            return ApiResponse.error("ERR_NOT_FOUND", "Person not found");
        }
    }

    // PERSON-003: Score History
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<ScoreHistoryResponse>> getScoreHistory(String personId, int page, int size) {
        Map<String, Object> params = new HashMap<>();
        params.put("personId", personId);
        params.put("page", page);
        params.put("size", size);

        personMapper.getScoreHistory(params);

        List<ScoreHistoryResponse> list = (List<ScoreHistoryResponse>) params.get("oCursor");
        Long totalCount = (Long) params.get("oTotalCount");

        if (list == null) {
            list = new ArrayList<>();
        }
        if (totalCount == null) {
            totalCount = 0L;
        }

        return ApiResponse.success(PageResponse.of(list, totalCount, page, size));
    }

    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<CreditEvaluationTargetResponse>> getCreditEvaluationTargets(
            String companyId,
            String personNm,
            String personGrp,
            String useYn,
            int page,
            int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size > 0 ? size : 10;

        Map<String, Object> params = new HashMap<>();
        params.put("companyId", normalizeParam(companyId));
        params.put("personNm", normalizeParam(personNm));
        params.put("personGrp", normalizeParam(personGrp));
        params.put("useYn", normalizeParam(useYn));
        params.put("page", safePage + 1);
        params.put("size", safeSize);

        personMapper.selectCreditEvaluationTargetList(params);

        @SuppressWarnings("unchecked")
        List<CreditEvaluationTargetResponse> list =
                (List<CreditEvaluationTargetResponse>) params.get("oCursor");
        Number totalCount = (Number) params.get("oTotalCount");

        if (list == null) {
            list = new ArrayList<>();
        }

        return ApiResponse.success(PageResponse.of(list, totalCount, safePage, safeSize));
    }

    private PersonVo mapDtoToVo(PersonDto dto) {
        PersonVo vo = new PersonVo();
        vo.setCompanyId(dto.getCompanyId());
        vo.setPersonNo(dto.getPersonNo());
        vo.setPersonNm(dto.getPersonNm());
        vo.setPersonNmEng(dto.getPersonNmEng());
        vo.setGender(dto.getGender());
        vo.setBirthDt(dto.getBirthDt());
        vo.setMobileNo(dto.getMobileNo());
        vo.setTelNo(dto.getTelNo());
        vo.setEmail(dto.getEmail());
        vo.setAddress(dto.getAddress());
        vo.setJobCode(dto.getJobCode());
        vo.setAnnualIncome(dto.getAnnualIncome());
        vo.setPersonGrp(dto.getPersonGrp());
        vo.setMarriageYn(dto.getMarriageYn());
        vo.setChildrenCnt(dto.getChildrenCnt());
        vo.setEducationCode(dto.getEducationCode());
        vo.setHomeTypeCode(dto.getHomeTypeCode());
        vo.setCarYn(dto.getCarYn());
        vo.setAssetAmt(dto.getAssetAmt());
        vo.setDebtAmt(dto.getDebtAmt());
        vo.setCreditCardCnt(dto.getCreditCardCnt());
        vo.setNotes(dto.getNotes());
        return vo;
    }

    private String normalizeParam(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
