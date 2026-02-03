package com.lgsh.credit.notice.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface NoticeMapper {
    /**
     * 공지사항 목록 조회 (SP_NOTICE_GET_LIST)
     * 
     * @param params Map containing keyword, level, page, size, oCursor, oTotalCount
     */
    void selectNoticeList(Map<String, Object> params);

    /**
     * 공지사항 상세 조회 (SP_NOTICE_GET_DETAIL)
     * 
     * @param params Map containing noticeId, oCursor
     */
    void selectNoticeDetail(Map<String, Object> params);

    /**
     * 조회수 증가 (SP_NOTICE_INCREMENT_VIEW)
     */
    void incrementViewCount(@Param("noticeId") Long noticeId);

    /**
     * 공지사항 등록 (SP_NOTICE_CREATE)
     */
    void insertNotice(Map<String, Object> params);

    /**
     * 공지사항 수정 (SP_NOTICE_UPDATE)
     */
    void updateNoticeWithId(Map<String, Object> params);

    /**
     * 공지사항 삭제 (SP_NOTICE_DELETE - 물리 삭제)
     */
    void deleteNotice(Map<String, Object> params);
}
