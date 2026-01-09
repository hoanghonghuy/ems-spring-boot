package com.globits.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.globits.entity.Certificate;

public interface CertificateRepository extends JpaRepository<Certificate, Long>{
    
}
