package com.isanz.observabilitylab.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FaviconController {

    private static final byte[] EMPTY_FAVICON = new byte[0];

    @GetMapping("/favicon.ico")
    public ResponseEntity<byte[]> favicon() {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/x-icon"))
                .cacheControl(CacheControl.noCache())
                .body(EMPTY_FAVICON);
    }
}
