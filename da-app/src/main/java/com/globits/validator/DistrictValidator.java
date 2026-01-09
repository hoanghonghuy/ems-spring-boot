package com.globits.validator;

import com.globits.repository.ProvinceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DistrictValidator {

    @Autowired
    private ProvinceRepository provinceRepository;

    public void validateForCreate(Long provinceId) {
        if (provinceId == null) {
            throw new RuntimeException("provinceId is required.");
        }
        provinceRepository.findById(provinceId)
            .orElseThrow(() -> new RuntimeException("Province not found"));
    }
}