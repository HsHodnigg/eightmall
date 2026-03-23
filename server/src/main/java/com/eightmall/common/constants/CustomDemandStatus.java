package com.eightmall.common.constants;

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

    private CustomDemandStatus() {
    }

    /**
     * 判断状态是否有效。
     */
    public static boolean isValid(String status) {
        return NEW.equals(status)
                || CONTACTED.equals(status)
                || MEASURING_SCHEDULED.equals(status)
                || MEASURING_DONE.equals(status)
                || QUOTED.equals(status)
                || CONVERTED.equals(status)
                || CLOSED.equals(status);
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
        // 已关闭为终态，不允许再流转
        if (CLOSED.equals(currentStatus)) {
            return false;
        }
        // 任何非终态都可以关闭
        if (CLOSED.equals(targetStatus)) {
            return true;
        }
        // 已转化状态只能关闭，不能转到其他状态
        if (CONVERTED.equals(currentStatus)) {
            return false;
        }
        // 正常流转顺序
        return switch (currentStatus) {
            case NEW -> CONTACTED.equals(targetStatus);
            case CONTACTED -> MEASURING_SCHEDULED.equals(targetStatus);
            case MEASURING_SCHEDULED -> MEASURING_DONE.equals(targetStatus);
            case MEASURING_DONE -> QUOTED.equals(targetStatus);
            case QUOTED -> CONVERTED.equals(targetStatus);
            default -> false;
        };
    }
}
