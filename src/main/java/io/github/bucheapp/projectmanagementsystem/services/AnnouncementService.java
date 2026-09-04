package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.dto.request.AnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateAnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.models.Announcement;

public interface AnnouncementService {
	public Announcement get(String announcementDisplayId);
	public Set<Announcement> getAll(String projectDisplayId);
	public Announcement create(long userId,String projectDisplayId,AnnouncementRequest announcementRequest);
	public void update(long userId,String projectDisplayId,String announcementDisplayId,UpdateAnnouncementRequest updateAnnouncementRequest);
	public void delete(long userId,String projectDisplayId,String announcementDisplayId);
}
