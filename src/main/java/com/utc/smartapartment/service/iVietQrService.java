package com.utc.smartapartment.service;

import java.math.BigDecimal;

public interface iVietQrService {

    String generateQrUrl(BigDecimal amount, String transferContent);
}
