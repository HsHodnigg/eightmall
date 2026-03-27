package com.eightmall.modules.customdemand.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.constants.CustomDemandStatus;
import com.eightmall.common.constants.MeasureAppointmentStatus;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.appointment.dto.MeasureAppointmentStatusUpdateRequest;
import com.eightmall.modules.appointment.entity.MeasureAppointmentEntity;
import com.eightmall.modules.appointment.service.MeasureAppointmentService;
import com.eightmall.modules.customdemand.dto.CustomDemandCreateRequest;
import com.eightmall.modules.customdemand.dto.CustomDemandResponse;
import com.eightmall.modules.customdemand.dto.CustomDemandStatusUpdateRequest;
import com.eightmall.modules.customdemand.entity.CustomDemandEntity;
import com.eightmall.modules.customdemand.mapper.CustomDemandFileMapper;
import com.eightmall.modules.customdemand.mapper.CustomDemandMapper;
import com.eightmall.modules.product.mapper.ProductMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 需求单自动创建预约功能的单元测试。
 */
@ExtendWith(MockitoExtension.class)
class CustomDemandServiceAutoAppointmentTest {

    @Mock
    private CustomDemandMapper customDemandMapper;

    @Mock
    private CustomDemandFileMapper customDemandFileMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private MeasureAppointmentService measureAppointmentService;

    @InjectMocks
    private CustomDemandService customDemandService;

    @Test
    void createShouldKeepDemandStatusNewWhenAutoCreatingAppointment() {
        CustomDemandCreateRequest request = buildCreateRequestWithMeasureInfo();
        Long userId = 100L;

        when(customDemandMapper.insert(any(CustomDemandEntity.class))).thenAnswer(invocation -> {
            CustomDemandEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        MeasureAppointmentEntity appointment = new MeasureAppointmentEntity();
        appointment.setId(10L);
        appointment.setAppointmentNo("APP202604030001");
        appointment.setStatus(MeasureAppointmentStatus.PENDING);
        when(measureAppointmentService.createAutoAppointment(
                eq(1L), eq(userId), any(), any(), any(), any(), any(), any(), any(), any(), any()
        )).thenReturn(appointment);

        CustomDemandResponse response = customDemandService.create(userId, request);

        assertNotNull(response);
        verify(measureAppointmentService).createAutoAppointment(
                eq(1L), eq(userId),
                eq(LocalDate.now().plusDays(3)),
                eq(MeasureAppointmentStatus.TIME_SLOT_MORNING),
                any(), any(), any(), any(), any(), any(), any()
        );
        assertEquals(CustomDemandStatus.NEW, response.getStatus());
        verify(customDemandMapper, never()).updateById(any(CustomDemandEntity.class));
    }

    @Test
    void createShouldNotCreateAppointmentWhenPreferredDateMissing() {
        CustomDemandCreateRequest request = buildCreateRequestWithoutMeasureInfo();
        Long userId = 100L;

        when(customDemandMapper.insert(any(CustomDemandEntity.class))).thenAnswer(invocation -> {
            CustomDemandEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        CustomDemandResponse response = customDemandService.create(userId, request);

        assertNotNull(response);
        assertEquals(CustomDemandStatus.NEW, response.getStatus());
        verify(measureAppointmentService, never()).createAutoAppointment(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
        );
        verify(customDemandMapper, never()).updateById(any(CustomDemandEntity.class));
    }

    @Test
    void createShouldNotCreateAppointmentWhenTimeSlotMissing() {
        CustomDemandCreateRequest request = buildCreateRequestWithoutMeasureInfo();
        request.setPreferredMeasureDate(LocalDate.now().plusDays(3));
        Long userId = 100L;

        when(customDemandMapper.insert(any(CustomDemandEntity.class))).thenAnswer(invocation -> {
            CustomDemandEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        customDemandService.create(userId, request);

        verify(measureAppointmentService, never()).createAutoAppointment(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
        );
    }

    @Test
    void detailForAppShouldReturnCurrentAppointmentWhenExists() {
        Long userId = 100L;
        Long demandId = 1L;

        CustomDemandEntity demand = buildDemand(demandId, userId, CustomDemandStatus.MEASURING_SCHEDULED);
        when(customDemandMapper.selectOne(any())).thenReturn(demand);

        MeasureAppointmentEntity appointment = buildAppointment(10L, demandId, userId, MeasureAppointmentStatus.PENDING);
        when(measureAppointmentService.findCurrentAppointmentByDemandId(demandId)).thenReturn(appointment);

        CustomDemandResponse response = customDemandService.detailForApp(userId, demandId);

        assertNotNull(response);
        assertNotNull(response.getCurrentAppointment());
        assertEquals(10L, response.getCurrentAppointment().getId());
        assertEquals("APP202604030001", response.getCurrentAppointment().getAppointmentNo());
        assertEquals(MeasureAppointmentStatus.PENDING, response.getCurrentAppointment().getStatus());
    }

    @Test
    void detailForAppShouldReturnNullCurrentAppointmentWhenNotExists() {
        Long userId = 100L;
        Long demandId = 1L;

        CustomDemandEntity demand = buildDemand(demandId, userId, CustomDemandStatus.NEW);
        when(customDemandMapper.selectOne(any())).thenReturn(demand);

        when(measureAppointmentService.findCurrentAppointmentByDemandId(demandId)).thenReturn(null);

        CustomDemandResponse response = customDemandService.detailForApp(userId, demandId);

        assertNotNull(response);
        assertNull(response.getCurrentAppointment());
    }

    @Test
    void updateStatusShouldRejectMeasuringScheduledWhenNoActiveAppointment() {
        Long demandId = 1L;
        CustomDemandEntity demand = buildDemand(demandId, 100L, CustomDemandStatus.CONTACTED);
        CustomDemandStatusUpdateRequest request = new CustomDemandStatusUpdateRequest();
        request.setStatus(CustomDemandStatus.MEASURING_SCHEDULED);

        when(customDemandMapper.selectById(demandId)).thenReturn(demand);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customDemandService.updateStatus(demandId, request)
        );

        assertEquals(ApiCode.BAD_REQUEST, exception.getCode());
        verify(measureAppointmentService).findActiveAppointmentByDemandId(demandId);
        verify(customDemandMapper, never()).updateById(any(CustomDemandEntity.class));
    }

    @Test
    void updateStatusShouldConfirmPendingAppointmentWhenMovingToMeasuringScheduled() {
        Long demandId = 1L;
        CustomDemandEntity demand = buildDemand(demandId, 100L, CustomDemandStatus.CONTACTED);
        MeasureAppointmentEntity appointment = buildAppointment(10L, demandId, 100L, MeasureAppointmentStatus.PENDING);
        CustomDemandStatusUpdateRequest request = new CustomDemandStatusUpdateRequest();
        request.setStatus(CustomDemandStatus.MEASURING_SCHEDULED);

        when(customDemandMapper.selectById(demandId)).thenReturn(demand);
        when(customDemandFileMapper.selectList(any())).thenReturn(List.of());
        when(measureAppointmentService.findActiveAppointmentByDemandId(demandId)).thenReturn(appointment);
        when(measureAppointmentService.findCurrentAppointmentByDemandId(demandId)).thenReturn(appointment);

        customDemandService.updateStatus(demandId, request);

        ArgumentCaptor<MeasureAppointmentStatusUpdateRequest> appointmentRequestCaptor =
                ArgumentCaptor.forClass(MeasureAppointmentStatusUpdateRequest.class);
        ArgumentCaptor<CustomDemandEntity> demandCaptor = ArgumentCaptor.forClass(CustomDemandEntity.class);

        verify(measureAppointmentService).updateStatus(eq(10L), appointmentRequestCaptor.capture());
        verify(customDemandMapper).updateById(demandCaptor.capture());
        assertEquals(MeasureAppointmentStatus.CONFIRMED, appointmentRequestCaptor.getValue().getStatus());
        assertEquals(CustomDemandStatus.MEASURING_SCHEDULED, demandCaptor.getValue().getStatus());
    }

    @Test
    void updateStatusShouldAllowMeasuringScheduledWhenAppointmentAlreadyConfirmed() {
        Long demandId = 1L;
        CustomDemandEntity demand = buildDemand(demandId, 100L, CustomDemandStatus.CONTACTED);
        MeasureAppointmentEntity appointment = buildAppointment(10L, demandId, 100L, MeasureAppointmentStatus.CONFIRMED);
        CustomDemandStatusUpdateRequest request = new CustomDemandStatusUpdateRequest();
        request.setStatus(CustomDemandStatus.MEASURING_SCHEDULED);

        when(customDemandMapper.selectById(demandId)).thenReturn(demand);
        when(customDemandFileMapper.selectList(any())).thenReturn(List.of());
        when(measureAppointmentService.findActiveAppointmentByDemandId(demandId)).thenReturn(appointment);
        when(measureAppointmentService.findCurrentAppointmentByDemandId(demandId)).thenReturn(appointment);

        customDemandService.updateStatus(demandId, request);

        ArgumentCaptor<CustomDemandEntity> demandCaptor = ArgumentCaptor.forClass(CustomDemandEntity.class);
        verify(measureAppointmentService, never()).updateStatus(any(), any());
        verify(customDemandMapper).updateById(demandCaptor.capture());
        assertEquals(CustomDemandStatus.MEASURING_SCHEDULED, demandCaptor.getValue().getStatus());
    }

    private CustomDemandCreateRequest buildCreateRequestWithMeasureInfo() {
        CustomDemandCreateRequest request = new CustomDemandCreateRequest();
        request.setContactName("测试用户");
        request.setContactPhone("13812345678");
        request.setProvince("上海市");
        request.setCity("上海市");
        request.setDistrict("浦东新区");
        request.setCommunityName("测试小区");
        request.setDetailAddress("测试地址");
        request.setPreferredMeasureDate(LocalDate.now().plusDays(3));
        request.setMeasureTimeSlot(MeasureAppointmentStatus.TIME_SLOT_MORNING);
        return request;
    }

    private CustomDemandCreateRequest buildCreateRequestWithoutMeasureInfo() {
        CustomDemandCreateRequest request = new CustomDemandCreateRequest();
        request.setContactName("测试用户");
        request.setContactPhone("13812345678");
        return request;
    }

    private CustomDemandEntity buildDemand(Long demandId, Long userId, String status) {
        CustomDemandEntity demand = new CustomDemandEntity();
        demand.setId(demandId);
        demand.setUserId(userId);
        demand.setDemandNo("CD202604030001");
        demand.setStatus(status);
        demand.setCreatedAt(LocalDateTime.now().minusDays(1));
        demand.setUpdatedAt(LocalDateTime.now().minusDays(1));
        return demand;
    }

    private MeasureAppointmentEntity buildAppointment(Long id, Long demandId, Long userId, String status) {
        MeasureAppointmentEntity appointment = new MeasureAppointmentEntity();
        appointment.setId(id);
        appointment.setDemandId(demandId);
        appointment.setUserId(userId);
        appointment.setAppointmentNo("APP202604030001");
        appointment.setStatus(status);
        appointment.setScheduledDate(LocalDate.now().plusDays(3));
        appointment.setTimeSlot(MeasureAppointmentStatus.TIME_SLOT_MORNING);
        return appointment;
    }
}
