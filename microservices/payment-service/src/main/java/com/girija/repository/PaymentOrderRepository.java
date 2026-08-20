package com.girija.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.girija.model.PaymentOrder;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    PaymentOrder findByPaymentLinkId(String paymentLinkId);
}
