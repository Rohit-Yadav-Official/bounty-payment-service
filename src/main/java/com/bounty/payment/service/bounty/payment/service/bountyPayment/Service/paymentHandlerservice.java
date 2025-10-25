package com.bounty.payment.service.bounty.payment.service.bountyPayment.Service;


import com.bounty.payment.service.bounty.payment.service.bountyPayment.Model.paymentRequest;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

public interface paymentHandlerservice {

    public String CreateInvoice(paymentRequest paymentRequest);
    public void HandleInvoiceStatus( Map<String, Object> payload);
    //String getToken(String facade, String id);
    String sentPayoutRecipient  ();
}
