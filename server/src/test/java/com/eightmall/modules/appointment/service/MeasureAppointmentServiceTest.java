package com.eightmall.modules.appointment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.constants.CustomDemandStatus;
import com.eightmall.common.constants.MeasureAppointmentStatus;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.appointment.dto.AppMeasureAppointmentUpdateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentCreateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentResponse;
import com.eightmall.modules.appointment.dto.MeasureAppointmentStatusUpdateRequest;
import com.eightmall.modules.appointment.entity.MeasureAppointmentEntity;
import com.eightmall.modules.appointment.mapper.MeasureAppointmentMapper;
import com.eightmall.modules.customdemand.entity.CustomDemandEntity;
import com.eightmall.modules.customdemand.mapper.CustomDemandMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class MeasureAppointmentServiceTest {

    @Mock
    private MeasureAppointmentMapper measureAppointmentMapper;

    @Mock
    private CustomDemandMapper customDemandMapper;

    @InjectMocks
    private MeasureAppointmentService measureAppointmentService;

    @Test
    void createForAppShouldRejectForeignDemand() {
        MeasureAppointmentCreateRequest request = buildCreateRequest();
        CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.CONTACTED);
        when(customDemandMapper.selectById(100L)).thenReturn(demand);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> measureAppointmentService.createForApp(request, 999L)
        );

        assertEquals(ApiCode.NOT_FOUND, exception.getCode());
        verify(measureAppointmentMapper, never()).insert(any(MeasureAppointmentEntity.class));
    }

    @Test
    void createForAdminShouldKeepDemandStatusUnchangedWhenCreatingPendingAppointment() {
        MeasureAppointmentCreateRequest request = buildCreateRequest();
        CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.CONTACTED);
        when(customDemandMapper.selectById(100L)).thenReturn(demand);
        when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        ArgumentCaptor<MeasureAppointmentEntity> appointmentCaptor = ArgumentCaptor.forClass(MeasureAppointmentEntity.class);
        when(measureAppointmentMapper.insert(appointmentCaptor.capture())).thenAnswer(invocation -> {
            MeasureAppointmentEntity entity = appointmentCaptor.getValue();
            entity.setId(300L);
            return 1;
        });

        MeasureAppointmentResponse response = measureAppointmentService.createForAdmin(request);

        assertEquals(200L, appointmentCaptor.getValue().getUserId());
        verify(customDemandMapper, never()).updateById(any(CustomDemandEntity.class));
        assertEquals(300L, response.getId());
    }

    @Test
    void updateStatusShouldAdvanceDemandToMeasuringScheduledOnConfirmation() {
        MeasureAppointmentEntity appointment = buildAppointment(10L, 100L, 200L, MeasureAppointmentStatus.PENDING);
        CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.CONTACTED);
        when(measureAppointmentMapper.selectById(10L)).thenReturn(appointment);
        when(customDemandMapper.selectById(100L)).thenReturn(demand);

        MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
        request.setStatus(MeasureAppointmentStatus.CONFIRMED);

        ArgumentCaptor<MeasureAppointmentEntity> appointmentCaptor = ArgumentCaptor.forClass(MeasureAppointmentEntity.class);
        ArgumentCaptor<CustomDemandEntity> demandCaptor = ArgumentCaptor.forClass(CustomDemandEntity.class);

        measureAppointmentService.updateStatus(10L, request);

        verify(measureAppointmentMapper).updateById(appointmentCaptor.capture());
        verify(customDemandMapper).updateById(demandCaptor.capture());
        assertEquals(MeasureAppointmentStatus.CONFIRMED, appointmentCaptor.getValue().getStatus());
        assertEquals(CustomDemandStatus.MEASURING_SCHEDULED, demandCaptor.getValue().getStatus());
    }

    @Test
    void updateStatusShouldRequireMeasureResultWhenCompleting() {
        MeasureAppointmentEntity appointment = buildAppointment(10L, 100L, 200L, MeasureAppointmentStatus.VISITED);
        when(measureAppointmentMapper.selectById(10L)).thenReturn(appointment);

        MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
        request.setStatus(MeasureAppointmentStatus.COMPLETED);
        request.setMeasureStaffName("张师傅");

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> measureAppointmentService.updateStatus(10L, request)
        );

        assertEquals(ApiCode.BAD_REQUEST, exception.getCode());
        verify(measureAppointmentMapper, never()).updateById(any(MeasureAppointmentEntity.class));
    }

    @Test
    void updateStatusShouldAdvanceDemandToMeasuringDoneOnCompletion() {
        MeasureAppointmentEntity appointment = buildAppointment(10L, 100L, 200L, MeasureAppointmentStatus.VISITED);
        CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.MEASURING_SCHEDULED);
        when(measureAppointmentMapper.selectById(10L)).thenReturn(appointment);
        when(customDemandMapper.selectById(100L)).thenReturn(demand);

        ArgumentCaptor<MeasureAppointmentEntity> appointmentCaptor = ArgumentCaptor.forClass(MeasureAppointmentEntity.class);
        ArgumentCaptor<CustomDemandEntity> demandCaptor = ArgumentCaptor.forClass(CustomDemandEntity.class);

        MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
        request.setStatus(MeasureAppointmentStatus.COMPLETED);
        request.setMeasureStaffName("张师傅");
        request.setMeasureResult("门洞宽高已记录");

        measureAppointmentService.updateStatus(10L, request);

        verify(measureAppointmentMapper).updateById(appointmentCaptor.capture());
        verify(customDemandMapper).updateById(demandCaptor.capture());
        assertEquals(MeasureAppointmentStatus.COMPLETED, appointmentCaptor.getValue().getStatus());
        assertEquals("张师傅", appointmentCaptor.getValue().getMeasureStaffName());
        assertEquals(CustomDemandStatus.MEASURING_DONE, demandCaptor.getValue().getStatus());
    }

    @Test
    void updateStatusShouldFallbackDemandToContactedWhenConfirmedAppointmentCancelledWithoutReplacement() {
        MeasureAppointmentEntity appointment = buildAppointment(10L, 100L, 200L, MeasureAppointmentStatus.CONFIRMED);
        CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.MEASURING_SCHEDULED);
        when(measureAppointmentMapper.selectById(10L)).thenReturn(appointment);
        when(customDemandMapper.selectById(100L)).thenReturn(demand);
        when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
        request.setStatus(MeasureAppointmentStatus.CANCELLED);
        request.setMerchantRemark("客户改期");

        ArgumentCaptor<CustomDemandEntity> demandCaptor = ArgumentCaptor.forClass(CustomDemandEntity.class);

        measureAppointmentService.updateStatus(10L, request);

        verify(customDemandMapper).updateById(demandCaptor.capture());
        assertEquals(CustomDemandStatus.CONTACTED, demandCaptor.getValue().getStatus());
    }

    @Test
    void createForAdminShouldRetryWhenAppointmentNoCollides() {
        MeasureAppointmentCreateRequest request = buildCreateRequest();
        CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.CONTACTED);
        String datePrefix = "APP" + LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        MeasureAppointmentEntity existing = new MeasureAppointmentEntity();
        existing.setAppointmentNo(datePrefix + "0001");

        when(customDemandMapper.selectById(100L)).thenReturn(demand);
        when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null, existing);
        when(measureAppointmentMapper.insert(any(MeasureAppointmentEntity.class)))
                .thenThrow(new DuplicateKeyException("duplicate appointment no"))
                .thenAnswer(invocation -> {
                    MeasureAppointmentEntity entity = invocation.getArgument(0);
                    entity.setId(301L);
                    return 1;
                });

        MeasureAppointmentResponse response = measureAppointmentService.createForAdmin(request);

        verify(measureAppointmentMapper, times(2)).insert(any(MeasureAppointmentEntity.class));
        assertEquals(301L, response.getId());
    }

    @Test
    void createForAppShouldRejectWhenActiveAppointmentExists() {
        MeasureAppointmentCreateRequest request = buildCreateRequest();
        CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.CONTACTED);
        MeasureAppointmentEntity existingActive = buildAppointment(50L, 100L, 200L, MeasureAppointmentStatus.PENDING);

        when(customDemandMapper.selectById(100L)).thenReturn(demand);
        // 模拟查找已存在的活跃预约
        when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingActive);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> measureAppointmentService.createForApp(request, 200L)
        );

        assertEquals(ApiCode.BAD_REQUEST, exception.getCode());
        assertEquals("该需求单已有进行中的预约", exception.getMessage());
    }

    @Test
    void updateForAppShouldSucceedWhenOwnPendingAppointment() {
        Long userId = 200L;
        Long appointmentId = 10L;
        MeasureAppointmentEntity appointment = buildAppointment(appointmentId, 100L, userId, MeasureAppointmentStatus.PENDING);

        when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(appointment);

        AppMeasureAppointmentUpdateRequest request = new AppMeasureAppointmentUpdateRequest();
        request.setScheduledDate(LocalDate.now().plusDays(5));
        request.setTimeSlot(MeasureAppointmentStatus.TIME_SLOT_AFTERNOON);
        request.setCustomerRemark("改到周六下午");

        MeasureAppointmentResponse response = measureAppointmentService.updateForApp(userId, appointmentId, request);

        assertNotNull(response);
        verify(measureAppointmentMapper).updateById(any(MeasureAppointmentEntity.class));
    }

    @Test
    void updateForAppShouldRejectWhenNotOwnAppointment() {
        Long userId = 200L;
        Long appointmentId = 10L;
        // 预约属于另一个用户
        when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        AppMeasureAppointmentUpdateRequest request = new AppMeasureAppointmentUpdateRequest();
        request.setScheduledDate(LocalDate.now().plusDays(5));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> measureAppointmentService.updateForApp(userId, appointmentId, request)
        );

        assertEquals(ApiCode.NOT_FOUND, exception.getCode());
    }

    @Test
    void updateForAppShouldRejectWhenCompletedStatus() {
        Long userId = 200L;
        Long appointmentId = 10L;
        MeasureAppointmentEntity appointment = buildAppointment(appointmentId, 100L, userId, MeasureAppointmentStatus.COMPLETED);

        when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(appointment);

        AppMeasureAppointmentUpdateRequest request = new AppMeasureAppointmentUpdateRequest();
        request.setScheduledDate(LocalDate.now().plusDays(5));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> measureAppointmentService.updateForApp(userId, appointmentId, request)
        );

        assertEquals(ApiCode.BAD_REQUEST, exception.getCode());
        assertEquals("当前预约状态不允许修改", exception.getMessage());
        verify(measureAppointmentMapper, never()).updateById(any(MeasureAppointmentEntity.class));
    }

    private MeasureAppointmentCreateRequest buildCreateRequest() {
        MeasureAppointmentCreateRequest request = new MeasureAppointmentCreateRequest();
        request.setDemandId(100L);
        request.setContactName("测试用户");
        request.setContactPhone("13812345678");
        request.setScheduledDate(LocalDate.now().plusDays(1));
        request.setTimeSlot(MeasureAppointmentStatus.TIME_SLOT_MORNING);
        return request;
    }

    private CustomDemandEntity buildDemand(Long demandId, Long userId, String status) {
        CustomDemandEntity demand = new CustomDemandEntity();
        demand.setId(demandId);
        demand.setUserId(userId);
        demand.setStatus(status);
        demand.setUpdatedAt(LocalDateTime.now().minusDays(1));
        return demand;
    }

    private MeasureAppointmentEntity buildAppointment(Long id, Long demandId, Long userId, String status) {
        MeasureAppointmentEntity appointment = new MeasureAppointmentEntity();
        appointment.setId(id);
        appointment.setDemandId(demandId);
        appointment.setUserId(userId);
        appointment.setAppointmentNo("APPTEST0001");
        appointment.setStatus(status);
        return appointment;
    }
}
