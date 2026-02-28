package com.sample.demo.repository;

import com.sample.demo.entity.EmpanelledServiceProvider;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpanelledServiceProviderRepository extends JpaRepository<EmpanelledServiceProvider, Long> {
   
}
