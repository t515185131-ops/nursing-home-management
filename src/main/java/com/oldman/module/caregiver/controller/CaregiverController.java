package com.oldman.module.caregiver.controller;

import com.oldman.common.Result;
import com.oldman.module.caregiver.entity.Caregiver;
import com.oldman.module.caregiver.service.CaregiverService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/caregivers")
public class CaregiverController {

    private final CaregiverService caregiverService;

    public CaregiverController(CaregiverService caregiverService) {
        this.caregiverService = caregiverService;
    }

    @GetMapping
    public Result<Page<Caregiver>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Integer status,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return Result.ok(caregiverService.page(keyword, level, status, pageable));
    }

    @GetMapping("/on-duty")
    public Result<List<Caregiver>> listOnDuty() {
        return Result.ok(caregiverService.listOnDuty());
    }

    @GetMapping("/{id}")
    public Result<Caregiver> getById(@PathVariable Long id) {
        return Result.ok(caregiverService.getById(id));
    }

    @PostMapping
    public Result<Caregiver> create(@Valid @RequestBody Caregiver caregiver) {
        return Result.ok(caregiverService.create(caregiver));
    }

    @PutMapping("/{id}")
    public Result<Caregiver> update(@PathVariable Long id, @Valid @RequestBody Caregiver caregiver) {
        return Result.ok(caregiverService.update(id, caregiver));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        caregiverService.delete(id);
        return Result.ok();
    }
}
