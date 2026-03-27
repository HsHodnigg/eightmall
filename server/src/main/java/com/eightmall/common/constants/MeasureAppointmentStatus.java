package com.eightmall.common.constants;

import java.util.List;
import java.util.Map;

/**
 * 量尺预约状态常量。
 */
public final class MeasureAppointmentStatus {

    /** 待确认 */
    public static final String PENDING = "pending";

    /** 已确认 */
    public static final String CONFIRMED = "confirmed";

    /** 已上门 */
    public static final String VISITED = "visited";

    /** 已完成 */
    public static final String COMPLETED = "completed";

    /** 已取消 */
    public static final String CANCELLED = "cancelled";

    /** 完整状态集合，作为后端状态校验的单一真相源。 */
    public static final List<String> ALL = List.of(
            PENDING,
            CONFIRMED,
            VISITED,
            COMPLETED,
            CANCELLED
    );

    /** 合法状态流转表。 */
    public static final Map<String, List<String>> TRANSITIONS = Map.of(
            PENDING, List.of(CONFIRMED, CANCELLED),
            CONFIRMED, List.of(VISITED, CANCELLED),
            VISITED, List.of(COMPLETED, CANCELLED),
            COMPLETED, List.of(CANCELLED),
            CANCELLED, List.of()
    );

    /** 时间段：上午（旧格式，兼容历史数据） */
    public static final String TIME_SLOT_MORNING = "morning";

    /** 时间段：下午（旧格式，兼容历史数据） */
    public static final String TIME_SLOT_AFTERNOON = "afternoon";

    /** 时间段：晚上（旧格式，兼容历史数据） */
    public static final String TIME_SLOT_EVENING = "evening";

    /** 旧格式时间段集合（兼容历史数据）。 */
    public static final List<String> TIME_SLOTS_LEGACY = List.of(
            TIME_SLOT_MORNING,
            TIME_SLOT_AFTERNOON,
            TIME_SLOT_EVENING
    );

    /** 新格式时间段：1小时粒度。 */
    public static final List<String> TIME_SLOTS_HOURLY = List.of(
            "09:00-10:00", "10:00-11:00", "11:00-12:00",
            "13:00-14:00", "14:00-15:00", "15:00-16:00", "16:00-17:00",
            "18:00-19:00", "19:00-20:00", "20:00-21:00"
    );

    /** 有效时间段集合（包含新旧两种格式）。 */
    public static final List<String> TIME_SLOTS;

    static {
        List<String> all = new java.util.ArrayList<>();
        all.addAll(TIME_SLOTS_LEGACY);
        all.addAll(TIME_SLOTS_HOURLY);
        TIME_SLOTS = List.copyOf(all);
    }

    private MeasureAppointmentStatus() {
    }

    /**
     * 判断状态是否有效。
     */
    public static boolean isValid(String status) {
        return ALL.contains(status);
    }

    /**
     * 判断是否可以从当前状态流转到目标状态。
     *
     * 状态流转规则：
     * - pending → [confirmed, cancelled]
     * - confirmed → [visited, cancelled]
     * - visited → [completed, cancelled]
     * - completed → [cancelled]
     * - cancelled → []（终态，不可再流转）
     */
    public static boolean canTransition(String currentStatus, String targetStatus) {
        if (currentStatus == null || targetStatus == null) {
            return false;
        }
        if (!isValid(currentStatus) || !isValid(targetStatus)) {
            return false;
        }
        return TRANSITIONS.getOrDefault(currentStatus, List.of()).contains(targetStatus);
    }

    /**
     * 获取所有状态。
     */
    public static List<String> getAllStatuses() {
        return ALL;
    }

    /**
     * 判断时间段是否有效。
     */
    public static boolean isValidTimeSlot(String timeSlot) {
        return TIME_SLOTS.contains(timeSlot);
    }
}
