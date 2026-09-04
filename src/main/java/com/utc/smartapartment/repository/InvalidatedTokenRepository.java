package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.InvalidateToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidateToken, String> {


}
