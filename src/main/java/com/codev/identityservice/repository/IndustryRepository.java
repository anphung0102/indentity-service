package com.codev.identityservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codev.identityservice.entity.Industry;

public interface IndustryRepository extends JpaRepository<Industry, String> {
    List<Industry> findAllByParentIsNull();

    boolean existsByParent_Id(String parentId);
}
