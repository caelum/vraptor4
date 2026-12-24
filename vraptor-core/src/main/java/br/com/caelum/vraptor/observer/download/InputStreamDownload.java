/***
 * Copyright (c) 2009 Caelum - www.caelum.com.br/opensource
 * All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * 	http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package br.com.caelum.vraptor.observer.download;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import javax.enterprise.inject.Vetoed;
import javax.servlet.http.HttpServletResponse;

import com.google.common.base.CharMatcher;
import com.google.common.io.ByteStreams;
import com.google.common.net.PercentEscaper;

/**
 * Handles download by reading from a input stream byte by byte.
 *
 * @author filipesabella
 * @author Paulo Silveira
 *
 * @see ByteArrayDownload
 * @see FileDownload
 */
@Vetoed
public class InputStreamDownload implements Download {
	/** Keeps only the characters that RFC 8187 allows. */
	private static final PercentEscaper FILE_NAME_ESCAPER = new PercentEscaper("!#$&+-.^_`|~", false);

	private final InputStream stream;
	private final String contentType;
	private final String fileName;
	private final boolean doDownload;
	private final long size;

	public InputStreamDownload(InputStream input, String contentType, String fileName) {
		this(input, contentType, fileName, false, 0);
	}

	public InputStreamDownload(InputStream input, String contentType, String fileName, boolean doDownload, long size) {
		this.stream = input;
		this.size = size;
		this.contentType = contentType;
		this.fileName = fileName;
		this.doDownload = doDownload;
	}

	@Override
	public void write(HttpServletResponse response) throws IOException {
		try (InputStream in = stream) {
			writeDetails(response);

			OutputStream out = response.getOutputStream();
			ByteStreams.copy(in, out);
		}
	}

	/**
	 * Quotes the file name, as browsers cut unquoted names at the first space. Names that aren't ASCII are
	 * also sent encoded, as defined by RFC 6266 and RFC 8187.
	 */
	static String contentDisposition(String type, String fileName) {
		if (fileName == null) {
			return type;
		}

		String name = CharMatcher.javaIsoControl().removeFrom(fileName);
		String ascii = CharMatcher.ascii().negate().replaceFrom(name, '_').replace("\\", "\\\\").replace("\"", "\\\"");
		String disposition = type + "; filename=\"" + ascii + "\"";

		if (CharMatcher.ascii().matchesAllOf(name)) {
			return disposition;
		}
		return disposition + "; filename*=UTF-8''" + FILE_NAME_ESCAPER.escape(name);
	}

	void writeDetails(HttpServletResponse response) {
		if (contentType != null) {
			response.setHeader("Content-disposition", contentDisposition(doDownload ? "attachment" : "inline", fileName));
			response.setHeader("Content-type", contentType);
		}
		
		if (size > 0) {
			response.setHeader("Content-Length", Long.toString(size));
		}
	}
}
