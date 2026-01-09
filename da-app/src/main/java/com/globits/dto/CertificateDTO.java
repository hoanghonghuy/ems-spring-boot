package com.globits.dto;

import java.time.LocalDate;

public class CertificateDTO {
    private Long id;
    private String code;
    private String name;
    private LocalDate validFrom;
    private LocalDate validTo;

    public CertificateDTO() {}

    public CertificateDTO(Long id, String code, String name, LocalDate validFrom, LocalDate validTo) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public LocalDate getValidFrom() {
        return validFrom;
    }
    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }
    public LocalDate getValidTo() {
        return validTo;
    }
    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }
    
}
