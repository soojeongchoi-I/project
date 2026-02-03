package com.lgsh.credit.notice.dto;

import lombok.*;

public class NoticeDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        private String title;
        private String content;
        private String lvl; // '1', '2', '3'
        private String pinYn; // 'Y', 'N'
        private String useYn; // 'Y', 'N'
        private String startDt; // YYYYMMDD or ISO format
        private String endDt;
        private String regUserId; // Usually injected by controller
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {
        private String title;
        private String content;
        private String lvl;
        private String pinYn;
        private String useYn;
        private String startDt;
        private String endDt;
        private String updUserId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long noticeId;
        private String title;
        private String content;
        private String lvl;
        private String pinYn;
        private String useYn;
        private String startDt;
        private String endDt;
        private Integer viewCnt;
        private String regUserId;
        private String regDt;
        private String updUserId;
        private String updDt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ListSearchRequest {
        private String keyword;
        private int page;
        private int size;

        public int getOffset() {
            return (page > 0 ? page - 1 : 0) * size;
        }
    }
}
