package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.data.domain.Page;

import io.github.bucheapp.projectmanagementsystem.dto.request.AnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateAnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.models.Announcement;

public interface AnnouncementService {
	public Announcement get(long userId,String projectDisplayId,String announcementDisplayId);
	public Page<Announcement> getAll(long userId,String projectDisplayId,SearchRequest searchAnnouncementRequest);
	public Announcement create(long userId,String projectDisplayId,AnnouncementRequest announcementRequest);
	public void update(long userId,String projectDisplayId,String announcementDisplayId,UpdateAnnouncementRequest updateAnnouncementRequest);
	public void delete(long userId,String projectDisplayId,String announcementDisplayId);
}
