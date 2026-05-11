package com.weather.repository;

import com.weather.model.SearchHistory;
import com.weather.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    List<SearchHistory> findTop20ByUserOrderBySearchedAtDesc(User user);
    List<SearchHistory> findByUserOrderBySearchedAtDesc(User user);
    void deleteAllByUser(User user);
}