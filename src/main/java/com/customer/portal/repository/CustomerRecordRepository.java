package com.customer.portal.repository;

import com.customer.portal.entity.CustomerRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRecordRepository extends JpaRepository<CustomerRecord, Long> {
    Optional<CustomerRecord> findByCustomerId(String customerId);

    @Query("select c from CustomerRecord c where lower(c.customerId) like lower(concat('%', :query, '%')) " +
            "or lower(c.accountNumber) like lower(concat('%', :query, '%')) " +
            "or lower(c.trxAmount) like lower(concat('%', :query, '%')) " +
            "or lower(c.description) like lower(concat('%', :query, '%')) " +
            "or lower(c.trxDate) like lower(concat('%', :query, '%')) " +
            "or lower(c.trxTime) like lower(concat('%', :query, '%'))")
    Page<CustomerRecord> search(@Param("query") String query, Pageable pageable);
}
