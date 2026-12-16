package com.accountservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.accountservice.entity.CustomerVo;

public interface CustomerRepositoryIfc extends JpaRepository<CustomerVo, Long> {

}
