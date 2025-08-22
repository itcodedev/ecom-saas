package com.itcodetech.ecom.api.controllers;

import com.itcodetech.ecom.tenancy.domain.Plan;
import com.itcodetech.ecom.tenancy.repo.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
public class PlanController {
    private final PlanRepository plans;

    @GetMapping
    public ResponseEntity<List<Plan>> list() {
        return ResponseEntity.ok(plans.findAll().stream().filter(Plan::getActive).toList());
    }
}
