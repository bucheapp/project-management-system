package io.github.bucheapp.projectmanagementsystem.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DocumentResponse {
	String documentPath;
	
	public DocumentResponse(String documentPath) {
		this.documentPath = documentPath;
	}
}
