package com.eightmall.modules.customdemand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.constants.CustomDemandStatus;
import com.eightmall.common.constants.MeasureAppointmentStatus;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.common.model.PageResponse;
import com.eightmall.modules.appointment.dto.MeasureAppointmentStatusUpdateRequest;
import com.eightmall.modules.customdemand.dto.AppointmentSummary;
import com.eightmall.modules.customdemand.dto.CustomDemandCreateRequest;
import com.eightmall.modules.customdemand.dto.CustomDemandFileRequest;
import com.eightmall.modules.customdemand.dto.CustomDemandFileResponse;
import com.eightmall.modules.customdemand.dto.CustomDemandProductResponse;
import com.eightmall.modules.customdemand.dto.CustomDemandResponse;
import com.eightmall.modules.customdemand.dto.CustomDemandStatusUpdateRequest;
import com.eightmall.modules.customdemand.dto.FollowRecordRequest;
import com.eightmall.modules.customdemand.entity.CustomDemandEntity;
import com.eightmall.modules.customdemand.entity.CustomDemandFileEntity;
import com.eightmall.modules.customdemand.mapper.CustomDemandFileMapper;
import com.eightmall.modules.customdemand.mapper.CustomDemandMapper;
import com.eightmall.modules.appointment.entity.MeasureAppointmentEntity;
import com.eightmall.modules.appointment.service.MeasureAppointmentService;
import com.eightmall.modules.product.entity.ProductEntity;
import com.eightmall.modules.product.mapper.ProductMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 定制需求单服务。
 */
@Service
public class CustomDemandService {

    private static final Logger log = LoggerFactory.getLogger(CustomDemandService.class);

    private final CustomDemandMapper customDemandMapper;
    private final CustomDemandFileMapper customDemandFileMapper;
    private final ProductMapper productMapper;
    private final MeasureAppointmentService measureAppointmentService;

    public CustomDemandService(
            CustomDemandMapper customDemandMapper,
            CustomDemandFileMapper customDemandFileMapper,
            ProductMapper productMapper,
            MeasureAppointmentService measureAppointmentService
    ) {
        this.customDemandMapper = customDemandMapper;
        this.customDemandFileMapper = customDemandFileMapper;
        this.productMapper = productMapper;
        this.measureAppointmentService = measureAppointmentService;
    }

    /**
     * 用户提交需求单。
     */
    @Transactional
    public CustomDemandResponse create(Long userId, CustomDemandCreateRequest request) {
        LocalDateTime now = LocalDateTime.now();

        // 业务校验：预算范围
        if (request.getBudgetMin() != null && request.getBudgetMax() != null) {
            if (request.getBudgetMin() > request.getBudgetMax()) {
                throw new BusinessException(ApiCode.BAD_REQUEST, "最低预算不能大于最高预算");
            }
        }

        // 业务校验：文件URL合法性
        if (request.getFiles() != null && !request.getFiles().isEmpty()) {
            for (CustomDemandFileRequest fileReq : request.getFiles()) {
                if (fileReq.getFileUrl() == null || fileReq.getFileUrl().isBlank()) {
                    throw new BusinessException(ApiCode.BAD_REQUEST, "文件URL不能为空");
                }
            }
        }

        // 校验商品（如果提供了productId）
        if (request.getProductId() != null) {
            ProductEntity product = productMapper.selectById(request.getProductId());
            if (product == null || product.getDeletedAt() != null) {
                throw new BusinessException(ApiCode.NOT_FOUND, "商品不存在");
            }
        }

        CustomDemandEntity entity = new CustomDemandEntity();
        entity.setDemandNo(generateDemandNo(now));
        entity.setUserId(userId);
        entity.setProductId(request.getProductId());
        entity.setStatus(CustomDemandStatus.NEW);
        entity.setDemandType(request.getDemandType());
        entity.setContactName(request.getContactName());
        entity.setContactPhone(request.getContactPhone());
        entity.setProvince(request.getProvince());
        entity.setCity(request.getCity());
        entity.setDistrict(request.getDistrict());
        entity.setCommunityName(request.getCommunityName());
        entity.setDetailAddress(request.getDetailAddress());
        entity.setPreferredMeasureDate(request.getPreferredMeasureDate());
        entity.setMeasureTimeSlot(request.getMeasureTimeSlot());
        entity.setSizeText(request.getSizeText());
        entity.setStylePreference(request.getStylePreference());
        entity.setMaterialPreference(request.getMaterialPreference());
        entity.setColorPreference(request.getColorPreference());
        entity.setBudgetMin(request.getBudgetMin());
        entity.setBudgetMax(request.getBudgetMax());
        entity.setInstallRequired(request.getInstallRequired() != null ? request.getInstallRequired() : true);
        entity.setRemark(request.getRemark());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        customDemandMapper.insert(entity);

        // 保存附件
        if (request.getFiles() != null && !request.getFiles().isEmpty()) {
            saveFiles(entity.getId(), request.getFiles(), now);
        }

        // 自动创建预约：若 preferredMeasureDate 和 measureTimeSlot 均非空
        // 预约创建后需求单仍保持 new 状态，由商家在后台按正常流程推进
        if (request.getPreferredMeasureDate() != null && request.getMeasureTimeSlot() != null 
                && !request.getMeasureTimeSlot().isBlank()) {
            measureAppointmentService.createAutoAppointment(
                    entity.getId(),
                    userId,
                    request.getPreferredMeasureDate(),
                    request.getMeasureTimeSlot(),
                    request.getContactName(),
                    request.getContactPhone(),
                    request.getProvince(),
                    request.getCity(),
                    request.getDistrict(),
                    request.getCommunityName(),
                    request.getDetailAddress()
            );
            log.info("custom demand auto appointment created, demandId={}", entity.getId());
        }

        log.info("custom demand created, userId={}, demandId={}, demandNo={}", 
                userId, entity.getId(), entity.getDemandNo());
        return toResponse(entity, true);
    }

    /**
     * 用户查询自己的需求单列表。
     */
    public PageResponse<CustomDemandResponse> listForApp(Long userId, String status, int page, int pageSize) {
        Page<CustomDemandEntity> pageObj = new Page<>(page, pageSize);
        LambdaQueryWrapper<CustomDemandEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomDemandEntity::getUserId, userId);

        if (status != null && !status.isBlank()) {
            wrapper.eq(CustomDemandEntity::getStatus, status);
        }

        wrapper.orderByDesc(CustomDemandEntity::getCreatedAt)
                .orderByDesc(CustomDemandEntity::getId);

        Page<CustomDemandEntity> resultPage = customDemandMapper.selectPage(pageObj, wrapper);
        List<CustomDemandResponse> items = resultPage.getRecords().stream()
                .map(e -> toResponse(e, false))
                .toList();

        return PageResponse.of(items, resultPage.getTotal(), page, pageSize);
    }

    /**
     * 用户查询自己的需求单详情。
     */
    public CustomDemandResponse detailForApp(Long userId, Long demandId) {
        CustomDemandEntity entity = getExistingDemandForUser(userId, demandId);
        return toResponse(entity, true);
    }

    /**
     * 后台查询需求单列表。
     */
    public PageResponse<CustomDemandResponse> listForAdmin(String status, String keyword, int page, int pageSize) {
        Page<CustomDemandEntity> pageObj = new Page<>(page, pageSize);
        LambdaQueryWrapper<CustomDemandEntity> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isBlank()) {
            wrapper.eq(CustomDemandEntity::getStatus, status);
        }

        if (keyword != null && !keyword.isBlank()) {
            String searchKeyword = "%" + keyword + "%";
            wrapper.and(w -> w
                    .like(CustomDemandEntity::getDemandNo, searchKeyword)
                    .or().like(CustomDemandEntity::getContactName, searchKeyword)
                    .or().like(CustomDemandEntity::getContactPhone, searchKeyword)
            );
        }

        wrapper.orderByDesc(CustomDemandEntity::getCreatedAt)
                .orderByDesc(CustomDemandEntity::getId);

        Page<CustomDemandEntity> resultPage = customDemandMapper.selectPage(pageObj, wrapper);
        List<CustomDemandResponse> items = resultPage.getRecords().stream()
                .map(e -> toResponse(e, false))
                .toList();

        return PageResponse.of(items, resultPage.getTotal(), page, pageSize);
    }

    /**
     * 后台查询需求单详情。
     */
    public CustomDemandResponse detailForAdmin(Long demandId) {
        CustomDemandEntity entity = getExistingDemand(demandId);
        return toResponse(entity, true);
    }

    /**
     * 后台更新需求单状态。
     */
    @Transactional
    public CustomDemandResponse updateStatus(Long demandId, CustomDemandStatusUpdateRequest request) {
        CustomDemandEntity entity = getExistingDemand(demandId);

        String targetStatus = request.getStatus();
        if (!CustomDemandStatus.isValid(targetStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "无效的状态值: " + targetStatus);
        }

        // 校验状态流转
        if (!CustomDemandStatus.canTransition(entity.getStatus(), targetStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST,
                    String.format("需求单状态无法从 %s 流转到 %s", entity.getStatus(), targetStatus));
        }

        // 关闭状态必须填写关闭原因
        if (CustomDemandStatus.CLOSED.equals(targetStatus)) {
            String closedReason = request.getClosedReason();
            if (closedReason == null || closedReason.isBlank()) {
                throw new BusinessException(ApiCode.BAD_REQUEST, "关闭需求单时必须填写关闭原因");
            }
        }

        if (CustomDemandStatus.MEASURING_SCHEDULED.equals(targetStatus)) {
            alignAppointmentBeforeDemandScheduling(entity);
        }

        entity.setStatus(targetStatus);
        entity.setUpdatedAt(LocalDateTime.now());

        // 如果是关闭状态，记录关闭原因
        if (CustomDemandStatus.CLOSED.equals(targetStatus)) {
            entity.setClosedReason(request.getClosedReason());
        }

        // 更新跟进记录
        if (request.getRemark() != null && !request.getRemark().isBlank()) {
            entity.setLatestFollowRecord(request.getRemark());
        }

        customDemandMapper.updateById(entity);

        log.info("custom demand status updated, demandId={}, demandNo={}, status={}", 
                entity.getId(), entity.getDemandNo(), targetStatus);
        return toResponse(entity, true);
    }

    /**
     * 后台添加跟进记录。
     */
    @Transactional
    public CustomDemandResponse addFollowRecord(Long demandId, FollowRecordRequest request) {
        CustomDemandEntity entity = getExistingDemand(demandId);

        entity.setLatestFollowRecord(request.getContent());
        entity.setUpdatedAt(LocalDateTime.now());
        customDemandMapper.updateById(entity);

        log.info("custom demand follow record added, demandId={}, demandNo={}", 
                entity.getId(), entity.getDemandNo());
        return toResponse(entity, true);
    }

    private void alignAppointmentBeforeDemandScheduling(CustomDemandEntity demand) {
        MeasureAppointmentEntity appointment = measureAppointmentService.findActiveAppointmentByDemandId(demand.getId());
        if (appointment == null) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "当前需求单缺少可确认的预约，无法安排量尺");
        }

        String appointmentStatus = appointment.getStatus();
        if (MeasureAppointmentStatus.PENDING.equals(appointmentStatus)) {
            MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
            request.setStatus(MeasureAppointmentStatus.CONFIRMED);
            measureAppointmentService.updateStatus(appointment.getId(), request);
            return;
        }

        if (!MeasureAppointmentStatus.CONFIRMED.equals(appointmentStatus)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "当前预约状态不支持直接安排量尺");
        }
    }

    private CustomDemandEntity getExistingDemandForUser(Long userId, Long demandId) {
        LambdaQueryWrapper<CustomDemandEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomDemandEntity::getUserId, userId)
                .eq(CustomDemandEntity::getId, demandId);
        CustomDemandEntity entity = customDemandMapper.selectOne(wrapper);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "需求单不存在");
        }
        return entity;
    }

    private CustomDemandEntity getExistingDemand(Long demandId) {
        CustomDemandEntity entity = customDemandMapper.selectById(demandId);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "需求单不存在");
        }
        return entity;
    }

    private void saveFiles(Long demandId, List<CustomDemandFileRequest> files, LocalDateTime now) {
        int sort = 0;
        for (CustomDemandFileRequest fileReq : files) {
            CustomDemandFileEntity fileEntity = new CustomDemandFileEntity();
            fileEntity.setDemandId(demandId);
            fileEntity.setFileUrl(fileReq.getFileUrl());
            fileEntity.setFileType(fileReq.getFileType() != null ? fileReq.getFileType() : "image");
            fileEntity.setSort(sort++);
            fileEntity.setCreatedAt(now);
            customDemandFileMapper.insert(fileEntity);
        }
    }

    private List<CustomDemandFileEntity> loadFiles(Long demandId) {
        LambdaQueryWrapper<CustomDemandFileEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomDemandFileEntity::getDemandId, demandId)
                .orderByAsc(CustomDemandFileEntity::getSort);
        return customDemandFileMapper.selectList(wrapper);
    }

    private CustomDemandResponse toResponse(CustomDemandEntity entity, boolean loadDetail) {
        CustomDemandResponse response = new CustomDemandResponse();
        response.setId(entity.getId());
        response.setDemandNo(entity.getDemandNo());
        response.setUserId(entity.getUserId());
        response.setProductId(entity.getProductId());
        response.setStatus(entity.getStatus());
        response.setDemandType(entity.getDemandType());
        response.setContactName(entity.getContactName());
        response.setContactPhone(entity.getContactPhone());
        response.setProvince(entity.getProvince());
        response.setCity(entity.getCity());
        response.setDistrict(entity.getDistrict());
        response.setCommunityName(entity.getCommunityName());
        response.setDetailAddress(entity.getDetailAddress());
        response.setPreferredMeasureDate(entity.getPreferredMeasureDate());
        response.setMeasureTimeSlot(entity.getMeasureTimeSlot());
        response.setSizeText(entity.getSizeText());
        response.setStylePreference(entity.getStylePreference());
        response.setMaterialPreference(entity.getMaterialPreference());
        response.setColorPreference(entity.getColorPreference());
        response.setBudgetMin(entity.getBudgetMin());
        response.setBudgetMax(entity.getBudgetMax());
        response.setInstallRequired(entity.getInstallRequired());
        response.setRemark(entity.getRemark());
        response.setLatestFollowRecord(entity.getLatestFollowRecord());
        response.setConvertedQuotationId(entity.getConvertedQuotationId());
        response.setConvertedOrderId(entity.getConvertedOrderId());
        response.setClosedReason(entity.getClosedReason());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());

        // 加载商品信息
        if (entity.getProductId() != null) {
            ProductEntity product = productMapper.selectById(entity.getProductId());
            if (product != null) {
                response.setProduct(toProductResponse(product));
            }
        }

        // 加载附件列表（详情页）
        if (loadDetail) {
            List<CustomDemandFileEntity> files = loadFiles(entity.getId());
            response.setFiles(files.stream().map(this::toFileResponse).toList());

            // 加载当前有效预约
            MeasureAppointmentEntity appointment = measureAppointmentService.findCurrentAppointmentByDemandId(entity.getId());
            if (appointment != null) {
                response.setCurrentAppointment(toAppointmentSummary(appointment));
            }
        } else {
            response.setFiles(new ArrayList<>());
        }

        return response;
    }

    private CustomDemandProductResponse toProductResponse(ProductEntity product) {
        CustomDemandProductResponse response = new CustomDemandProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setCoverImage(product.getCoverImage());
        response.setProductType(product.getProductType());
        response.setPriceDisplayMode(product.getPriceDisplayMode());
        response.setDisplayPrice(product.getDisplayPrice());
        return response;
    }

    private CustomDemandFileResponse toFileResponse(CustomDemandFileEntity file) {
        CustomDemandFileResponse response = new CustomDemandFileResponse();
        response.setId(file.getId());
        response.setFileUrl(file.getFileUrl());
        response.setFileType(file.getFileType());
        response.setSort(file.getSort());
        return response;
    }

    private AppointmentSummary toAppointmentSummary(MeasureAppointmentEntity entity) {
        AppointmentSummary summary = new AppointmentSummary();
        summary.setId(entity.getId());
        summary.setAppointmentNo(entity.getAppointmentNo());
        summary.setStatus(entity.getStatus());
        summary.setScheduledDate(entity.getScheduledDate());
        summary.setTimeSlot(entity.getTimeSlot());
        summary.setMeasureStaffName(entity.getMeasureStaffName());
        summary.setMeasureResult(entity.getMeasureResult());
        return summary;
    }

    /**
     * 生成需求单号。
     * 格式：CD + yyyyMMdd + 4位序号
     */
    private String generateDemandNo(LocalDateTime now) {
        String dateStr = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "CD" + dateStr;

        // 查询当天最大序号
        LambdaQueryWrapper<CustomDemandEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(CustomDemandEntity::getDemandNo, prefix)
                .orderByDesc(CustomDemandEntity::getDemandNo)
                .last("LIMIT 1");
        CustomDemandEntity lastDemand = customDemandMapper.selectOne(wrapper);

        int seq = 1;
        if (lastDemand != null && lastDemand.getDemandNo() != null) {
            String lastNo = lastDemand.getDemandNo();
            if (lastNo.length() > prefix.length()) {
                try {
                    seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
                } catch (NumberFormatException e) {
                    log.warn("failed to parse demand no sequence: {}", lastNo);
                }
            }
        }

        return prefix + String.format("%04d", seq);
    }
}
