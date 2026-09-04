package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Comment;
import io.github.bucheapp.projectmanagementsystem.models.CommentLocation;

public interface CommentRepository extends JpaRepository<Comment,Long> {
	Optional<Comment> findByDisplayIdAndDeletedAtIsNull(String displayId);
	Page<Comment> findByCommentLocationAndDeletedAtIsNull(CommentLocation commentLocation,Pageable pageable);
}
