package com.lgsh.credit.system.menu.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * [System Menu] DTO
 */
public class MenuDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuItem {
        private String menuId;
        private String menuNm;
        private Integer menuLevel;
        private String parentMenuId;
        private String menuUrl;
        private String menuIcon;
        private String menuDesc;
        private Integer sortOrder;
        private String useYn;
        private List<MenuItem> children;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuTreeResponse {
        private List<MenuItem> menus;
        private Integer totalCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuSaveRequest {
        private String menuId;
        private String menuNm;
        private Integer menuLevel;
        private String parentMenuId;
        private String menuUrl;
        private String menuIcon;
        private String menuDesc;
        private Integer sortOrder;
        private String useYn;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuOrderItem {
        private String menuId;
        private String parentMenuId;
        private Integer sortOrder;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuOrderRequest {
        private List<MenuOrderItem> orders;
    }
}
