package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.data.domain.Page;

import io.github.bucheapp.projectmanagementsystem.dto.request.CommentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchCommentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateCommentRequest;
import io.github.bucheapp.projectmanagementsystem.models.Comment;

public interface CommentService {
	public Comment get(long userId,String projectDisplayId,String commentDisplayId,SearchCommentRequest searchCommentRequest);
	public Page<Comment> getAll(long userId,String projectDisplayId,SearchCommentRequest searchCommentRequest);
	public Comment create(long userId,String projectDisplayId,CommentRequest commentRequest);
	public void update(long userId,String projectDisplayId,String commentDisplayId,UpdateCommentRequest updateCommentRequest);
	public void delete(long userId,String projectDisplayId,String commenDisplayId);
}
