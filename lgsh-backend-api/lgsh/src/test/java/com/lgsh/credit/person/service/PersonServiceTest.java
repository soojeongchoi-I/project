package com.lgsh.credit.person.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lgsh.credit.person.dto.PersonDetailResponse;
import com.lgsh.credit.person.dto.ScoreHistoryResponse;
import com.lgsh.credit.person.mapper.PersonMapper;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.common.response.PageResponse;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @InjectMocks
    private PersonService personService;

    @Mock
    private PersonMapper personMapper;

    @Test
    @DisplayName("Person Detail 360 View - Success")
    void getPersonDetail_Success() {
        // Given
        String personId = "P12345";
        List<PersonDetailResponse> mockResult = new ArrayList<>();
        PersonDetailResponse detail = new PersonDetailResponse();
        detail.setPersonNm("John Doe");
        detail.setCreditScore(850);
        mockResult.add(detail);

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("oCursor", mockResult);
            return null;
        }).when(personMapper).getPersonDetail(any(Map.class));

        // When
        ApiResponse<PersonDetailResponse> response = personService.getPersonDetail(personId);

        // Then
        assertNotNull(response);
        assertEquals("SUCCESS", response.getResult());
        assertEquals("John Doe", response.getData().getPersonNm());
        assertEquals(850, response.getData().getCreditScore());
        verify(personMapper, times(1)).getPersonDetail(any(Map.class));
    }

    @Test
    @DisplayName("Person Detail 360 View - Not Found")
    void getPersonDetail_NotFound() {
        // Given
        String personId = "P99999";

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("oCursor", new ArrayList<>()); // Empty list
            return null;
        }).when(personMapper).getPersonDetail(any(Map.class));

        // When
        ApiResponse<PersonDetailResponse> response = personService.getPersonDetail(personId);

        // Then
        assertNotNull(response);
        assertEquals("FAIL", response.getResult());
        assertEquals("ERR_NOT_FOUND", response.getErrCode());
    }

    @Test
    @DisplayName("Score History - Success with Pagination")
    void getScoreHistory_Success() {
        // Given
        String personId = "P12345";
        int page = 1;
        int size = 10;
        List<ScoreHistoryResponse> mockList = new ArrayList<>();
        mockList.add(new ScoreHistoryResponse(1L, "2025-01-01", 800, "A", 0, "Initial"));

        doAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(0);
            params.put("oCursor", mockList);
            params.put("oTotalCount", 100L);
            return null;
        }).when(personMapper).getScoreHistory(any(Map.class));

        // When
        ApiResponse<PageResponse<ScoreHistoryResponse>> response = personService.getScoreHistory(personId, page, size);

        // Then
        assertNotNull(response);
        assertEquals("SUCCESS", response.getResult());
        assertEquals(1, response.getData().getList().size());
        assertEquals(100L, response.getData().getTotalCount());
        verify(personMapper, times(1)).getScoreHistory(any(Map.class));
    }
}
