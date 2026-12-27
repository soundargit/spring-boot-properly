package com.example.properly.paging;

import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedRepository extends JpaRepository<FeedItem, Long> {

    Window<FeedItem> findFirst10ByOrderByCreatedAtDescIdDesc(ScrollPosition position);
}
