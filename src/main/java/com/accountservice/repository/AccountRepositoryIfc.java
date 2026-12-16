package com.accountservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.accountservice.entity.AccountVo;

public interface AccountRepositoryIfc extends JpaRepository<AccountVo, Long> {

	List<AccountVo> findByCustomerCustomerNumber(Long customerNumber);
}
