package org.elide.events.application.rest;

import java.io.IOException;

import org.elide.events.security.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

/* The type of an upload is read from its first bytes, never trusted from the browser. */
final class Uploads {
	static final class Upload {
		final byte[] data;
		final String contentType;

		Upload(byte[] data, String contentType) {
			this.data = data;
			this.contentType = contentType;
		}
	}

	static Upload read(MultipartFile file, int maxBytes, boolean allowPdf) {
		try {
			if (file == null || file.isEmpty() || file.getSize() > maxBytes)
				throw new ApiException(HttpStatus.BAD_REQUEST, "The file is empty or larger than " + maxBytes / 1_000_000 + " MB");
			byte[] d = file.getBytes();
			String type = null;
			if (starts(d, 0, 0xFF, 0xD8, 0xFF))
				type = "image/jpeg";
			else if (starts(d, 0, 0x89, 'P', 'N', 'G'))
				type = "image/png";
			else if (starts(d, 0, 'R', 'I', 'F', 'F') && starts(d, 8, 'W', 'E', 'B', 'P'))
				type = "image/webp";
			else if (allowPdf && starts(d, 0, '%', 'P', 'D', 'F'))
				type = "application/pdf";
			if (type == null)
				throw new ApiException(HttpStatus.BAD_REQUEST, "Only JPEG, PNG, WEBP" + (allowPdf ? " or PDF" : "") + " files are accepted");
			return new Upload(d, type);
		} catch (IOException e) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "The file could not be read");
		}
	}

	private static boolean starts(byte[] data, int offset, int... signature) {
		if (data.length < offset + signature.length)
			return false;
		for (int i = 0; i < signature.length; i++)
			if (data[offset + i] != (byte) signature[i])
				return false;
		return true;
	}
}
