package org.jfl.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.jfl.domain.Payment;
import org.jfl.domain.PaymentMethod;
import org.jfl.dto.PaymentRequest;
import org.jfl.dto.PaymentResponse;
import org.jfl.dto.PaymentTimeRequest;
import org.jfl.mapper.PaymentMapper;
import org.jfl.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@AllArgsConstructor
public class PaymentController {
    private final PaymentService service;
    private final PaymentMapper mapper;

    @GetMapping
    public List<PaymentResponse> getPayments(){
        List<Payment> payments = service.findAll();
        return mapper.toResponseList(payments);
    }

    @GetMapping("/positive")
    public List<PaymentResponse> getPositivePayments(){
        List<Payment> payments = service.findPositivePayments();
        return mapper.toResponseList(payments);

    }

    @GetMapping("/type/{method}")
    public List<PaymentResponse> getPaymentsByType(@PathVariable PaymentMethod method){
        List<Payment> payments = service.findPaymentsByType(method);
        return mapper.toResponseList(payments);
    }

    @GetMapping("/{id}")
    public PaymentResponse getPaymentById(
            @PathVariable Long id) {

        Payment payment = service.findPaymentById(id);

        return mapper.toResponse(payment);
    }

    @PostMapping("/preview")
    public PaymentResponse preview(@Valid @RequestBody PaymentRequest paymentRequest){
        Payment payment = mapper.toDomain(paymentRequest);
        return mapper.toResponse(payment);
    }

    @PostMapping("/time")
    public PaymentTimeRequest time(
            @RequestBody PaymentTimeRequest request) {

        return request;
    }

    @PostMapping("/createPayment")
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest paymentRequest){
        Payment payment = mapper.toDomain(paymentRequest);
        Payment savedPayment = service.createPayment(payment);
        return mapper.toResponse(savedPayment);
    }

    @PostMapping("/updatePayment/{id}")
    public PaymentResponse updatePayment(@PathVariable Long id, @Valid @RequestBody PaymentRequest paymentRequest){
        Payment payment = mapper.toDomain(paymentRequest);
        Payment updatedPayment = service.updatePayment(id,payment);
        return mapper.toResponse(updatedPayment);
    }

    @DeleteMapping("/deletePayment/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePayment(@PathVariable Long id){
        service.deletePayment(id);
    }

}
