package com.eightmall.common.constants;

import java.util.List;
import java.util.Map;

/**
 * 定制需求单状态常量。
 */
public final class CustomDemandStatus {

    /** 新建 */
    public static final String NEW = "new";

    /** 已联系 */
    public static final String CONTACTED = "contacted";

    /** 已安排量尺 */
    public static final String MEASURING_SCHEDULED = "measuring_scheduled";

    /** 量尺完成 */
    public static final String MEASURING_DONE = "measuring_done";

    /** 已报价 */
    public static final String QUOTED = "quoted";

    /** 已转化（成单） */
    public static final String CONVERTED = "converted";

    /** 已关闭 */
    public static final String CLOSED = "closed";

    /** 完整状态集合，作为后端状态校验的单一真相源。 */
    public static final List<String> ALL = List.of(
            NEW,
            CONTACTED,
            MEASURING_SCHEDULED,
            MEASURING_DONE,
            QUOTED,
            CONVERTED,
            CLOSED
    );

    /** 合法状态流转表。 */
    public static final Map<String, List<String>> TRANSITIONS = Map.of(
            NEW, List.of(CONTACTED, CLOSED),
            CONTACTED, List.of(MEASURING_SCHEDULED, CLOSED),
            MEASURING_SCHEDULED, List.of(MEASURING_DONE, CLOSED),
            MEASURING_DONE, List.of(QUOTED, CLOSED),
            QUOTED, List.of(CONVERTED, CLOSED),
            CONVERTED, List.of(CLOSED),
            CLOSED, List.of()
    );

    private CustomDemandStatus() {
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
     * - new → [contacted, closed]
     * - contacted → [measuring_scheduled, closed]
     * - measuring_scheduled → [measuring_done, closed]
     * - measuring_done → [quoted, closed]
     * - quoted → [converted, closed]
     * - converted → [closed]
     * - closed → []（终态，不可再流转）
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
}
