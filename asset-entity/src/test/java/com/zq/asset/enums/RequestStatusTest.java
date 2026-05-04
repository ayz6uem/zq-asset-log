package com.zq.asset.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("申请状态测试")
class RequestStatusTest {

    @Test
    @DisplayName("测试从代码获取枚举")
    void testFromCode() {
        assertEquals(RequestStatus.DRAFT, RequestStatus.fromCode("DRAFT"));
        assertEquals(RequestStatus.SUBMITTED, RequestStatus.fromCode("SUBMITTED"));
        assertEquals(RequestStatus.APPROVED, RequestStatus.fromCode("APPROVED"));
        assertEquals(RequestStatus.REJECTED, RequestStatus.fromCode("REJECTED"));
        assertEquals(RequestStatus.FULFILLED, RequestStatus.fromCode("FULFILLED"));
        assertEquals(RequestStatus.CANCELLED, RequestStatus.fromCode("CANCELLED"));
        assertNull(RequestStatus.fromCode("INVALID"));
    }

    @Test
    @DisplayName("测试状态流转 - 草稿状态")
    void testCanTransitionTo_Draft() {
        RequestStatus draft = RequestStatus.DRAFT;

        assertTrue(draft.canTransitionTo(RequestStatus.SUBMITTED));
        assertTrue(draft.canTransitionTo(RequestStatus.CANCELLED));
        assertFalse(draft.canTransitionTo(RequestStatus.APPROVED));
        assertFalse(draft.canTransitionTo(RequestStatus.REJECTED));
        assertFalse(draft.canTransitionTo(RequestStatus.FULFILLED));
    }

    @Test
    @DisplayName("测试状态流转 - 已提交状态")
    void testCanTransitionTo_Submitted() {
        RequestStatus submitted = RequestStatus.SUBMITTED;

        assertTrue(submitted.canTransitionTo(RequestStatus.APPROVED));
        assertTrue(submitted.canTransitionTo(RequestStatus.REJECTED));
        assertTrue(submitted.canTransitionTo(RequestStatus.CANCELLED));
        assertFalse(submitted.canTransitionTo(RequestStatus.FULFILLED));
        assertFalse(submitted.canTransitionTo(RequestStatus.DRAFT));
    }

    @Test
    @DisplayName("测试状态流转 - 已通过状态")
    void testCanTransitionTo_Approved() {
        RequestStatus approved = RequestStatus.APPROVED;

        assertTrue(approved.canTransitionTo(RequestStatus.FULFILLED));
        assertTrue(approved.canTransitionTo(RequestStatus.CANCELLED));
        assertFalse(approved.canTransitionTo(RequestStatus.DRAFT));
        assertFalse(approved.canTransitionTo(RequestStatus.SUBMITTED));
        assertFalse(approved.canTransitionTo(RequestStatus.REJECTED));
    }

    @Test
    @DisplayName("测试状态流转 - 终态不可变更")
    void testCanTransitionTo_TerminalStates() {
        assertFalse(RequestStatus.REJECTED.canTransitionTo(RequestStatus.DRAFT));
        assertFalse(RequestStatus.REJECTED.canTransitionTo(RequestStatus.APPROVED));
        assertFalse(RequestStatus.FULFILLED.canTransitionTo(RequestStatus.CANCELLED));
        assertFalse(RequestStatus.CANCELLED.canTransitionTo(RequestStatus.DRAFT));
    }

    @Test
    @DisplayName("测试状态流转完整流程")
    void testFullStatusTransition() {
        RequestStatus status = RequestStatus.DRAFT;

        assertTrue(status.canTransitionTo(RequestStatus.SUBMITTED));
        status = RequestStatus.SUBMITTED;

        assertTrue(status.canTransitionTo(RequestStatus.APPROVED));
        status = RequestStatus.APPROVED;

        assertTrue(status.canTransitionTo(RequestStatus.FULFILLED));
        status = RequestStatus.FULFILLED;

        assertFalse(status.canTransitionTo(RequestStatus.CANCELLED));
    }
}
