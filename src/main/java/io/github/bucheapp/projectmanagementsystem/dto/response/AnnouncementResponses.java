package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Announcement;

public class AnnouncementResponses {
	Set<AnnouncementResponse> announcements = new HashSet<>();
	
	public AnnouncementResponses(Set<Announcement> announcements) {
		for(Announcement announcement : announcements) {
			this.announcements.add(new AnnouncementResponse(announcement));
		}
	}
}
