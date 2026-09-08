package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Document;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DocumentResponses {
	Set<DocumentResponse> documentResponses = new HashSet<>();
	
	public DocumentResponses(Set<Document> documents) {
		for(Document document : documents) {
			documentResponses.add(new DocumentResponse(document));
		}
	}
}
