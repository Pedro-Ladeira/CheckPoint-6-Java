package br.com.fiap.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentMessage {
    private String transactionId;
    private PaymentRequest request;

    public PaymentMessage() {}

    public PaymentMessage(String transactionId, PaymentRequest request) {
        this.transactionId = transactionId;
        this.request = request;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public PaymentRequest getRequest() {
        return request;
    }

    public void setRequest(PaymentRequest request) {
        this.request = request;
    }

    @Override
    public String toString() {
        return "PaymentMessage{" +
                "transactionId='" + transactionId + '\'' +
                ", request=" + (request != null ? request.toString() : "null") +
                '}';
    }
}
