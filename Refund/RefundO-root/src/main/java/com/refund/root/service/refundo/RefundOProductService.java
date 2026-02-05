package com.refund.root.service.refundo;

import com.refund.root.domain.refundo.Product;
import com.refund.root.mapper.refundo.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RefundO 产品服务
 */
@Service
public class RefundOProductService {

    @Autowired
    private ProductMapper productMapper;

    /**
     * 根据产品ID查询产品
     */
    public Product findByProductId(String productId) {
        return productMapper.findByProduct_id(productId);
    }

    /**
     * 根据hash和产品ID查询产品
     */
    public Product findByHashAndProductId(String hash, String productId) {
        return productMapper.findByHashAndProductId(hash, productId);
    }

    /**
     * 批量根据产品ID查询产品
     */
    public Map<String, Product> findByProductIds(List<String> productIds) {
        List<Product> products = productMapper.findByProductIds(productIds);
        return products.stream().collect(Collectors.toMap(Product::getProductId, p -> p));
    }

    /**
     * 查询所有产品
     */
    public List<Product> selectAll() {
        return productMapper.selectAll();
    }

    /**
     * 新增产品
     */
    public int save(Product product) {
        return productMapper.insert(product);
    }

    /**
     * 检查产品hash是否存在且正确
     */
    public boolean checkHash(Product product) {
        Product existingProduct = productMapper.checkHash(product.getHash());
        if (existingProduct == null) {
            return false;
        }
        // 验证价格、返还比例、返还金额是否匹配
        return existingProduct.getPrice().compareTo(product.getPrice()) == 0
                && existingProduct.getRefundPercent().equals(product.getRefundPercent())
                && existingProduct.getRefundAmount().compareTo(product.getRefundAmount()) == 0;
    }

    /**
     * 根据产品ID删除产品（用于测试数据清理）
     */
    public int deleteByProductId(String productId) {
        return productMapper.deleteByProductId(productId);
    }
}
