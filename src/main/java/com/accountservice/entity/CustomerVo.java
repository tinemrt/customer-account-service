package com.accountservice.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "customer")
public class CustomerVo {

	@Column(name = "address1", nullable = false, length = 100)
	private String address1;

	@Column(name = "address2", length = 100)
	private String address2;

	@Column(name = "customer_email", nullable = false, length = 50)
	private String customerEmail;

	@Column(name = "customer_mobile", nullable = false, length = 20)
	private String customerMobile;

	@Column(name = "customer_name", nullable = false, length = 50)
	private String customerName;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_sequence")
	@SequenceGenerator(name = "customer_sequence", sequenceName = "customer_sequence", initialValue = 10000000, allocationSize = 1)
	@Column(name = "customer_number")
	private Long customerNumber;

	public CustomerVo() {
	}

	public String getAddress1() {
		return address1;
	}

	public void setAddress1(String address1) {
		this.address1 = address1;
	}

	public String getAddress2() {
		return address2;
	}

	public void setAddress2(String address2) {
		this.address2 = address2;
	}

	public String getCustomerEmail() {
		return customerEmail;
	}

	public void setCustomerEmail(String customerEmail) {
		this.customerEmail = customerEmail;
	}

	public String getCustomerMobile() {
		return customerMobile;
	}

	public void setCustomerMobile(String customerMobile) {
		this.customerMobile = customerMobile;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public Long getCustomerNumber() {
		return customerNumber;
	}
}
