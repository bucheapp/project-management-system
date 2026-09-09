package io.github.bucheapp.projectmanagementsystem.dto.response;

import io.github.bucheapp.projectmanagementsystem.models.Document;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DocumentResponse {
	MemberResponse creator;
	String url;
	String filename;
	
	public DocumentResponse(Document document) {
		this.creator = new MemberResponse(document.getCreator());
		this.url = document.getUrl();
		this.filename = document.getFilename();
	}
}
