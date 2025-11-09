package com.happykanbangroup.happykanban.userdata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.PasswordResetRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetRequestRepository extends JpaRepository<PasswordResetRequest, String> {
}