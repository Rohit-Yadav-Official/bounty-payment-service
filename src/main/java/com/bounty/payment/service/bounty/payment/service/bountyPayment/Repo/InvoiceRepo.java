package com.bounty.payment.service.bounty.payment.service.bountyPayment.Repo;

import com.bounty.payment.service.bounty.payment.service.bountyPayment.Model.InvoiceforTask;
import com.bounty.payment.service.bounty.payment.service.bountyPayment.Model.InvoiceforTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepo extends JpaRepository<InvoiceforTask,Long> {
    InvoiceforTask  findByInvoiceId(String invoiceId);
      boolean  deleteByInvoiceId(String invoiceId);
}
