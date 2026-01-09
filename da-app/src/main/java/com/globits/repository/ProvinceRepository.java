package com.globits.repository;

import com.globits.entity.Province;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProvinceRepository extends JpaRepository<Province, Long>{
    
    // tìm tỉnh theo mã code, dùng trong chức năng import Excel để ánh xạ mã tỉnh từ file Excel sang đối tượng Province
    Optional<Province> findByCode(String code);
}
