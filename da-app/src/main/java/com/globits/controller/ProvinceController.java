package com.globits.controller;

import com.globits.dto.ProvinceDTO;
import com.globits.service.ProvinceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/provinces")
public class ProvinceController {

    @Autowired
    private ProvinceService provinceService;

    @PostMapping
    public ResponseEntity<ProvinceDTO> createProvince(@RequestBody ProvinceDTO provinceDTO) {
        return ResponseEntity.ok(provinceService.createProvince(provinceDTO));
    }

    @GetMapping
    public ResponseEntity<List<ProvinceDTO>> getAllProvinces() {
        return ResponseEntity.ok(provinceService.getAllProvinces());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProvinceDTO> updateProvince(@PathVariable Long id, @RequestBody ProvinceDTO provinceDTO) {
        try {
            return ResponseEntity.ok(provinceService.updateProvince(id, provinceDTO));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProvince(@PathVariable Long id) {
        try {
            provinceService.deleteProvince(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // API thêm mới tỉnh cùng với các huyện
    @PostMapping("/with-districts")
    public ResponseEntity<ProvinceDTO> createProvinceWithDistricts(@RequestBody ProvinceDTO provinceDTO) {
        return ResponseEntity.ok(provinceService.createProvinceWithDistricts(provinceDTO));
    }
    
    // API cập nhật tỉnh cùng với các huyện
    @PutMapping("/{id}/with-districts")
    public ResponseEntity<ProvinceDTO> updateProvinceWithDistricts(@PathVariable Long id, @RequestBody ProvinceDTO provinceDTO) {
        try {
            return ResponseEntity.ok(provinceService.updateProvinceWithDistricts(id, provinceDTO));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null); 
        }
    }

    // API thêm mới đồng thời tỉnh, huyện và xã
    @PostMapping("/full")
    public ResponseEntity<ProvinceDTO> createFullProvince(@RequestBody ProvinceDTO provinceDTO) {
        return ResponseEntity.ok(provinceService.createFullProvince(provinceDTO));
    }
}
