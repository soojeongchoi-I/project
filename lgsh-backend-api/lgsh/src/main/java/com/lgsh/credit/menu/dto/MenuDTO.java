package com.lgsh.credit.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 메뉴 관련 DTO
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
        private Integer sortOrder;
        private List<MenuItem> children;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuPermission {
        private String menuId;
        private Boolean canRead;
        private Boolean canWrite;
        private Boolean canDelete;
        private Boolean exportYn;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserMenuResponse {
        private List<MenuItem> menus;
        private List<MenuPermission> permissions;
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
    public static class MenuRequest {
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
}
