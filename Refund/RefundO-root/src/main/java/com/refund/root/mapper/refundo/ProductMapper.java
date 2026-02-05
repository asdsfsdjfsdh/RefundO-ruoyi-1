package com.refund.root.mapper.refundo;

import com.refund.root.domain.refundo.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 产品Mapper接口
 */
@Mapper
public interface ProductMapper {

    /**
     * 根据产品ID查询产品
     */
    Product findByProduct_id(@Param("productId") String productId);

    /**
     * 根据hash和产品ID查询产品
     */
    Product findByHashAndProductId(@Param("hash") String hash, @Param("productId") String productId);

    /**
     * 批量根据产品ID查询产品
     */
    List<Product> findByProductIds(@Param("productIds") List<String> productIds);

    /**
     * 查询所有产品
     */
    List<Product> selectAll();

    /**
     * 新增产品
     */
    int insert(Product product);

    /**
     * 检查产品hash是否正确
     */
    Product checkHash(@Param("hash") String hash);

    /**
     * 根据产品ID删除产品（用于测试数据清理）
     */
    int deleteByProductId(@Param("productId") String productId);
}
