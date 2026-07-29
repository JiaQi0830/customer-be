package com.customer.portal.transaction.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.customer.portal.transaction.entity.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    @Query("select t from Transaction t where lower(coalesce(t.customerId, '')) like lower(concat('%', :query, '%')) " +
            "or lower(coalesce(t.accountNumber, '')) like lower(concat('%', :query, '%')) " +
            "or lower(coalesce(t.description, '')) like lower(concat('%', :query, '%')) " +
            "or lower(coalesce(t.trxAmount, '')) like lower(concat('%', :query, '%')) " +
            "or lower(coalesce(t.trxDate, '')) like lower(concat('%', :query, '%')) " +
            "or lower(coalesce(t.trxTime, '')) like lower(concat('%', :query, '%'))")
    Page<Transaction> search(@Param("query") String query, Pageable pageable);
}
