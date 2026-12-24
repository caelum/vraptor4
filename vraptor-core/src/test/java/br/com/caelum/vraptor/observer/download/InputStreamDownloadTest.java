/***
 * Copyright (c) 2009 Caelum - www.caelum.com.br/opensource All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package br.com.caelum.vraptor.observer.download;

import static br.com.caelum.vraptor.observer.download.InputStreamDownload.contentDisposition;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;
import javax.servlet.http.HttpServletResponse;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import br.com.caelum.vraptor.observer.download.InputStreamDownload;

public class InputStreamDownloadTest {

	@Rule
	public ExpectedException thrown = ExpectedException.none();

	private InputStream inputStream;
	private byte[] bytes;
	private @Mock HttpServletResponse response;
	private ServletOutputStream socketStream;
	private ByteArrayOutputStream outputStream;

	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
		
		bytes = new byte[] { (byte) 0x0 };
		inputStream = new ByteArrayInputStream(bytes);
		outputStream = new ByteArrayOutputStream();

		socketStream = new ServletOutputStream() {
			@Override
			public void write(int b) throws IOException {
				outputStream.write(b);
			}

			@Override
			public boolean isReady() {
				return false;
			}

			@Override
			public void setWriteListener(WriteListener writeListener) {
			}
		};

		when(response.getOutputStream()).thenReturn(socketStream);
	}

	@Test
	public void shouldFlushWholeStreamToHttpResponse() throws IOException {
		InputStreamDownload fd = new InputStreamDownload(inputStream, "type", "x.txt");
		fd.write(response);
		
		assertArrayEquals(bytes, outputStream.toByteArray());
	}

	@Test
	public void shouldUseHeadersToHttpResponse() throws IOException {
		InputStreamDownload fd = new InputStreamDownload(inputStream, "type", "x.txt");
		fd.write(response);

		verify(response).setHeader("Content-type", "type");
		assertArrayEquals(bytes, outputStream.toByteArray());
	}

	@Test
	public void builderShouldThrowsExceptionIfInputStreamIsNull() throws Exception {
		thrown.expect(NullPointerException.class);

		DownloadBuilder.of((InputStream) null).build();
	}

	@Test
	public void testConstructWithDownloadBuilder() throws Exception {
		Download fd = DownloadBuilder.of(inputStream).withFileName("file.txt")
				.withSize(bytes.length)
				.withContentType("text/plain").downloadable().build();
		fd.write(response);

		verify(response).setHeader("Content-Length", String.valueOf(bytes.length));
		verify(response).setHeader("Content-disposition", "attachment; filename=\"file.txt\"");
	}

	/**
	 * @bug #1103
	 */
	@Test
	public void shouldQuoteAndEncodeFileNames() throws Exception {
		assertEquals("inline; filename=\"my report;v2.pdf\"", contentDisposition("inline", "my report;v2.pdf"));
		assertEquals("inline; filename=\"a\\\"b\\\\c.txt\"", contentDisposition("inline", "a\"b\\c.txt"));
		assertEquals("inline; filename=\"a.txtX-Header: b\"", contentDisposition("inline", "a.txt\r\nX-Header: b"));
		assertEquals("inline; filename=\"relat_rio (1).pdf\"; filename*=UTF-8''relat%C3%B3rio%20%281%29.pdf",
				contentDisposition("inline", "relatório (1).pdf"));
		assertEquals("inline; filename=\"_,=.txt\"; filename*=UTF-8''%C3%A7%2C%3D.txt", contentDisposition("inline", "ç,=.txt"));
		assertEquals("inline", contentDisposition("inline", null));
	}

	/**
	 * @bug #1070
	 */
	@Test
	public void inputStreamNeedBeClosedWhenTheClientAborts() throws Exception {
		InputStream streamMocked = spy(inputStream);
		when(response.getOutputStream()).thenThrow(new IOException("client aborted"));

		try {
			new InputStreamDownload(streamMocked, "type", "x.txt").write(response);
			fail("Should throw the exception");
		} catch (IOException e) {
			verify(streamMocked).close();
		}
	}

	@Test
	public void inputStreamNeedBeClosed() throws Exception {
		InputStream streamMocked = spy(inputStream);

		InputStreamDownload fd = new InputStreamDownload(streamMocked, "type", "x.txt");
		fd.write(response);

		verify(streamMocked,times(1)).close();
	}
}
