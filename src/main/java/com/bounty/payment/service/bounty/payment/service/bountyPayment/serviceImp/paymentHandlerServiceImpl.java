package com.bounty.payment.service.bounty.payment.service.bountyPayment.serviceImp;

import com.bitpay.sdk.Client;
import com.bitpay.sdk.Client;
import com.bitpay.sdk.Config;
import com.bitpay.sdk.model.invoice.Invoice;
import com.bitpay.sdk.ConfigFilePath;
import com.bitpay.sdk.exceptions.BitPayApiException;
import com.bitpay.sdk.exceptions.BitPayGenericException;
import com.bitpay.sdk.model.Currency;
import com.bitpay.sdk.model.payout.PayoutRecipient;
import com.bitpay.sdk.model.payout.PayoutRecipients;
import com.bitpay.sdk.util.KeyUtils;
import com.bounty.payment.service.bounty.payment.service.bountyPayment.Model.InvoiceforTask;
import com.bounty.payment.service.bounty.payment.service.bountyPayment.Model.paymentRequest;
import com.bounty.payment.service.bounty.payment.service.bountyPayment.Repo.InvoiceRepo;
import com.bounty.payment.service.bounty.payment.service.bountyPayment.Service.paymentHandlerservice;
import okhttp3.*;
import org.bitcoinj.core.ECKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class paymentHandlerServiceImpl implements paymentHandlerservice {

    @Autowired
    InvoiceRepo invoiceRepo;

    private static final Logger logger = LoggerFactory.getLogger(paymentHandlerServiceImpl.class);
   // Client bitpay = new Client("/Users/yadavrohit/Downloads/java-bitpay-client-10.1.2/output/BitPay.config.json", null);
   // Config config = new Config("/Users/yadavrohit/Downloads/java-bitpay-client-10.1.2/output/BitPay.config.json");
   // Client bitpay = new Client(config);



    // Initialize the BitPay Client with a configuration file
      //  Client bitpay = new Client("/Users/yadavrohit/Downloads/java-bitpay-client-10.1.2/output/BitPay.config.json",Env.Test);
       // Client bitpay =new Client("dd")
      //  System.out.println("BitPay client initialized successfully!");
       Client bitpay = Client.createClientByConfigFilePath(
               new ConfigFilePath("/Users/yadavrohit/Downloads/java-bitpay-client-10.1.2/output/BitPay.config.json")
       );
    private static final String TOKEN_URL = "https://test.bitpay.com/tokens";
    private static final String BITPAY_URL = "https://test.bitpay.com/invoices";
    private static final String TOKEN = "5GrdSKyte5RPa7SGcMrRAUjpQpVDNwf7CKJysmZLRoP9";
    private final OkHttpClient client = new OkHttpClient();

    public paymentHandlerServiceImpl() throws BitPayGenericException {
    }

    @Override
    public String CreateInvoice(paymentRequest paymentRequest) {
        double price = paymentRequest.bounty;
        String currency = paymentRequest.currency;
        String redirectURL = "http://yadavrohit.in";

        // Prepare JSON payload
        String jsonPayload = String.format(
                "{\"itemizedDetails\":{\"isFee\":true},\"notificationURL\":\"https://be00-157-119-200-74.ngrok-free.app/payment/invoice-status\",\"token\":\"%s\",\"price\":%.2f,\"currency\":\"%s\",\"bitpayIdRequired\":false,\"redirectURL\":\"%s\"}",
                TOKEN, price, currency, redirectURL
        );

        logger.info("Creating invoice with payload: {}", jsonPayload);

        // Create the request body and request
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, jsonPayload);
        Request request = new Request.Builder()
                .url(BITPAY_URL)
                .post(body)
                .addHeader("accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addHeader("X-Accept-Version", "2.0.0")
                .build();

        // Execute the request
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMessage = String.format(
                        "Failed to create invoice: HTTP %d - %s",
                        response.code(), response.message()
                );
                logger.error(errorMessage);
                throw new RuntimeException(errorMessage);
            }

            String responseBody = response.body().string();
            logger.info("Invoice created successfully: {}", responseBody);

            String invoiceId = extractInvoiceId(responseBody);

            // Save the invoice to the database
            InvoiceforTask invoice = new InvoiceforTask();
            invoice.setInvoiceId(invoiceId);
            invoice.setTaskId(paymentRequest.getTaskId());
            invoice.setCurrency(currency);
            invoice.setStatus(InvoiceforTask.Status.PENDING);
            invoiceRepo.save(invoice);



            //  Invoice invoice=invoiceRepo.findByInvoiceId(response.id);


          //  String responseBody = response.body().string();

            logger.info("Invoice created successfully: {}", responseBody);
            return responseBody;
        } catch (IOException e) {
            logger.error("Error occurred while creating invoice", e);
            throw new RuntimeException("Error occurred while creating invoice: " + e.getMessage(), e);
        }
    }

    @Override
    public void HandleInvoiceStatus(Map<String, Object> payload) {
        System.out.println("Received webhook payload: " + payload);

        // Extract the 'data' map from the payload
        Map<String, Object> data = (Map<String, Object>) payload.get("data");

        // Check if 'data' is present and contains 'status' and 'id'
        if (data == null || !data.containsKey("status") || !data.containsKey("id")) {
            logger.warn("Payload is missing required keys in 'data': " + payload);
            return;
        }

        // Extract 'status' and 'id' from the 'data' map
        String status = (String) data.get("status");
        String invoiceId = (String) data.get("id");

        // Null check for extracted values
        if (status == null || invoiceId == null) {
            logger.warn("Status or invoice ID is null in the payload: " + data);
            return;
        }

        // Handle status logic
        if ("expired".equalsIgnoreCase(status)) {
            InvoiceforTask invoice = invoiceRepo.findByInvoiceId(invoiceId);
            if (invoice != null) {
                invoiceRepo.deleteById( invoice.getId());
                System.out.println("Invoice " + invoiceId + " expired and deleted.");
            } else {
                logger.warn("Invoice with ID " + invoiceId + " not found for deletion.");
            }
        } else if ("confirmed".equalsIgnoreCase(status) || "paid".equalsIgnoreCase(status)) {
            InvoiceforTask invoice = invoiceRepo.findByInvoiceId(invoiceId);
            if (invoice != null) {
                invoice.setStatus(InvoiceforTask.Status.DONE);
                invoiceRepo.save(invoice);
                System.out.println("Invoice " + invoiceId + " is confirmed.");
            } else {
                logger.warn("Invoice with ID " + invoiceId + " not found for confirmation.");
            }
        } else {
            logger.warn("Unhandled status: " + status);
        }
    }
    private String extractInvoiceId(String responseBody) {
        // Extract the invoice ID from the JSON response
        // Assuming a JSON structure like {"id":"<invoiceId>", ...}
        try {
             com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> jsonMap = mapper.readValue(responseBody, Map.class);

            // Log the parsed JSON map
            logger.info("Parsed JSON map: {}", jsonMap);

            if (jsonMap.containsKey("data")) {
                // If 'data' is a Map, extract the 'id' field from it
                Map<String, Object> data = (Map<String, Object>) jsonMap.get("data");
                String invoiceId = (String) data.get("id");

                // If the 'id' is missing from the 'data' object
                if (invoiceId == null) {
                    logger.error("Invoice ID is missing in the 'data' object of the response");
                }

                return invoiceId;
            } else {
                // If there's no 'data' field, try extracting the 'id' directly
                String invoiceId = (String) jsonMap.get("id");

                // Handle case when the 'id' is missing
                if (invoiceId == null) {
                    logger.error("Invoice ID is missing in the response");
                }

                return invoiceId;
            }
        } catch (Exception e) {
            logger.error("Failed to parse response body: {}", responseBody, e);
            throw new RuntimeException("Failed to extract invoice ID from response");
        }
    }

    @Override
    public String sentPayoutRecipient() {
        List<PayoutRecipient> recipientsList = Arrays.asList(
                new PayoutRecipient(
                        "roadtocode76448@gmail.com",
                        "recipient3",
                        "https://0140-157-119-200-74.ngrok-free.app/payment/invoice-status"),
                new PayoutRecipient(
                        "1032220230@tcetmumbai.in",
                        "recipient4",
                        "https://0140-157-119-200-74.ngrok-free.app/payment/invoice-status")
        );

        PayoutRecipients recipientsObj = new PayoutRecipients(recipientsList);

        try {
            List<PayoutRecipient> recipients = bitpay.submitPayoutRecipients(recipientsObj);
            return "Payout recipients successfully sent: " + recipients;
        } catch (BitPayApiException e) {
            // Handle API-specific exceptions with details
            return "Failed to send payout recipients due to BitPay API error: " + e.getMessage();
        } catch (BitPayGenericException e) {
            // Handle generic exceptions with details
            return "Failed to send payout recipients due to a BitPay error: " + e.getMessage();
        } catch (Exception e) {
            // Catch any other unexpected exceptions
            return "An unexpected error occurred while sending payout recipients: " + e.getMessage();
        }
    }

//    @Override
//    public String getToken(String facade, String id) {
//       // String privateKeyHex = "b8ba-2383-7f49-d1db88c941417c4174d7fc3d59dcb173006c"; // Base64-encoded private key
//     //   byte[] decodedBytes = Base64.getDecoder().decode(privateKeyHex);
//
//        try {
//            ECKey ecKey = KeyUtils.loadEcKey(new File("ccccecec").toURI());
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        } catch (URISyntaxException e) {
//            throw new RuntimeException(e);
//        }
//        //   String requestUrl = TOKEN_URL;
//       // String payload = String.format("{\"id\":\"%s\",\"facade\":\"%s\"}", id, facade);
//
//        String xIdentity = getPublicKeyHex(decodedBytes);
//        String xSignature = generateXSignature(decodedBytes, requestUrl );
//
//        Request request = new Request.Builder()
//                .url(requestUrl)
//                .get()
//                .addHeader("accept", "application/json")
//                .addHeader("Content-Type", "application/json")
//                .addHeader("X-Accept-Version", "2.0.0")
//                .addHeader("X-Identity", xIdentity)
//                .addHeader("X-Signature", xSignature)
//                .build();
//
//        try (Response response = client.newCall(request).execute()) {
//            if (!response.isSuccessful()) {
//                throw new RuntimeException("Failed to get token: HTTP " + response.code() + " - " + response.message());
//            }
//            return response.body().string();
//        } catch (IOException e) {
//            throw new RuntimeException("Error occurred while getting token", e);
//        }
//    }

//    public static String getPublicKeyHex(byte[] privateKeyBytes) {
//        try {
//            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
//            ECGenParameterSpec ecSpec = new ECGenParameterSpec("secp256k1");
//            keyGen.initialize(ecSpec);
//            KeyPair pair = keyGen.generateKeyPair();
//
//            return bytesToHex(pair.getPublic().getEncoded());
//        } catch (Exception e) {
//            throw new RuntimeException("Error generating public key", e);
//        }
//    }
//
//    public static String generateXSignature(byte[] privateKeyBytes, String dataToSign) {
//        try {
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            byte[] hashedData = digest.digest(dataToSign.getBytes(StandardCharsets.UTF_8));
//
//            KeyFactory keyFactory = KeyFactory.getInstance("EC");
//            PrivateKey privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateKeyBytes));
//
//            Signature signature = Signature.getInstance("SHA256withECDSA");
//            signature.initSign(privateKey);
//            signature.update(hashedData);
//
//            return Base64.getEncoder().encodeToString(signature.sign());
//        } catch (Exception e) {
//            throw new RuntimeException("Error generating signature", e);
//        }
//    }
//
//    private static String bytesToHex(byte[] bytes) {
//        StringBuilder hexString = new StringBuilder();
//        for (byte b : bytes) {
//            String hex = Integer.toHexString(0xFF & b);
//            if (hex.length() == 1) {
//                hexString.append('0');
//            }
//            hexString.append(hex);
//        }
//        return hexString.toString();
//    }


    }
