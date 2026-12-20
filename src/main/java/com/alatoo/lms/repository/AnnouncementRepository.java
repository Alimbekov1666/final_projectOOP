package com.alatoo.lms.repository;

import com.alatoo.lms.model.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findAllByOrderByCreatedAtDesc();
    List<Announcement> findByCourseIdOrderByCreatedAtDesc(Long courseId);
    @Query("select a from Announcement a where a.course is null or a.course.id in :ids order by a.createdAt desc")
    List<Announcement> findGlobalOrInCourses(@Param("ids") Collection<Long> courseIds);
}
