package com.example.properly.openinview;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EagerOrderRepository extends JpaRepository<EagerOrder, Long> {
}
