-- ============================================================
-- 모델 상태 제약조건 수정
-- 작성일: 2026-01-29
-- 설명: APPROVAL_STATUS에 학습 관련 상태 추가
-- ============================================================

-- 기존 제약조건 삭제
ALTER TABLE TB_CREDIT_MODEL DROP CONSTRAINT CK_MODEL_STATUS;

-- 새 제약조건 생성 (학습 상태 추가)
-- DRAFT: 초안 (등록 직후)
-- TRAINING: 학습 중
-- TRAINED: 학습 완료 (승인 대기)
-- APPROVED: 승인됨
-- DEPLOYED: 운영 배포됨
-- RETIRED: 폐기됨
ALTER TABLE TB_CREDIT_MODEL ADD CONSTRAINT CK_MODEL_STATUS
CHECK (APPROVAL_STATUS IN ('DRAFT', 'TRAINING', 'TRAINED', 'APPROVED', 'DEPLOYED', 'RETIRED')) ENABLE;

COMMIT;

-- 확인 쿼리
-- SELECT CONSTRAINT_NAME, SEARCH_CONDITION
-- FROM USER_CONSTRAINTS
-- WHERE TABLE_NAME = 'TB_CREDIT_MODEL' AND CONSTRAINT_NAME = 'CK_MODEL_STATUS';
