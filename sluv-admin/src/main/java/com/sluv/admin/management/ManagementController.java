package com.sluv.admin.management;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/backoffice/manage")
@RequiredArgsConstructor
public class ManagementController {
    private final ManagementService service;
    @GetMapping("/{kind}")
    public ManagementService.Listing list(@PathVariable String kind,@RequestParam(required=false) String keyword,
        @RequestParam(required=false) String status,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return service.list(kind,keyword,status,page,size);}
    @GetMapping("/{kind}/{id}")
    public ManagementService.Detail detail(@PathVariable String kind,@PathVariable long id){return service.detail(kind,id);}
    @PatchMapping("/{kind}/{id}")
    public ManagementService.Detail edit(@PathVariable String kind,@PathVariable long id,@RequestBody ManagementService.EditRequest request){return service.edit(kind,id,request);}
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,String>> invalid(ResponseStatusException error){return ResponseEntity.status(error.getStatusCode()).body(Map.of("message",error.getReason()==null?"요청을 확인해주세요.":error.getReason()));}
}
