package com.marketplace.web3.service.payment;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.PaymentMethod;
import com.marketplace.web3.entity.PaymentStatus;
import com.marketplace.web3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class QuicktellerService {

    @Autowired
    private OrderRepository orderRepository;

    @Value("${quickteller.api.url}")
    private String apiUrl;

    @Value("${quickteller.merchant.id}")
    private String merchantId;

    @Value("${quickteller.api.key}")
    private String apiKey;

    @Value("${quickteller.api.secret}")
    private String apiSecret;

    private RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> initiatePayment(Order order, String customerEmail, String customerPhone) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString((apiKey + ":" + apiSecret).getBytes()));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("merchantId", merchantId);
            requestBody.put("amount", order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue()); // Convert to kobo
            requestBody.put("currency", "NGN");
            requestBody.put("customerId", order.getBuyer().getId().toString());
            requestBody.put("customerEmail", customerEmail);
            requestBody.put("customerPhone", customerPhone);
            requestBody.put("reference", order.getOrderNumber());
            requestBody.put("narration", "Payment for order #" + order.getOrderNumber());

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl + "/payments", request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                
                // Update order with payment reference
                order.setPaymentMethod(PaymentMethod.QUICKTELLER);
                order.setPaymentReference((String) responseBody.get("reference"));
                orderRepository.save(order);
                
                return responseBody;
            }
            
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean verifyPayment(String transactionReference) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString((apiKey + ":" + apiSecret).getBytes()));

            HttpEntity<String> request = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.getForEntity(
                apiUrl + "/payments/" + transactionReference, Map.class, request);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                String status = (String) responseBody.get("status");
                return "SUCCESS".equalsIgnoreCase(status);
            }
            
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean processQuicktellerPayment(String transactionReference, Order order) {
        try {
            boolean isVerified = verifyPayment(transactionReference);
            
            if (isVerified) {
                // Update order status
                order.setPaymentMethod(PaymentMethod.QUICKTELLER);
                order.setPaymentReference(transactionReference);
                order.setPaymentStatus(PaymentStatus.COMPLETED);
                order.setTransactionHash(transactionReference);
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
}