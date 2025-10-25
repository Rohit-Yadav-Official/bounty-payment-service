package com.bounty.payment.service.bounty.payment.service.bountyPayment.Model;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

@Entity
@Table(name = "payment123")
public class InvoiceforTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceId;

    @NotNull
    private Long taskId;

    @Enumerated(EnumType.STRING)
    @NotNull
    private Status status;

    @NotNull
    private Double amount;

    @NotNull
    private String currency;



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @NotNull
    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(@NotNull String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public enum Status {
        DONE, PENDING
    }
}
