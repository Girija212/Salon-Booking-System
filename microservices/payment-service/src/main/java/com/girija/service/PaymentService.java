package com.girija.service;

import com.girija.domain.PaymentMethod;
import com.girija.model.PaymentOrder;
import com.girija.payload.dto.BookingDTO;
import com.girija.payload.dto.UserDTO;
import com.girija.payload.respose.PaymentLinkResponse;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;

public interface PaymentService {
    PaymentLinkResponse createOrder(UserDTO user,
                                    BookingDTO booking,
                                    PaymentMethod paymentMethod) throws RazorpayException, StripeException;

    PaymentOrder getPaymentOrderById(Long id) throws Exception;

    PaymentOrder getPaymentOrderByPaymentId(String paymentId);  
    
    PaymentLink createRazorpayPaymentLink(UserDTO user,
                                      Long amount,
                                      Long orderId) throws RazorpayException;

    String createStripePaymentLink(UserDTO user,
                                      Long amount,
                                      Long orderId) throws StripeException;

    Boolean proceedPayment(PaymentOrder paymentOrder, String paymentId,
                           String paymentlinkId) throws RazorpayException;                                
}
