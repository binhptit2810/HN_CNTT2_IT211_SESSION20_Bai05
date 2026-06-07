package com.attraction.feign;

import com.attraction.dto.QrRequest;
import com.attraction.dto.QrResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "qrGenerator", url = "https://mock.com/api")
public interface QrGeneratorClient {

    @PostMapping("/qr/generate")
    QrResponse generateQrCode(@RequestBody QrRequest request);
}
