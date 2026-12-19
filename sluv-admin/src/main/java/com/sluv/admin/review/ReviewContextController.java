package com.sluv.admin.review;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/backoffice/review-context")
@RequiredArgsConstructor
public class ReviewContextController {
    private final ReviewContextService service;
    @GetMapping("/catalog/{kind}/{id}")
    public ReviewContextService.ContextPage catalog(@PathVariable String kind, @PathVariable long id,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        if (id < 1) throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        return service.catalog(kind, id, page, size);
    }
    @GetMapping("/report/{kind}/{id}")
    public ReviewContextService.ContextPage report(@PathVariable String kind, @PathVariable long id) { return service.report(kind, id); }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,String>> invalid(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode()).body(Map.of("message", error.getReason() == null ? "조회 조건이 올바르지 않습니다." : error.getReason()));
    }
}
