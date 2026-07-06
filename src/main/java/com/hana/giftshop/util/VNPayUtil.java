package com.hana.giftshop.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class VNPayUtil {

    public static String hmacSHA512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac.init(secretKey);
            byte[] hash = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA512 error", e);
        }
    }

    public static String buildPaymentUrl(String tmnCode, String hashSecret,
                                          String paymentUrl, Map<String, String> params) {
        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        for (String field : fieldNames) {
            String value = params.get(field);
            if (value != null && !value.isEmpty()) {
                if (!hashData.isEmpty()) {
                    hashData.append('&');
                    query.append('&');
                }
                hashData.append(field).append('=').append(value);
                query.append(field).append('=')
                     .append(URLEncoder.encode(value, StandardCharsets.US_ASCII));
            }
        }

        String secureHash = hmacSHA512(hashSecret, hashData.toString());
        return paymentUrl + "?" + query + "&vnp_SecureHash=" + secureHash;
    }

    public static boolean verifySignature(Map<String, String> params, String hashSecret) {
        String receivedHash = params.get("vnp_SecureHash");
        Map<String, String> filtered = new TreeMap<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (!e.getKey().equals("vnp_SecureHash") && !e.getKey().equals("vnp_SecureHashType")) {
                filtered.put(e.getKey(), e.getValue());
            }
        }
        StringBuilder hashData = new StringBuilder();
        for (Map.Entry<String, String> e : filtered.entrySet()) {
            if (!hashData.isEmpty()) hashData.append('&');
            hashData.append(e.getKey()).append('=').append(e.getValue());
        }
        String computed = hmacSHA512(hashSecret, hashData.toString());
        return computed.equalsIgnoreCase(receivedHash);
    }
}
