package com.vuhuukhanh.qlsp.repository;

import com.vuhuukhanh.qlsp.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByProductCodeAndStatus(String productCode, Integer status);

    boolean existsByProductCodeAndStatusAndIdNot(String productCode, Integer status, Long id);

    Optional<Product> findByIdAndStatus(Long id, Integer status);

    @Query("""
            select p
            from Product p
            where p.status = :status
              and (:name is null or :name = '' or lower(p.name) like lower(concat('%', :name, '%')))
              and (:productCode is null or :productCode = '' or p.productCode = :productCode)
              and (:createdFrom is null or p.createdDate >= :createdFrom)
              and (:createdTo is null or p.createdDate < :createdTo)
              and (
                    :categoryId is null
                    or exists (
                        select 1
                        from ProductCategory pc
                        where pc.product = p
                          and pc.status = :status
                          and pc.category.status = :status
                          and pc.category.id = :categoryId
                    )
              )
            """)
    Page<Product> search(
            @Param("name") String name,
            @Param("productCode") String productCode,
            @Param("categoryId") Long categoryId,
            @Param("createdFrom") LocalDateTime createdFrom,
            @Param("createdTo") LocalDateTime createdTo,
            @Param("status") Integer status,
            Pageable pageable
    );

    @Query("""
            select p
            from Product p
            where p.status = :status
              and (:name is null or :name = '' or lower(p.name) like lower(concat('%', :name, '%')))
              and (:productCode is null or :productCode = '' or p.productCode = :productCode)
              and (:createdFrom is null or p.createdDate >= :createdFrom)
              and (:createdTo is null or p.createdDate < :createdTo)
              and (
                    :categoryId is null
                    or exists (
                        select 1
                        from ProductCategory pc
                        where pc.product = p
                          and pc.status = :status
                          and pc.category.status = :status
                          and pc.category.id = :categoryId
                    )
              )
            order by p.createdDate desc
            """)
    List<Product> searchForExport(
            @Param("name") String name,
            @Param("productCode") String productCode,
            @Param("categoryId") Long categoryId,
            @Param("createdFrom") LocalDateTime createdFrom,
            @Param("createdTo") LocalDateTime createdTo,
            @Param("status") Integer status
    );
}
