package com.vuhuukhanh.qlsp.repository;

import com.vuhuukhanh.qlsp.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByCategoryCodeAndStatus(String categoryCode, Integer status);

    boolean existsByCategoryCodeAndStatusAndIdNot(String categoryCode, Integer status, Long id);

    Optional<Category> findByIdAndStatus(Long id, Integer status);

    List<Category> findByIdInAndStatus(Collection<Long> ids, Integer status);

    @Query("""
            select c
            from Category c
            where c.status = :status
              and (:name is null or :name = '' or lower(c.name) like lower(concat('%', :name, '%')))
              and (:categoryCode is null or :categoryCode = '' or c.categoryCode = :categoryCode)
              and (:createdFrom is null or c.createdDate >= :createdFrom)
              and (:createdTo is null or c.createdDate < :createdTo)
            """)
    Page<Category> search(
            @Param("name") String name,
            @Param("categoryCode") String categoryCode,
            @Param("createdFrom") LocalDateTime createdFrom,
            @Param("createdTo") LocalDateTime createdTo,
            @Param("status") Integer status,
            Pageable pageable
    );

    @Query("""
            select c
            from Category c
            where c.status = :status
              and (:name is null or :name = '' or lower(c.name) like lower(concat('%', :name, '%')))
              and (:categoryCode is null or :categoryCode = '' or c.categoryCode = :categoryCode)
              and (:createdFrom is null or c.createdDate >= :createdFrom)
              and (:createdTo is null or c.createdDate < :createdTo)
            order by c.createdDate desc
            """)
    List<Category> searchForExport(
            @Param("name") String name,
            @Param("categoryCode") String categoryCode,
            @Param("createdFrom") LocalDateTime createdFrom,
            @Param("createdTo") LocalDateTime createdTo,
            @Param("status") Integer status
    );
}
