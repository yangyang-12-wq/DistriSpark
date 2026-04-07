package com.flashsale.productservice.mapper;

import com.flashsale.productservice.domain.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {

    List<Product> findAllActiveProducts();

    Product findById(@Param("productId") Long productId);

    int updateById(Product product);
}
