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
package br.com.caelum.vraptor.serialization;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import javax.enterprise.inject.Vetoed;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;

/**
 * Reads and writes a {@link Calendar} using the ISO8601 format, as <code>javax.xml.bind.DatatypeConverter</code> does,
 * which doesn't exist anymore since Java 11.
 *
 * @since 4.3.0
 */
@Vetoed
public final class ISO8601Calendar {

	private static final DatatypeFactory FACTORY = createFactory();

	private ISO8601Calendar() {
	}

	/**
	 * Accepts a date, a time or both, with or without time zone.
	 *
	 * @throws IllegalArgumentException if the value isn't in the ISO8601 format
	 */
	public static Calendar parse(String value) {
		return FACTORY.newXMLGregorianCalendar(value.trim()).toGregorianCalendar();
	}

	/**
	 * Writes date, time and time zone, and also the milliseconds if there are any.
	 */
	public static String format(Calendar calendar) {
		boolean hasMillis = calendar.get(Calendar.MILLISECOND) != 0;
		String pattern = hasMillis ? "yyyy-MM-dd'T'HH:mm:ss.SSSXXX" : "yyyy-MM-dd'T'HH:mm:ssXXX";

		SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.ENGLISH);
		format.setCalendar((Calendar) calendar.clone());
		return format.format(calendar.getTime());
	}

	private static DatatypeFactory createFactory() {
		try {
			return DatatypeFactory.newInstance();
		} catch (DatatypeConfigurationException e) {
			throw new IllegalStateException(e);
		}
	}
}
