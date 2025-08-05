package com.scheduler.repository;

import com.scheduler.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    List<Room> findByIsActiveTrue();
    
    @Query("SELECT r FROM Room r WHERE r.isActive = true AND r.id NOT IN " +
           "(SELECT i.room.id FROM Interview i WHERE i.room IS NOT NULL " +
           "AND i.scheduledTime < :endTime AND :startTime < " +
           "(i.scheduledTime + INTERVAL i.duration MINUTE))")
    List<Room> findAvailableRooms(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    List<Room> findByCapacityGreaterThanEqualAndIsActiveTrue(int minCapacity);
}