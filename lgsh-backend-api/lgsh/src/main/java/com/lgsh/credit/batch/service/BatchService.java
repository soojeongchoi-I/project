package com.lgsh.credit.batch.service;

import com.lgsh.credit.batch.dto.BatchHistoryResponse;
import com.lgsh.credit.batch.dto.BatchTriggerRequest;
import com.lgsh.credit.batch.dto.BatchTriggerResponse;
import com.lgsh.credit.batch.mapper.BatchMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 배치관리 서비스
 * SP 호출 방식
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchMapper batchMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 배치 실행 이력 목록 조회
     * @param batchType 배치 유형
     * @param status 상태
     * @param startDtFrom 시작일시 시작
     * @param startDtTo 시작일시 종료
     * @param page 페이지 번호 (0부터)
     * @param size 페이지 크기
     * @return 배치 이력 목록 및 총 개수
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public Map<String, Object> getBatchHistory(String batchType, String status,
                                                String startDtFrom, String startDtTo,
                                                int page, int size) {
        log.info("[Batch] 이력 목록 조회 - batchType: {}, status: {}, startDtFrom: {}, startDtTo: {}, page: {}, size: {}",
                batchType, status, startDtFrom, startDtTo, page, size);

        Map<String, Object> params = new HashMap<>();
        params.put("batchType", batchType);
        params.put("status", status);
        params.put("startDtFrom", parseDate(startDtFrom));
        params.put("startDtTo", parseDate(startDtTo));
        params.put("page", page);
        params.put("size", size);

        // SP 호출
        batchMapper.callGetBatchHistory(params);

        // 결과 추출
        List<BatchHistoryResponse> content = (List<BatchHistoryResponse>) params.get("result");
        Number totalCount = (Number) params.get("totalCount");

        Map<String, Object> result = new HashMap<>();
        result.put("content", content != null ? content : List.of());
        result.put("totalCount", totalCount != null ? totalCount.intValue() : 0);

        log.info("[Batch] 이력 목록 조회 완료 - 조회건수: {}, 총건수: {}",
                content != null ? content.size() : 0, totalCount);
        return result;
    }

    /**
     * 배치 실행 이력 상세 조회
     * @param batchSeq 배치 SEQ
     * @return 배치 이력 상세 정보
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public BatchHistoryResponse getBatchDetail(Long batchSeq) {
        log.info("[Batch] 상세 조회 - batchSeq: {}", batchSeq);

        Map<String, Object> params = new HashMap<>();
        params.put("batchSeq", batchSeq);

        // SP 호출
        batchMapper.callGetBatchDetail(params);

        // 결과 확인
        Number resultCode = (Number) params.get("resultCode");
        if (resultCode == null || resultCode.intValue() != 1) {
            log.error("[Batch] 배치 이력 없음 - batchSeq: {}", batchSeq);
            throw new BusinessException(ErrorCode.BATCH_NOT_FOUND);
        }

        List<BatchHistoryResponse> resultList = (List<BatchHistoryResponse>) params.get("result");
        if (resultList == null || resultList.isEmpty()) {
            log.error("[Batch] 배치 조회 결과 없음 - batchSeq: {}", batchSeq);
            throw new BusinessException(ErrorCode.BATCH_NOT_FOUND);
        }

        return resultList.get(0);
    }

    /**
     * 배치 수동 실행 (이력 생성)
     * @param request 실행 요청
     * @param execUserId 실행자 ID
     * @return 생성된 배치 정보
     */
    @Transactional
    public BatchTriggerResponse triggerBatch(BatchTriggerRequest request, String execUserId) {
        log.info("[Batch] 수동 실행 - batchType: {}, dataClass: {}, execUserId: {}",
                request.getBatchType(), request.getDataClass(), execUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("batchType", request.getBatchType());
        params.put("dataClass", request.getDataClass());
        params.put("execUserId", execUserId);

        // SP 호출
        batchMapper.callTriggerBatch(params);

        // 결과 확인
        Number resultCode = (Number) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");
        Number batchSeq = (Number) params.get("batchSeq");

        if (resultCode == null || resultCode.intValue() != 1) {
            log.error("[Batch] 수동 실행 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            throw new BusinessException(ErrorCode.BATCH_TRIGGER_FAILED);
        }

        log.info("[Batch] 수동 실행 성공 - batchSeq: {}", batchSeq);

        return BatchTriggerResponse.builder()
                .batchSeq(batchSeq != null ? batchSeq.longValue() : null)
                .message(resultMsg)
                .build();
    }

    /**
     * 배치 상태 업데이트 (외부 배치 프로그램에서 호출)
     * @param batchSeq 배치 SEQ
     * @param status 상태
     * @param totalCnt 총 건수
     * @param successCnt 성공 건수
     * @param failCnt 실패 건수
     * @param errorMessage 에러 메시지
     * @param updUserId 수정자 ID
     */
    @Transactional
    public void updateBatchStatus(Long batchSeq, String status, Integer totalCnt,
                                   Integer successCnt, Integer failCnt,
                                   String errorMessage, String updUserId) {
        log.info("[Batch] 상태 업데이트 - batchSeq: {}, status: {}, updUserId: {}",
                batchSeq, status, updUserId);

        Map<String, Object> params = new HashMap<>();
        params.put("batchSeq", batchSeq);
        params.put("status", status);
        params.put("totalCnt", totalCnt);
        params.put("successCnt", successCnt);
        params.put("failCnt", failCnt);
        params.put("errorMessage", errorMessage);
        params.put("updUserId", updUserId);

        // SP 호출
        batchMapper.callUpdateBatchStatus(params);

        // 결과 확인
        Number resultCode = (Number) params.get("resultCode");
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode.intValue() != 1) {
            log.error("[Batch] 상태 업데이트 실패 - resultCode: {}, resultMsg: {}", resultCode, resultMsg);
            if (resultCode != null && resultCode.intValue() == -2) {
                throw new BusinessException(ErrorCode.BATCH_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.BATCH_UPDATE_FAILED);
        }

        log.info("[Batch] 상태 업데이트 완료 - batchSeq: {}", batchSeq);
    }

    /**
     * 문자열을 LocalDate로 파싱
     */
    private java.sql.Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            LocalDate localDate = LocalDate.parse(dateStr, DATE_FORMATTER);
            return java.sql.Date.valueOf(localDate);
        } catch (Exception e) {
            log.warn("[Batch] 날짜 파싱 실패 - dateStr: {}", dateStr);
            return null;
        }
    }
}
