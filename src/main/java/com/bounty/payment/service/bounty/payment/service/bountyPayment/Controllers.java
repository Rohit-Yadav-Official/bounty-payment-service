package com.bounty.payment.service.bounty.payment.service.bountyPayment;


import com.bounty.payment.service.bounty.payment.service.bountyPayment.Model.paymentRequest;
import com.bounty.payment.service.bounty.payment.service.bountyPayment.Service.paymentHandlerservice;
import org.apache.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payment")
public class Controllers {

    private paymentHandlerservice paymentHandlerservice;
  public  Controllers ( paymentHandlerservice paymentHandlerservice){
        this.paymentHandlerservice = paymentHandlerservice;
    }


    @PostMapping ("/invoice")
    public ResponseEntity<String> acceptbounty(@RequestBody paymentRequest paymentRequest){

      return new ResponseEntity<>( paymentHandlerservice.CreateInvoice(paymentRequest), HttpStatusCode.valueOf(HttpStatus.SC_OK));

    }
    @PostMapping("/invoice-status")
    public ResponseEntity<String> handleWebhook(@RequestBody Map<String, Object> payload) {
        // Log the payload for debugging


        // Respond with a 200 status to acknowledge receipt
        try {
            // Log the payload for debugging
            System.out.println("Received webhook payload: " + payload);

            // Handle the payload using the service
             paymentHandlerservice.HandleInvoiceStatus(payload);

            // Respond with a 200 status and success message
            return ResponseEntity.ok("webhook accepted");

        } catch (Exception e) {
            // Log the error for debugging
            System.err.println("Error processing webhook: " + e.getMessage());
            e.printStackTrace();

            // Respond with a 500 status and error message
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .body("Error processing webhook: " + e.getMessage());
        }    }

    @GetMapping("/get-token")
    public ResponseEntity<String> getToken(){
     return new ResponseEntity<>(paymentHandlerservice.sentPayoutRecipient(), HttpStatusCode.valueOf(HttpStatus.SC_OK));


    }







}
