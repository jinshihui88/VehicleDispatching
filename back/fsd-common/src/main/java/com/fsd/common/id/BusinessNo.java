package com.fsd.common.id;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 业务单号：毫秒时间戳保证可读性，进程内单调递增序号保证唯一（避免并发下时间戳+随机数撞 uk_task_no）；
 * 序号起点随机以降低多副本碰撞概率。
 */
public final class BusinessNo {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private static final AtomicLong SEQUENCE = new AtomicLong(ThreadLocalRandom.current().nextLong(1L << 20));

    private BusinessNo() {
    }

    /** {@code prefix + 17 位毫秒时间戳 + 36 进制序号}，总长 ≤ 30，落在各表 varchar(64) 之内。 */
    public static String of(String prefix) {
        long seq = SEQUENCE.getAndIncrement() & 0x7fffffffL;
        return prefix + LocalDateTime.now().format(TIMESTAMP) + Long.toString(seq, 36);
    }
}
