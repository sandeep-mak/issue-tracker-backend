package com.sandeep.issuetracker.repository.springdatajpa;

import com.sandeep.issuetracker.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
}
