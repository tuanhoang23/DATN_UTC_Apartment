package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.service.iVietQrService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class VietQrService implements iVietQrService {

    @NonFinal
    @Value("${vietqr.bank-code}")
    String bankCode;

    @NonFinal
    @Value("${vietqr.account-number}")
    String accountNumber;

    @NonFinal
    @Value("${vietqr.account-name}")
    String accountName;


    @Override
    public String generateQrUrl(BigDecimal amount, String transferContent) {


        String encodedContent =
                URLEncoder.encode(
                        transferContent,
                        StandardCharsets.UTF_8
                );

        String encodedAccountName =
                URLEncoder.encode(
                        accountName,
                        StandardCharsets.UTF_8
                );

        return String.format(
                "https://img.vietqr.io/image/%s-%s-qr_only.png"
                        + "?amount=%s"
                        + "&addInfo=%s"
                        + "&accountName=%s",

                bankCode,
                accountNumber,
                amount.toBigInteger(),
                encodedContent,
                encodedAccountName
        );
    }
}
