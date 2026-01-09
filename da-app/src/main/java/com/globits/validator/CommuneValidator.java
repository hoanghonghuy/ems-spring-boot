package com.globits.validator;

import com.globits.repository.DistrictRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CommuneValidator {

    @Autowired
    private DistrictRepository districtRepository;

    public void validateForCreate(Long districtId) {
        if (districtId == null) {
            throw new RuntimeException("districtId is required.");
        }
        districtRepository.findById(districtId)
            .orElseThrow(() -> new RuntimeException("District not found"));
    }
}