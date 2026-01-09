package com.globits.dto;

import java.util.List;

public class DistrictDTO {
    private Long id;
    private String code;
    private String name;
    private Long provinceId;
    private List<CommuneDTO> communes;
    
    public DistrictDTO() {}

    public DistrictDTO(Long id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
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

    public Long getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(Long provinceId) {
        this.provinceId = provinceId;
    }

    public List<CommuneDTO> getCommunes() {
        return communes;
    }

    public void setCommunes(List<CommuneDTO> communes) {
        this.communes = communes;
    }
    
}
