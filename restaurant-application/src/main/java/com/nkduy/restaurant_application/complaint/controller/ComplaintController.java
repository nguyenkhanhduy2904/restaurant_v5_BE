package com.nkduy.restaurant_application.complaint.controller;

import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.complaint.dto.request.CreateComplaintRequest;
import com.nkduy.restaurant_application.complaint.dto.request.CreateComplaintResultRequest;
import com.nkduy.restaurant_application.complaint.dto.response.CreateComplaintResponse;
import com.nkduy.restaurant_application.complaint.dto.response.CreateComplaintResultResponse;
import com.nkduy.restaurant_application.complaint.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/complaint")
@RequiredArgsConstructor
public class ComplaintController {
    private final ComplaintService complaintService;


    @PostMapping()
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<CreateComplaintResponse> createComplaint(@AuthenticationPrincipal String userId, CreateComplaintRequest request){
        return ApiResponse.ok(complaintService.createComplaint(userId, request));
    }


    @PostMapping("/{id}/result")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<CreateComplaintResultResponse> createComplaintResult(@AuthenticationPrincipal String userId, @PathVariable String id, CreateComplaintResultRequest request){
        return ApiResponse.ok(complaintService.createComplaintResult(userId, id,request));

    }




}
