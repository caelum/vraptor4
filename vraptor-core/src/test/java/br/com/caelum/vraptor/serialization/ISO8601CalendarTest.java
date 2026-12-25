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

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.Test;

public class ISO8601CalendarTest {

	@Test
	public void shouldFormatWithOffset() {
		assertThat(ISO8601Calendar.format(calendar("GMT-03:00", 0)), is("2018-06-12T10:22:02-03:00"));
		assertThat(ISO8601Calendar.format(calendar("GMT+05:30", 0)), is("2018-06-12T10:22:02+05:30"));
	}

	@Test
	public void shouldFormatUtcAsZ() {
		assertThat(ISO8601Calendar.format(calendar("UTC", 0)), is("2018-06-12T10:22:02Z"));
	}

	@Test
	public void shouldFormatMillisecondsOnlyIfThereAreAny() {
		assertThat(ISO8601Calendar.format(calendar("UTC", 7)), is("2018-06-12T10:22:02.007Z"));
	}

	@Test
	public void shouldNotDependOnDefaultLocale() {
		Locale defaultLocale = Locale.getDefault();
		Locale.setDefault(Locale.forLanguageTag("th-TH-u-nu-thai"));
		try {
			assertThat(ISO8601Calendar.format(calendar("UTC", 0)), is("2018-06-12T10:22:02Z"));
		} finally {
			Locale.setDefault(defaultLocale);
		}
	}

	@Test
	public void shouldNotChangeTheCalendar() {
		Calendar calendar = calendar("GMT-03:00", 7);
		Calendar copy = (Calendar) calendar.clone();
		ISO8601Calendar.format(calendar);
		assertThat(calendar, is(copy));
	}

	@Test
	public void shouldParseWhatItFormats() {
		Calendar calendar = calendar("GMT-03:00", 7);
		assertThat(ISO8601Calendar.parse(ISO8601Calendar.format(calendar)).getTime(), is(calendar.getTime()));
	}

	@Test
	public void shouldParseDateOnlyIgnoringSpaces() {
		Calendar parsed = ISO8601Calendar.parse(" 2018-06-12Z ");
		assertThat(ISO8601Calendar.format(parsed), is("2018-06-12T00:00:00Z"));
	}

	@Test(expected = IllegalArgumentException.class)
	public void shouldRejectOtherFormats() {
		ISO8601Calendar.parse("12/06/2018");
	}

	private Calendar calendar(String timeZone, int millis) {
		Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone(timeZone), Locale.ENGLISH);
		calendar.clear();
		calendar.set(2018, Calendar.JUNE, 12, 10, 22, 2);
		calendar.set(Calendar.MILLISECOND, millis);
		return calendar;
	}
}
