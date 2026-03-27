package com.eightmall.modules.appointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.constants.CustomDemandStatus;
import com.eightmall.common.constants.MeasureAppointmentStatus;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.common.model.PageResponse;
import com.eightmall.modules.appointment.dto.AppMeasureAppointmentUpdateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentCreateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentResponse;
import com.eightmall.modules.appointment.dto.MeasureAppointmentStatusUpdateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentUpdateRequest;
import com.eightmall.modules.appointment.entity.MeasureAppointmentEntity;
import com.eightmall.modules.appointment.mapper.MeasureAppointmentMapper;
import com.eightmall.modules.customdemand.entity.CustomDemandEntity;
import com.eightmall.modules.customdemand.mapper.CustomDemandMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * 量尺预约服务。
 */
@Service
public class MeasureAppointmentService {

    private static final Logger log = LoggerFactory.getLogger(MeasureAppointmentService.class);
    private static final int APPOINTMENT_NO_RETRY_LIMIT = 5;

    private final MeasureAppointmentMapper measureAppointmentMapper;
    private final CustomDemandMapper customDemandMapper;

    public MeasureAppointmentService(
            MeasureAppointmentMapper measureAppointmentMapper,
            CustomDemandMapper customDemandMapper
    ) {
        this.measureAppointmentMapper = measureAppointmentMapper;
        this.customDemandMapper = customDemandMapper;
    }

    /**
     * 用户创建预约。
     */
    @Transactional
    public MeasureAppointmentResponse createForApp(MeasureAppointmentCreateRequest request, Long userId) {
        CustomDemandEntity demand = getExistingDemand(request.getDemandId());
        if (!userId.equals(demand.getUserId())) {
            throw new BusinessException(ApiCode.NOT_FOUND, "需求单不存在");
        }
        return createInternal(request, demand, userId);
    }

    /**
     * 后台创建预约。
     */
    @Transactional
    public MeasureAppointmentResponse createForAdmin(MeasureAppointmentCreateRequest request) {
        CustomDemandEntity demand = getExistingDemand(request.getDemandId());
        Long userId = demand.getUserId();
        if (userId == null) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "需求单缺少用户归属");
        }
        return createInternal(request, demand, userId);
    }

    private MeasureAppointmentResponse createInternal(
            MeasureAppointmentCreateRequest request,
            CustomDemandEntity demand,
            Long userId
    ) {
        LocalDateTime now = LocalDateTime.now();

        validateCreateRequest(request);
        validateDemandBeforeAppointmentCreate(demand);

        MeasureAppointmentEntity entity = new MeasureAppointmentEntity();
        entity.setDemandId(request.getDemandId());
        entity.setUserId(userId);
        entity.setStatus(MeasureAppointmentStatus.PENDING);
        entity.setContactName(request.getContactName());
        entity.setContactPhone(request.getContactPhone());
        entity.setProvince(request.getProvince());
        entity.setCity(request.getCity());
        entity.setDistrict(request.getDistrict());
        entity.setCommunityName(request.getCommunityName());
        entity.setDetailAddress(request.getDetailAddress());
        entity.setScheduledDate(request.getScheduledDate());
        entity.setTimeSlot(request.getTimeSlot());
        entity.setCustomerRemark(request.getCustomerRemark());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        insertAppointmentWithRetry(entity, now);

        log.info("measure appointment created, userId={}, appointmentId={}, appointmentNo={}",
                userId, entity.getId(), entity.getAppointmentNo());
        return toResponse(entity);
    }

    /**
     * 用户查询自己的预约列表。
     */
    public PageResponse<MeasureAppointmentResponse> listForApp(Long userId, String status, int page, int pageSize) {
        Page<MeasureAppointmentEntity> pageObj = new Page<>(page, pageSize);
        LambdaQueryWrapper<MeasureAppointmentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeasureAppointmentEntity::getUserId, userId);

        if (status != null && !status.isBlank()) {
            wrapper.eq(MeasureAppointmentEntity::getStatus, status);
        }

        wrapper.orderByDesc(MeasureAppointmentEntity::getCreatedAt)
                .orderByDesc(MeasureAppointmentEntity::getId);

        Page<MeasureAppointmentEntity> resultPage = measureAppointmentMapper.selectPage(pageObj, wrapper);
        List<MeasureAppointmentResponse> items = resultPage.getRecords().stream()
                .map(this::toResponse)
                .toList();

        return PageResponse.of(items, resultPage.getTotal(), page, pageSize);
    }

    /**
     * 后台查询预约列表。
     */
    public PageResponse<MeasureAppointmentResponse> listForAdmin(String status, Long demandId, String keyword, int page, int pageSize) {
        Page<MeasureAppointmentEntity> pageObj = new Page<>(page, pageSize);
        LambdaQueryWrapper<MeasureAppointmentEntity> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isBlank()) {
            wrapper.eq(MeasureAppointmentEntity::getStatus, status);
        }

        if (demandId != null) {
            wrapper.eq(MeasureAppointmentEntity::getDemandId, demandId);
        }

        if (keyword != null && !keyword.isBlank()) {
            String searchKeyword = "%" + keyword + "%";
            wrapper.and(w -> w
                    .like(MeasureAppointmentEntity::getAppointmentNo, searchKeyword)
                    .or().like(MeasureAppointmentEntity::getContactName, searchKeyword)
                    .or().like(MeasureAppointmentEntity::getContactPhone, searchKeyword)
            );
        }

        wrapper.orderByDesc(MeasureAppointmentEntity::getCreatedAt)
                .orderByDesc(MeasureAppointmentEntity::getId);

        Page<MeasureAppointmentEntity> resultPage = measureAppointmentMapper.selectPage(pageObj, wrapper);
        List<MeasureAppointmentResponse> items = resultPage.getRecords().stream()
                .map(this::toResponse)
                .toList();

        return PageResponse.of(items, resultPage.getTotal(), page, pageSize);
    }

    /**
     * 查询预约详情。
     */
    public MeasureAppointmentResponse getDetail(Long id) {
        MeasureAppointmentEntity entity = getExistingAppointment(id);
        return toResponse(entity);
    }

    /**
     * 查询用户自己的预约详情。
     */
    public MeasureAppointmentResponse getDetailForUser(Long userId, Long id) {
        MeasureAppointmentEntity entity = getExistingAppointmentForUser(userId, id);
        return toResponse(entity);
    }

    /**
     * 用户端修改自己的预约。
     * 仅允许修改自己的预约，且状态必须为 pending 或 confirmed。
     * 可修改字段：scheduledDate、timeSlot、customerRemark
     */
    @Transactional
    public MeasureAppointmentResponse updateForApp(Long userId, Long id, AppMeasureAppointmentUpdateRequest request) {
        MeasureAppointmentEntity entity = getExistingAppointmentForUser(userId, id);

        // 校验状态：仅允许修改 pending 或 confirmed 状态的预约
        String currentStatus = entity.getStatus();
        if (!MeasureAppointmentStatus.PENDING.equals(currentStatus) 
                && !MeasureAppointmentStatus.CONFIRMED.equals(currentStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, 
                    "当前预约状态不允许修改");
        }

        // 校验日期
        if (request.getScheduledDate() != null && request.getScheduledDate().isBefore(LocalDate.now())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "预约日期不能早于今天");
        }

        // 校验时间段合法性
        if (request.getTimeSlot() != null && !MeasureAppointmentStatus.isValidTimeSlot(request.getTimeSlot())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "无效的时间段: " + request.getTimeSlot());
        }

        // PATCH更新：只更新非空字段
        if (request.getScheduledDate() != null) {
            entity.setScheduledDate(request.getScheduledDate());
        }
        if (request.getTimeSlot() != null) {
            entity.setTimeSlot(request.getTimeSlot());
        }
        if (request.getCustomerRemark() != null) {
            entity.setCustomerRemark(request.getCustomerRemark());
        }

        entity.setUpdatedAt(LocalDateTime.now());
        measureAppointmentMapper.updateById(entity);

        log.info("measure appointment updated by user, userId={}, appointmentId={}",
                userId, entity.getId());
        return toResponse(entity);
    }

    /**
     * 更新预约信息（PATCH语义）。
     */
    @Transactional
    public MeasureAppointmentResponse update(Long id, MeasureAppointmentUpdateRequest request) {
        MeasureAppointmentEntity entity = getExistingAppointment(id);

        if (request.getScheduledDate() != null && request.getScheduledDate().isBefore(LocalDate.now())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "预约日期不能早于今天");
        }

        // 校验时间段合法性
        if (request.getTimeSlot() != null && !MeasureAppointmentStatus.isValidTimeSlot(request.getTimeSlot())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "无效的时间段: " + request.getTimeSlot());
        }

        // PATCH更新：只更新非空字段
        if (request.getContactName() != null) {
            entity.setContactName(request.getContactName());
        }
        if (request.getContactPhone() != null) {
            entity.setContactPhone(request.getContactPhone());
        }
        if (request.getProvince() != null) {
            entity.setProvince(request.getProvince());
        }
        if (request.getCity() != null) {
            entity.setCity(request.getCity());
        }
        if (request.getDistrict() != null) {
            entity.setDistrict(request.getDistrict());
        }
        if (request.getCommunityName() != null) {
            entity.setCommunityName(request.getCommunityName());
        }
        if (request.getDetailAddress() != null) {
            entity.setDetailAddress(request.getDetailAddress());
        }
        if (request.getScheduledDate() != null) {
            entity.setScheduledDate(request.getScheduledDate());
        }
        if (request.getTimeSlot() != null) {
            entity.setTimeSlot(request.getTimeSlot());
        }
        if (request.getCustomerRemark() != null) {
            entity.setCustomerRemark(request.getCustomerRemark());
        }
        if (request.getMeasureStaffName() != null) {
            entity.setMeasureStaffName(request.getMeasureStaffName());
        }
        if (request.getMerchantRemark() != null) {
            entity.setMerchantRemark(request.getMerchantRemark());
        }

        entity.setUpdatedAt(LocalDateTime.now());
        measureAppointmentMapper.updateById(entity);

        log.info("measure appointment updated, appointmentId={}, appointmentNo={}",
                entity.getId(), entity.getAppointmentNo());
        return toResponse(entity);
    }

    /**
     * 更新预约状态。
     */
    @Transactional
    public MeasureAppointmentResponse updateStatus(Long id, MeasureAppointmentStatusUpdateRequest request) {
        MeasureAppointmentEntity entity = getExistingAppointment(id);
        LocalDateTime now = LocalDateTime.now();
        String currentStatus = entity.getStatus();

        String targetStatus = request.getStatus();
        if (!MeasureAppointmentStatus.isValid(targetStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "无效的状态值: " + targetStatus);
        }

        // 校验状态流转
        if (!MeasureAppointmentStatus.canTransition(currentStatus, targetStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST,
                    String.format("预约状态无法从 %s 流转到 %s", currentStatus, targetStatus));
        }

        if (MeasureAppointmentStatus.COMPLETED.equals(targetStatus)) {
            if (request.getMeasureStaffName() == null || request.getMeasureStaffName().isBlank()) {
                throw new BusinessException(ApiCode.BAD_REQUEST, "完成量尺时必须填写量尺人员");
            }
            if (request.getMeasureResult() == null || request.getMeasureResult().isBlank()) {
                throw new BusinessException(ApiCode.BAD_REQUEST, "完成量尺时必须填写量尺结果");
            }
        }

        entity.setStatus(targetStatus);
        entity.setUpdatedAt(now);

        // 根据目标状态设置相应的时间戳和字段
        if (MeasureAppointmentStatus.CONFIRMED.equals(targetStatus)) {
            entity.setConfirmedAt(now);
        }

        if (MeasureAppointmentStatus.COMPLETED.equals(targetStatus)) {
            entity.setCompletedAt(now);
            // 完成时保存量尺结果
            entity.setMeasureStaffName(request.getMeasureStaffName().trim());
            entity.setMeasureResult(request.getMeasureResult().trim());
            if (request.getMerchantRemark() != null) {
                entity.setMerchantRemark(request.getMerchantRemark());
            }
        }

        if (MeasureAppointmentStatus.CANCELLED.equals(targetStatus)) {
            entity.setCancelledAt(now);
            if (request.getMerchantRemark() != null) {
                entity.setMerchantRemark(request.getMerchantRemark());
            }
        }

        // 非终态也可以更新商家备注
        if (!MeasureAppointmentStatus.COMPLETED.equals(targetStatus)
                && !MeasureAppointmentStatus.CANCELLED.equals(targetStatus)
                && request.getMerchantRemark() != null) {
            entity.setMerchantRemark(request.getMerchantRemark());
        }

        measureAppointmentMapper.updateById(entity);
        syncDemandStatusOnAppointmentStatusChange(entity.getDemandId(), currentStatus, targetStatus, now);

        log.info("measure appointment status updated, appointmentId={}, appointmentNo={}, status={}",
                entity.getId(), entity.getAppointmentNo(), targetStatus);
        return toResponse(entity);
    }

    private MeasureAppointmentEntity getExistingAppointmentForUser(Long userId, Long id) {
        LambdaQueryWrapper<MeasureAppointmentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeasureAppointmentEntity::getUserId, userId)
                .eq(MeasureAppointmentEntity::getId, id);
        MeasureAppointmentEntity entity = measureAppointmentMapper.selectOne(wrapper);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "预约不存在");
        }
        return entity;
    }

    private MeasureAppointmentEntity getExistingAppointment(Long id) {
        MeasureAppointmentEntity entity = measureAppointmentMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "预约不存在");
        }
        return entity;
    }

    private CustomDemandEntity getExistingDemand(Long demandId) {
        CustomDemandEntity demand = customDemandMapper.selectById(demandId);
        if (demand == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "需求单不存在");
        }
        return demand;
    }

    private void validateCreateRequest(MeasureAppointmentCreateRequest request) {
        if (!MeasureAppointmentStatus.isValidTimeSlot(request.getTimeSlot())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "无效的时间段: " + request.getTimeSlot());
        }
        if (request.getScheduledDate().isBefore(LocalDate.now())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "预约日期不能早于今天");
        }
    }

    private void validateDemandBeforeAppointmentCreate(CustomDemandEntity demand) {
        String demandStatus = demand.getStatus();
        if (demandStatus == null || demandStatus.isBlank()) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "需求单状态缺失，暂时无法创建预约");
        }
        if (CustomDemandStatus.CLOSED.equals(demandStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "已关闭的需求单不能创建预约");
        }
        if (CustomDemandStatus.CONVERTED.equals(demandStatus) || CustomDemandStatus.QUOTED.equals(demandStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "当前需求单状态不允许创建预约");
        }
        if (CustomDemandStatus.MEASURING_DONE.equals(demandStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "量尺已完成的需求单不能重复创建预约");
        }

        // 唯一性约束：同一 demandId 下，状态为 pending/confirmed/visited 的预约最多只能存在一条
        checkActiveAppointmentExists(demand.getId());
    }

    /**
     * 检查同一需求单下是否已存在有效预约。
     * 有效预约状态：pending, confirmed, visited
     */
    private void checkActiveAppointmentExists(Long demandId) {
        MeasureAppointmentEntity existing = findActiveAppointmentByDemandId(demandId);
        if (existing != null) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "该需求单已有进行中的预约");
        }
    }

    /**
     * 根据需求单ID查找当前有效预约（状态为 pending/confirmed/visited）。
     * @return 当前有效预约，若不存在则返回 null
     */
    public MeasureAppointmentEntity findActiveAppointmentByDemandId(Long demandId) {
        if (demandId == null) {
            return null;
        }
        List<String> activeStatuses = Arrays.asList(
                MeasureAppointmentStatus.PENDING,
                MeasureAppointmentStatus.CONFIRMED,
                MeasureAppointmentStatus.VISITED
        );
        LambdaQueryWrapper<MeasureAppointmentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeasureAppointmentEntity::getDemandId, demandId)
                .in(MeasureAppointmentEntity::getStatus, activeStatuses)
                .orderByDesc(MeasureAppointmentEntity::getCreatedAt)
                .last("LIMIT 1");
        return measureAppointmentMapper.selectOne(wrapper);
    }

    /**
     * 根据需求单ID查找当前有效预约（状态非 cancelled 的最新预约）。
     * 用于需求单详情展示。
     * @return 当前有效预约，若不存在则返回 null
     */
    public MeasureAppointmentEntity findCurrentAppointmentByDemandId(Long demandId) {
        if (demandId == null) {
            return null;
        }
        LambdaQueryWrapper<MeasureAppointmentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeasureAppointmentEntity::getDemandId, demandId)
                .ne(MeasureAppointmentEntity::getStatus, MeasureAppointmentStatus.CANCELLED)
                .orderByDesc(MeasureAppointmentEntity::getCreatedAt)
                .last("LIMIT 1");
        return measureAppointmentMapper.selectOne(wrapper);
    }

    /**
     * 自动创建预约（用于需求单创建时自动触发）。
     * 不进行需求单状态校验（因为是创建时同步调用），但会检查唯一性约束。
     * @return 创建的预约实体
     */
    public MeasureAppointmentEntity createAutoAppointment(
            Long demandId,
            Long userId,
            LocalDate scheduledDate,
            String timeSlot,
            String contactName,
            String contactPhone,
            String province,
            String city,
            String district,
            String communityName,
            String detailAddress
    ) {
        LocalDateTime now = LocalDateTime.now();

        // 检查唯一性约束
        checkActiveAppointmentExists(demandId);

        // 校验时间段
        if (!MeasureAppointmentStatus.isValidTimeSlot(timeSlot)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "无效的时间段: " + timeSlot);
        }

        MeasureAppointmentEntity entity = new MeasureAppointmentEntity();
        entity.setDemandId(demandId);
        entity.setUserId(userId);
        entity.setStatus(MeasureAppointmentStatus.PENDING);
        entity.setContactName(contactName);
        entity.setContactPhone(contactPhone);
        entity.setProvince(province);
        entity.setCity(city);
        entity.setDistrict(district);
        entity.setCommunityName(communityName);
        entity.setDetailAddress(detailAddress);
        entity.setScheduledDate(scheduledDate);
        entity.setTimeSlot(timeSlot);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        insertAppointmentWithRetry(entity, now);

        log.info("auto appointment created, demandId={}, appointmentId={}, appointmentNo={}",
                demandId, entity.getId(), entity.getAppointmentNo());
        return entity;
    }

    private void insertAppointmentWithRetry(MeasureAppointmentEntity entity, LocalDateTime now) {
        for (int attempt = 1; attempt <= APPOINTMENT_NO_RETRY_LIMIT; attempt++) {
            entity.setAppointmentNo(generateAppointmentNo(now));
            try {
                measureAppointmentMapper.insert(entity);
                return;
            } catch (DuplicateKeyException exception) {
                log.warn("measure appointment no collision, retry={}", attempt);
                if (attempt == APPOINTMENT_NO_RETRY_LIMIT) {
                    throw new BusinessException(ApiCode.INTERNAL_ERROR, "预约创建失败，请稍后重试");
                }
            }
        }
    }

    private void syncDemandStatusOnAppointmentStatusChange(
            Long demandId,
            String previousAppointmentStatus,
            String targetAppointmentStatus,
            LocalDateTime now
    ) {
        if (MeasureAppointmentStatus.CONFIRMED.equals(targetAppointmentStatus)) {
            syncDemandStatusToMeasuringScheduled(demandId, now);
            return;
        }
        if (MeasureAppointmentStatus.COMPLETED.equals(targetAppointmentStatus)) {
            syncDemandStatusToMeasuringDone(demandId, now);
            return;
        }
        if (MeasureAppointmentStatus.CANCELLED.equals(targetAppointmentStatus)) {
            syncDemandStatusOnCancelled(demandId, previousAppointmentStatus, now);
        }
    }

    private void syncDemandStatusToMeasuringScheduled(Long demandId, LocalDateTime now) {
        CustomDemandEntity demand = getExistingDemand(demandId);
        if (isDemandStatusEarlierThan(demand.getStatus(), CustomDemandStatus.MEASURING_SCHEDULED)) {
            demand.setStatus(CustomDemandStatus.MEASURING_SCHEDULED);
            demand.setUpdatedAt(now);
            customDemandMapper.updateById(demand);
        }
    }

    private void syncDemandStatusToMeasuringDone(Long demandId, LocalDateTime now) {
        CustomDemandEntity demand = getExistingDemand(demandId);
        if (isDemandStatusEarlierThan(demand.getStatus(), CustomDemandStatus.MEASURING_DONE)) {
            demand.setStatus(CustomDemandStatus.MEASURING_DONE);
            demand.setUpdatedAt(now);
            customDemandMapper.updateById(demand);
        }
    }

    private void syncDemandStatusOnCancelled(Long demandId, String previousAppointmentStatus, LocalDateTime now) {
        if (!MeasureAppointmentStatus.CONFIRMED.equals(previousAppointmentStatus)) {
            return;
        }
        if (findActiveAppointmentByDemandId(demandId) != null) {
            return;
        }

        CustomDemandEntity demand = getExistingDemand(demandId);
        if (demandStatusOrder(demand.getStatus()) >= demandStatusOrder(CustomDemandStatus.MEASURING_DONE)) {
            return;
        }
        if (!CustomDemandStatus.CONTACTED.equals(demand.getStatus())) {
            demand.setStatus(CustomDemandStatus.CONTACTED);
            demand.setUpdatedAt(now);
            customDemandMapper.updateById(demand);
        }
    }

    private boolean isDemandStatusEarlierThan(String currentStatus, String targetStatus) {
        return demandStatusOrder(currentStatus) < demandStatusOrder(targetStatus);
    }

    private int demandStatusOrder(String status) {
        return switch (status) {
            case CustomDemandStatus.NEW -> 0;
            case CustomDemandStatus.CONTACTED -> 1;
            case CustomDemandStatus.MEASURING_SCHEDULED -> 2;
            case CustomDemandStatus.MEASURING_DONE -> 3;
            case CustomDemandStatus.QUOTED -> 4;
            case CustomDemandStatus.CONVERTED -> 5;
            case CustomDemandStatus.CLOSED -> 6;
            default -> -1;
        };
    }

    private MeasureAppointmentResponse toResponse(MeasureAppointmentEntity entity) {
        MeasureAppointmentResponse response = new MeasureAppointmentResponse();
        response.setId(entity.getId());
        response.setAppointmentNo(entity.getAppointmentNo());
        response.setDemandId(entity.getDemandId());
        response.setUserId(entity.getUserId());
        response.setOrderId(entity.getOrderId());
        response.setStatus(entity.getStatus());
        response.setContactName(entity.getContactName());
        response.setContactPhone(entity.getContactPhone());
        response.setProvince(entity.getProvince());
        response.setCity(entity.getCity());
        response.setDistrict(entity.getDistrict());
        response.setCommunityName(entity.getCommunityName());
        response.setDetailAddress(entity.getDetailAddress());
        response.setScheduledDate(entity.getScheduledDate());
        response.setTimeSlot(entity.getTimeSlot());
        response.setCustomerRemark(entity.getCustomerRemark());
        response.setMeasureStaffName(entity.getMeasureStaffName());
        response.setMeasureResult(entity.getMeasureResult());
        response.setMerchantRemark(entity.getMerchantRemark());
        response.setConfirmedAt(entity.getConfirmedAt());
        response.setCompletedAt(entity.getCompletedAt());
        response.setCancelledAt(entity.getCancelledAt());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    /**
     * 生成预约单号。
     * 格式：APP + yyyyMMdd + 4位序号
     */
    private String generateAppointmentNo(LocalDateTime now) {
        String dateStr = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "APP" + dateStr;

        // 查询当天最大序号
        LambdaQueryWrapper<MeasureAppointmentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(MeasureAppointmentEntity::getAppointmentNo, prefix)
                .orderByDesc(MeasureAppointmentEntity::getAppointmentNo)
                .last("LIMIT 1");
        MeasureAppointmentEntity lastAppointment = measureAppointmentMapper.selectOne(wrapper);

        int seq = 1;
        if (lastAppointment != null && lastAppointment.getAppointmentNo() != null) {
            String lastNo = lastAppointment.getAppointmentNo();
            if (lastNo.length() > prefix.length()) {
                try {
                    seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
                } catch (NumberFormatException e) {
                    log.warn("failed to parse appointment no sequence: {}", lastNo);
                }
            }
        }

        return prefix + String.format("%04d", seq);
    }
}
