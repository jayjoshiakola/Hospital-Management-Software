package com.sample.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;

import org.springframework.stereotype.Repository;

import com.sample.demo.entity.BillItem;

@Repository
public interface BillItemRepository extends JpaRepository<BillItem, Long> {
}
