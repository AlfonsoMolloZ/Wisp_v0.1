package com.wisp.app.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VersionController {

    private final String revision;

    public VersionController(@Value("${APP_REVISION:local}") String revision) {
        this.revision = revision;
    }

    @GetMapping(value = "/version", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> version() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(revision);
    }
}
