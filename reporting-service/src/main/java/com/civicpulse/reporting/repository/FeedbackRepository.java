package com.civicpulse.reporting.repository;
import com.civicpulse.reporting.entity.Feedback;
import org.springframework.data.jpa.repository.*;
import java.util.UUID;
public interface FeedbackRepository extends JpaRepository<Feedback,UUID> {
    @Query("select avg(f.rating) from Feedback f") Double averageRating();
}
