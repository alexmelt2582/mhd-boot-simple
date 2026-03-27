package com.mhd.interview.module;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhao-hao-dong
 **/
@RestController
public class FaviconController {

    @GetMapping("/favicon.ico")
    public ResponseEntity<Void> favicon() {
        // 明确返回 404 Not Found，避免 NoResourceFoundException
        return ResponseEntity.notFound().build();
    }
}
