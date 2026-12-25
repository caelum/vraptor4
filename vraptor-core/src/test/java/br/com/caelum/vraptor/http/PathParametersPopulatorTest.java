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
package br.com.caelum.vraptor.http;

import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import br.com.caelum.vraptor.controller.InvalidInputException;
import br.com.caelum.vraptor.converter.Converter;
import br.com.caelum.vraptor.converter.PrimitiveLongConverter;
import br.com.caelum.vraptor.converter.StringConverter;
import br.com.caelum.vraptor.core.Converters;
import br.com.caelum.vraptor.core.DefaultReflectionProvider;
import br.com.caelum.vraptor.validator.Messages;

public class PathParametersPopulatorTest {

	private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

	private @Mock HttpServletRequest request;
	private @Mock Converters converters;
	private @Mock Messages messages;

	private PathParametersPopulator populator;
	private User user;

	@Before
	public void setUp() {
		MockitoAnnotations.initMocks(this);
		when(converters.existsFor(long.class)).thenReturn(true);
		when(converters.to(long.class)).thenReturn(new PrimitiveLongConverter());
		when(converters.existsFor(UUID.class)).thenReturn(true);
		when(converters.to(UUID.class)).thenReturn(new UUIDConverter());

		populator = new PathParametersPopulator(converters, new DefaultReflectionProvider(), request, messages);

		user = new User();
		user.accountId = 1;
		user.version = 2;
	}

	@Test
	public void shouldSetOnlyTheFieldInThePath() {
		populate("user.accountId", "42");

		assertThat(user.accountId, is(42L));
		assertThat(user.version, is(2L));
	}

	@Test
	public void shouldSetInheritedFieldWithTheTypeOfTheSubclass() {
		populate("user.id", ID.toString());
		assertThat(user.getId(), is(ID));
	}

	@Test
	public void shouldUseSetterIfThereIsNoSuchField() {
		populate("user.revision", "42");
		assertThat(user.version, is(42L));
	}

	@Test
	public void shouldPreferSetterWithTheTypeOfTheField() {
		when(converters.existsFor(String.class)).thenReturn(true);
		when(converters.to(String.class)).thenReturn(new StringConverter());

		populate("user.code", "abc");
		assertThat(user.code, is("ABC"));

		populate("user.name", "abc");
		assertThat("the setter has another type", user.name, is("abc"));
	}

	@Test
	public void shouldNotSetStaticFields() {
		populate("user.count", "42");
		assertThat(User.count, is(0L));
	}

	@Test
	public void shouldNotCreateNestedObjectsForNothing() {
		populate("user.address.missing", "42");
		assertThat(user.address, nullValue());
	}

	@Test
	public void shouldKeepTheOtherFieldsOfNestedObjects() {
		user.address = new Address();
		user.address.number = 3;
		populate("user.address.cityId", "42");

		assertThat(user.address.cityId, is(42L));
		assertThat(user.address.number, is(3L));
	}

	@Test
	public void shouldCreateMissingNestedObjects() {
		populate("user.address.cityId", "42");
		assertThat(user.address.cityId, is(42L));
	}

	@Test
	public void shouldRejectInvalidValues() {
		try {
			populate("user.accountId", "99999999999999999999");
			fail("should reject the value");
		} catch (InvalidInputException e) {
			assertThat(e.getMessage(), is("Invalid value for user.accountId"));
			verify(messages).handleErrors();
		}
	}

	@Test
	public void shouldIgnoreRequestAttributesWithTheSameName() {
		when(request.getAttribute("accountId")).thenReturn(7L);
		populate("user.accountId", "42");

		assertThat(user.accountId, is(42L));
	}

	@Test
	public void shouldIgnoreParametersThatAreNotFromTheObject() {
		populate("username.accountId", "42");
		assertThat(user.accountId, is(1L));

		populate("user.missing", "42");
		populate("user.address", "42");
		populate("user.contact.id", "42");
	}

	@Test
	public void shouldIgnoreParametersThatAreNotInThePath() {
		when(request.getParameter("user.accountId")).thenReturn("42");
		populator.populate("user", user);

		assertThat(user.accountId, is(1L));
	}

	private void populate(String parameter, String value) {
		when(request.getAttribute(PathParameters.class.getName())).thenReturn(asList(parameter));
		when(request.getParameter(parameter)).thenReturn(value);
		populator.populate("user", user);
	}

	static class Entity<T> {
		private T id;

		public T getId() {
			return id;
		}
	}

	static class User extends Entity<UUID> {
		private long accountId;
		private long version;
		private Address address;
		private Contact contact;

		private String code;
		private String name;
		private static long count;

		public void setRevision(long revision) {
			this.version = revision;
		}

		public void setCode(String code) {
			this.code = code.toUpperCase();
		}

		public void setName(Long name) {
			throw new UnsupportedOperationException();
		}
	}

	static class Address {
		private long number;
		private long cityId;
	}

	interface Contact {
	}

	private static class UUIDConverter implements Converter<UUID> {
		@Override
		public UUID convert(String value, Class<? extends UUID> type) {
			return UUID.fromString(value);
		}
	}
}
