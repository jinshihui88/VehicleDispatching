package com.fsd.dispatch.core;

/** 灰度稳定分桶：按 key 恒定落同一侧（不用随机数）；生产路由与离线实验台共用本实现。 */
public final class GrayBuckets {

    private GrayBuckets() {
    }

    /**
     * @param bucketKey 稳定分桶键（订单 id / 订单号）；空键一律 0 号桶（保守侧 = 在位策略）
     * @return 0..99 的桶号
     */
    public static int of(String bucketKey) {
        if (bucketKey == null || bucketKey.isBlank()) {
            return 0;
        }
        return Math.floorMod(bucketKey.hashCode(), 100);
    }
}
