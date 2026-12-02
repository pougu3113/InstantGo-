package com.enums;

/** 配送任务状态，与 delivery_task.status 一致。 */
public enum DeliveryStatus {
    /** 配送任务已生成，等待骑手抢单。 */
    WAITING,

    /** 骑手已成功接单，正在执行配送。 */
    DELIVERING,

    /** 骑手已确认送达，配送任务完成。 */
    DELIVERED;

    public String getCode() {
        return name();
    }
}
