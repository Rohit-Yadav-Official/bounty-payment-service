package com.bounty.payment.service.bounty.payment.service.bountyPayment.Model;

public class paymentRequest {

   public Long TaskId;
   public Status PaymentStatus;
   public Double bounty;
   public String currency;
   enum Status{
      Done, Pending;
   }

   public Long getTaskId() {
      return TaskId;
   }

   public void setTaskId(Long taskId) {
      TaskId = taskId;
   }

   public Status getPaymentStatus() {
      return PaymentStatus;
   }

   public void setPaymentStatus(Status paymentStatus) {
      PaymentStatus = paymentStatus;
   }

   public Double getBounty() {
      return bounty;
   }

   public void setBounty(Double bounty) {
      this.bounty = bounty;
   }

   public String getCurrency() {
      return currency;
   }

   public void setCurrency(String currency) {
      this.currency = currency;
   }
}
