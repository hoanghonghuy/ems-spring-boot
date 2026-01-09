package com.globits.dto;

public class CommuneDTO {
    private Long id;
    private String code;
    private String name;
    private Long districtId; // dùng cho việc thêm/sửa xã đơn lẻ

    public CommuneDTO() {}

    public CommuneDTO(Long id, String code, String name) {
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

    public Long getDistrictId() {
        return districtId;
    }

    public void setDistrictId(Long districtId) {
        this.districtId = districtId;
    }
    
}
