package io.github.bucheapp.projectmanagementsystem.services;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.github.bucheapp.projectmanagementsystem.data.InitData;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class FileServiceImpl implements FileService {
	@Override
	public String uploadDocument(MultipartFile documentFile) {
		try {
			String originalFilename = documentFile.getOriginalFilename();
			String extension = "";

			if (originalFilename != null && originalFilename.contains(".")) {
				extension = originalFilename.substring(originalFilename.lastIndexOf("."));
			}

			String fileName = UUID.randomUUID() + extension;

			Path uploadDir = Paths.get("resource/private/documents");
			if (Files.notExists(uploadDir)) {
				Files.createDirectories(uploadDir);
			}

			Path filePath = uploadDir.resolve(fileName);
			Files.copy(
					documentFile.getInputStream(),
					filePath,
					StandardCopyOption.REPLACE_EXISTING
			);

			return fileName;
		} catch (IOException e) {
			log.error("Failed to upload document.", e);

			throw new ApiException(
					HttpStatus.INTERNAL_SERVER_ERROR,
					ErrorCode.DOCUMENT_UPLOAD_FAILED,
					"Failed to upload the document."
			);
		}
	}

	@Override
	public InitData loadInitData() {
		Path dataDir = Paths.get("data");

		try {
			Files.createDirectories(dataDir);
		} catch (IOException e) {
			e.printStackTrace();
		}

		ObjectMapper objectMapper = new ObjectMapper();
		File file = new File("data/init_data.json");

		InitData initData = null;

		if (file.exists()) {
			initData = objectMapper.readValue(file, InitData.class);
		}

		return initData;
	}

	@Override
	public void saveInitData(InitData initData) {
		Path dataDir = Paths.get("data");

		try {
			Files.createDirectories(dataDir);
		} catch (IOException e) {
			e.printStackTrace();
		}

		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.writeValue(
				new File("data/init_data.json"),
				initData
		);
	}

	@Override
	public String createIcon(MultipartFile iconFile) {
		try {
			BufferedImage originalImage =
					ImageIO.read(iconFile.getInputStream());

			if (originalImage == null) {
				throw new ApiException(
						HttpStatus.BAD_REQUEST,
						ErrorCode.INVALID_IMAGE,
						"The uploaded file is not a valid image."
				);
			}

			int width = originalImage.getWidth();
			int height = originalImage.getHeight();

			if (width < 460 || height < 460) {
				throw new ApiException(
						HttpStatus.BAD_REQUEST,
						ErrorCode.INVALID_IMAGE_SIZE,
						"The image must be at least 460x460 pixels."
				);
			}

			String formatName = null;

			try (
					ImageInputStream input =
							ImageIO.createImageInputStream(iconFile.getInputStream())
			) {
				Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

				if (readers.hasNext()) {
					ImageReader reader = readers.next();
					formatName = reader.getFormatName().toLowerCase();
					reader.dispose();
				}
			}

			if (!"png".equals(formatName)
					&& !"jpeg".equals(formatName)
					&& !"jpg".equals(formatName)) {
				throw new ApiException(
						HttpStatus.BAD_REQUEST,
						ErrorCode.INVALID_IMAGE_FORMAT,
						"Only PNG and JPEG images are allowed."
				);
			}

			BufferedImage resizedImage = new BufferedImage(
					460,
					460,
					"png".equals(formatName)
							? BufferedImage.TYPE_INT_ARGB
							: BufferedImage.TYPE_INT_RGB
			);

			Graphics2D graphics = resizedImage.createGraphics();

			graphics.setRenderingHint(
					RenderingHints.KEY_INTERPOLATION,
					RenderingHints.VALUE_INTERPOLATION_BICUBIC
			);

			graphics.setRenderingHint(
					RenderingHints.KEY_RENDERING,
					RenderingHints.VALUE_RENDER_QUALITY
			);

			graphics.setRenderingHint(
					RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON
			);

			graphics.drawImage(
					originalImage,
					0,
					0,
					460,
					460,
					null
			);

			graphics.dispose();

			String extension =
					"png".equals(formatName) ? ".png" : ".jpg";

			String fileName = UUID.randomUUID() + extension;

			Path uploadDir = Paths.get("resource/public/icons");

			if (Files.notExists(uploadDir)) {
				Files.createDirectories(uploadDir);
			}

			Path filePath = uploadDir.resolve(fileName);

			try (OutputStream outputStream = Files.newOutputStream(filePath)) {
				ImageIO.write(
						resizedImage,
						"png".equals(formatName) ? "png" : "jpg",
						outputStream
				);
			}

			return fileName;
		} catch (IOException e) {
			log.error("Failed to upload image.", e);

			throw new ApiException(
					HttpStatus.INTERNAL_SERVER_ERROR,
					ErrorCode.IMAGE_UPLOAD_FAILED,
					"Failed to upload the image."
			);
		}
	}
	
	@Override
	public Set<String> createCommentFile(Set<MultipartFile> files) {
		Set<String> filePaths = new HashSet<>();
		
		for(MultipartFile file : files) {
			try {
				String originalFilename = file.getOriginalFilename();
				String extension = "";

				if (originalFilename != null && originalFilename.contains(".")) {
					extension = originalFilename.substring(originalFilename.lastIndexOf("."));
				}

				String fileName = UUID.randomUUID() + extension;

				Path uploadDir = Paths.get("resource/private/files");
				if (Files.notExists(uploadDir)) {
					Files.createDirectories(uploadDir);
				}

				Path filePath = uploadDir.resolve(fileName);
				Files.copy(
						file.getInputStream(),
						filePath,
						StandardCopyOption.REPLACE_EXISTING
				);

				filePaths.add(fileName);
			} catch (IOException e) {
				log.error("Failed to upload document.", e);

				throw new ApiException(
						HttpStatus.INTERNAL_SERVER_ERROR,
						ErrorCode.DOCUMENT_UPLOAD_FAILED,
						"Failed to upload the document."
				);
			}
		}
		
		return filePaths;
	}
}
