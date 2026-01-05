package com.marketplace.web3.service.payment;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.PaymentMethod;
import com.marketplace.web3.entity.PaymentStatus;
import com.marketplace.web3.repository.OrderRepository;
import com.paypal.api.payments.*;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.OAuthTokenCredential;
import com.paypal.base.rest.PayPalRESTException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PayPalService {

    @Autowired
    private OrderRepository orderRepository;

    @Value("${paypal.client.id}")
    private String clientId;

    @Value("${paypal.client.secret}")
    private String clientSecret;

    @Value("${paypal.mode}")
    private String mode;

    public APIContext getAPIContext() throws PayPalRESTException {
        APIContext apiContext = new APIContext(clientId, clientSecret, mode);
        apiContext.setConfigurationMap(getPayPalConfig());
        return apiContext;
    }

    private java.util.Map<String, String> getPayPalConfig() {
        java.util.Map<String, String> configMap = new java.util.HashMap<>();
        configMap.put("mode", mode);
        return configMap;
    }

    public Payment createPayment(Order order, String cancelUrl, String successUrl) {
        try {
            Amount amount = new Amount();
            amount.setCurrency("USD");
            // Convert to dollars (PayPal expects amount in major currency unit)
            amount.setTotal(order.getTotalAmount().toString());

            Transaction transaction = new Transaction();
            transaction.setAmount(amount);
            transaction.setDescription("Payment for order #" + order.getOrderNumber());

            List<Transaction> transactions = new ArrayList<>();
            transactions.add(transaction);

            Payer payer = new Payer();
            payer.setPaymentMethod("paypal");

            Payment payment = new Payment();
            payment.setIntent("sale");
            payment.setPayer(payer);
            payment.setTransactions(transactions);

            RedirectUrls redirectUrls = new RedirectUrls();
            redirectUrls.setCancelUrl(cancelUrl);
            redirectUrls.setReturnUrl(successUrl);
            payment.setRedirectUrls(redirectUrls);

            return payment.create(getAPIContext());
        } catch (PayPalRESTException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Payment executePayment(String paymentId, String payerId) {
        try {
            Payment payment = new Payment();
            payment.setId(paymentId);
            
            PaymentExecution paymentExecution = new PaymentExecution();
            paymentExecution.setPayerId(payerId);

            return payment.execute(getAPIContext(), paymentExecution);
        } catch (PayPalRESTException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean processPayPalPayment(String paymentId, String payerId, Order order) {
        try {
            Payment payment = executePayment(paymentId, payerId);
            
            if (payment != null && "approved".equals(payment.getState())) {
                // Update order status
                order.setPaymentMethod(PaymentMethod.PAYPAL);
                order.setPaymentReference(paymentId);
                order.setPaymentStatus(PaymentStatus.COMPLETED);
                order.setTransactionHash(payment.getId());
                orderRepository.save(order);
                return true;
            } else {
                order.setPaymentStatus(PaymentStatus.FAILED);
                orderRepository.save(order);
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);
            return false;
        }
    }

    public Payment getPaymentDetails(String paymentId) {
        try {
            return Payment.get(getAPIContext(), paymentId);
        } catch (PayPalRESTException e) {
            e.printStackTrace();
            return null;
        }
    }
}