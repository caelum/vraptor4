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

package br.com.caelum.gson;

import static org.hamcrest.Matchers.is;
import static org.jboss.shrinkwrap.api.asset.EmptyAsset.INSTANCE;
import static org.junit.Assert.assertThat;

import java.lang.reflect.Type;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Priority;
import javax.enterprise.context.Dependent;
import javax.enterprise.inject.Alternative;
import javax.enterprise.inject.Instance;
import javax.enterprise.inject.Specializes;
import javax.inject.Inject;
import javax.interceptor.Interceptor;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.Test;
import org.junit.runner.RunWith;

import br.com.caelum.vraptor.serialization.gson.CalendarGsonConverter;
import br.com.caelum.vraptor.serialization.gson.GsonBuilderWrapper;
import br.com.caelum.vraptor.serialization.gson.GsonSerializerBuilder;
import br.com.caelum.vraptor.validator.SimpleMessage;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

/**
 * Converters of the application and the bundled ones need to work together. The converters below are outside
 * br.com.caelum.vraptor because other tests deploy that whole package.
 *
 * @bug #1137, #1084 and #1027
 */
@RunWith(Arquillian.class)
public class CustomGsonConvertersTest {

	@Inject private GsonBuilderWrapper builder;
	@Inject private Instance<GsonBuilderWrapper> builders;

	@Deployment
	public static WebArchive createDeployment() {
		return ShrinkWrap
			.create(WebArchive.class)
				.addPackages(true, "br.com.caelum.vraptor")
				.addClasses(Money.class, MoneySerializer.class, YearSerializer.class, YearCalendarConverter.class)
				.addClasses(Color.class, ColorSerializer.class, AlternativeColorSerializer.class)
			.addAsManifestResource(INSTANCE, "beans.xml");
	}

	@Test
	public void shouldUseConverterWithoutPriority() {
		assertThat(builder.create().toJson(new Money()), is("\"R$ 10\""));
	}

	@Test
	public void shouldPreferConverterFromTheApplicationAndKeepTheBundledDeserializer() {
		Date date = new GregorianCalendar(2018, Calendar.SEPTEMBER, 26).getTime();

		assertThat(builder.create().toJson(date), is("2018"));
		assertThat(builder.create().fromJson("\"2018-09-26T00:00:00-0300\"", Date.class), is(new Date(1537930800000L)));
	}

	@Test
	public void shouldFindTheTypeOfASpecializedConverter() {
		assertThat(builder.create().toJson(new GregorianCalendar(2018, Calendar.SEPTEMBER, 26)), is("\"year 2018\""));
	}

	@Test
	public void shouldKeepBundledConverters() {
		assertThat(builder.create().toJson(new SimpleMessage("name", "is required")),
				is("{\"category\":\"name\",\"message\":\"is required\"}"));
	}

	@Test
	public void shouldPreferAnAlternativeEvenWithLowPriority() {
		assertThat(builder.create().toJson(new Color()), is("\"alternative\""));
	}

	@Test
	public void shouldDestroyConvertersWithTheBuilder() {
		AlternativeColorSerializer.alive = 0;

		GsonBuilderWrapper disposable = builders.get();
		disposable.create();
		assertThat(AlternativeColorSerializer.alive, is(1));

		builders.destroy(disposable);
		assertThat(AlternativeColorSerializer.alive, is(0));
	}

	public static class Money {
	}

	public static class Color {
	}

	@Dependent
	public static class ColorSerializer implements JsonSerializer<Color> {
		@Override
		public JsonElement serialize(Color src, Type type, JsonSerializationContext context) {
			return new JsonPrimitive("plain");
		}
	}

	@Dependent
	@Alternative
	@Priority(Interceptor.Priority.LIBRARY_BEFORE + 10)
	public static class AlternativeColorSerializer implements JsonSerializer<Color> {

		static int alive;

		/** A converter can depend on the builder that uses it. */
		@Inject private GsonSerializerBuilder builder;

		@PostConstruct
		void created() {
			alive++;
		}

		@PreDestroy
		void destroyed() {
			alive--;
		}

		@Override
		public JsonElement serialize(Color src, Type type, JsonSerializationContext context) {
			return new JsonPrimitive("alternative");
		}
	}

	@Dependent
	public static class MoneySerializer implements JsonSerializer<Money> {
		@Override
		public JsonElement serialize(Money src, Type type, JsonSerializationContext context) {
			return new JsonPrimitive("R$ 10");
		}
	}

	@Dependent
	@Alternative
	@Priority(Interceptor.Priority.APPLICATION)
	public static class YearSerializer implements JsonSerializer<Date> {
		@Override
		public JsonElement serialize(Date src, Type type, JsonSerializationContext context) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(src);
			return new JsonPrimitive(calendar.get(Calendar.YEAR));
		}
	}

	@Dependent
	@Specializes
	public static class YearCalendarConverter extends CalendarGsonConverter {
		@Override
		public JsonElement serialize(Calendar src, Type type, JsonSerializationContext context) {
			return new JsonPrimitive("year " + src.get(Calendar.YEAR));
		}
	}
}
