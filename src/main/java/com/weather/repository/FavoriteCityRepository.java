package com.weather.repository;

import com.weather.model.FavoriteCity;
import com.weather.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteCityRepository extends JpaRepository<FavoriteCity, Long> {
    List<FavoriteCity> findByUserOrderByCreatedAtDesc(User user);
    boolean existsByUserAndCityNameAndCountryCode(User user, String cityName, String countryCode);
    Optional<FavoriteCity> findByIdAndUser(Long id, User user);
}