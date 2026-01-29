package com.refund.framework.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 批量操作辅助工具
 * 优化大批量数据处理性能
 */
public class BatchOperationHelper {

    private static final Logger logger = LoggerFactory.getLogger(BatchOperationHelper.class);

    /**
     * 默认批次大小
     */
    private static final int DEFAULT_BATCH_SIZE = 500;

    /**
     * 批量处理
     * 将大批量数据分成多个小批次处理，避免内存溢出和长事务
     *
     * @param dataList 数据列表
     * @param batchSize 批次大小
     * @param consumer 处理函数
     * @param <T> 数据类型
     */
    public static <T> void processBatch(List<T> dataList, int batchSize, Consumer<List<T>> consumer) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }

        int total = dataList.size();
        int batches = (total + batchSize - 1) / batchSize;

        logger.info("开始批量处理，总数: {}, 批次大小: {}, 批次数: {}", total, batchSize, batches);

        for (int i = 0; i < batches; i++) {
            int fromIndex = i * batchSize;
            int toIndex = Math.min(fromIndex + batchSize, total);

            List<T> batch = dataList.subList(fromIndex, toIndex);

            long startTime = System.currentTimeMillis();
            try {
                consumer.accept(batch);
                long costTime = System.currentTimeMillis() - startTime;
                logger.info("批次 {}/{} 处理完成，数量: {}, 耗时: {}ms",
                    i + 1, batches, batch.size(), costTime);
            } catch (Exception e) {
                logger.error("批次 {}/{} 处理失败: {}", i + 1, batches, e.getMessage(), e);
                throw e;
            }
        }

        logger.info("批量处理全部完成，总数: {}", total);
    }

    /**
     * 批量处理（使用默认批次大小）
     */
    public static <T> void processBatch(List<T> dataList, Consumer<List<T>> consumer) {
        processBatch(dataList, DEFAULT_BATCH_SIZE, consumer);
    }

    /**
     * 批量插入（事务性）
     * 每个批次一个事务
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> void batchInsert(List<T> dataList, int batchSize, Consumer<List<T>> insertFunction) {
        processBatch(dataList, batchSize, insertFunction);
    }

    /**
     * 批量更新（事务性）
     * 每个批次一个事务
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> void batchUpdate(List<T> dataList, int batchSize, Consumer<List<T>> updateFunction) {
        processBatch(dataList, batchSize, updateFunction);
    }

    /**
     * 批量删除（事务性）
     * 每个批次一个事务
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> void batchDelete(List<T> dataList, int batchSize, Consumer<List<T>> deleteFunction) {
        processBatch(dataList, batchSize, deleteFunction);
    }

    /**
     * 分页处理
     * 适用于大量数据的分页查询和处理
     *
     * @param totalCount 总数量
     * @param pageSize 每页大小
     * @param pageProcessor 分页处理函数
     */
    public static void processByPage(int totalCount, int pageSize,
                                    java.util.function.BiConsumer<Integer, Integer> pageProcessor) {
        if (totalCount <= 0 || pageSize <= 0) {
            return;
        }

        int totalPages = (totalCount + pageSize - 1) / pageSize;

        logger.info("开始分页处理，总数: {}, 每页大小: {}, 总页数: {}", totalCount, pageSize, totalPages);

        for (int pageNum = 1; pageNum <= totalPages; pageNum++) {
            int offset = (pageNum - 1) * pageSize;

            long startTime = System.currentTimeMillis();
            try {
                pageProcessor.accept(offset, pageSize);
                long costTime = System.currentTimeMillis() - startTime;
                logger.info("第 {}/{} 页处理完成，耗时: {}ms", pageNum, totalPages, costTime);
            } catch (Exception e) {
                logger.error("第 {}/{} 页处理失败: {}", pageNum, totalPages, e.getMessage(), e);
                throw e;
            }
        }

        logger.info("分页处理全部完成");
    }
}
