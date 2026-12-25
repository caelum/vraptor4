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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.caelum.vraptor.controller.InvalidInputException;
import br.com.caelum.vraptor.converter.ConversionException;
import br.com.caelum.vraptor.core.Converters;
import br.com.caelum.vraptor.core.ReflectionProvider;
import br.com.caelum.vraptor.util.StringUtils;
import br.com.caelum.vraptor.validator.Messages;

import com.google.common.reflect.TypeToken;

/**
 * Sets the parameters of the path on an object that was deserialized from the body of the request, even if the body also
 * has them. The object doesn't need setters: without them the fields are set directly, as the deserializers do.
 *
 * @since 4.3.0
 */
@Dependent
public class PathParametersPopulator {

	private static final Logger logger = LoggerFactory.getLogger(PathParametersPopulator.class);

	private final Converters converters;
	private final ReflectionProvider reflectionProvider;
	private final HttpServletRequest request;
	private final Messages messages;

	/**
	 * @deprecated CDI eyes only
	 */
	protected PathParametersPopulator() {
		this(null, null, null, null);
	}

	@Inject
	public PathParametersPopulator(Converters converters, ReflectionProvider reflectionProvider, HttpServletRequest request,
			Messages messages) {
		this.converters = converters;
		this.reflectionProvider = reflectionProvider;
		this.request = request;
		this.messages = messages;
	}

	/**
	 * Sets the parameters that belong to the object. For example, <code>user.account.id</code> sets the property
	 * <code>account.id</code> of the object named <code>user</code>.
	 *
	 * @throws InvalidInputException if a value can't be converted to the type of the property
	 */
	public void populate(String name, Object object) {
		for (String parameter : PathParameters.getNames(request)) {
			if (parameter.startsWith(name + ".") && !setValue(object, parameter.substring(name.length() + 1), parameter)) {
				logger.warn("Ignoring the path parameter {}, because it can't be set on {}", parameter, object.getClass());
			}
		}
	}

	private boolean setValue(Object object, String path, String parameter) {
		int dot = path.indexOf('.');
		Property property = new Property(object, dot < 0 ? path : path.substring(0, dot));
		if (!property.exists()) {
			return false;
		}
		return dot < 0 ? setConverted(property, parameter) : setInChild(property, path.substring(dot + 1), parameter);
	}

	private boolean setConverted(Property property, String parameter) {
		if (!converters.existsFor(property.getType())) {
			return false;
		}
		property.set(convert(parameter, property.getType()));
		return true;
	}

	private boolean setInChild(Property property, String path, String parameter) {
		Object child = property.get();
		if (child != null) {
			return setValue(child, path, parameter);
		}

		child = property.create();
		if (child == null || !setValue(child, path, parameter)) {
			return false;
		}
		property.set(child);
		return true;
	}

	private <T> T convert(String parameter, Class<T> type) {
		try {
			return converters.to(type).convert(request.getParameter(parameter), type);
		} catch (ConversionException e) {
			messages.handleErrors(); // the request is rejected, even if ParametersInstantiator already added the same error
			throw new InvalidInputException("Invalid value for " + parameter, e);
		}
	}

	private class Property {

		private final Object object;
		private final Field field;
		private final Method setter;

		Property(Object object, String name) {
			this.object = object;
			this.field = findField(name);
			this.setter = findSetter(name);
		}

		private Field findField(String name) {
			Field found = reflectionProvider.getField(object.getClass(), name);
			return found == null || Modifier.isStatic(found.getModifiers()) ? null : found;
		}

		/**
		 * If there is a field, the setter must have the same type.
		 */
		private Method findSetter(String name) {
			for (Method method : reflectionProvider.getMethodsFor(object.getClass())) {
				if (method.getName().equals("set" + StringUtils.capitalize(name)) && method.getParameterTypes().length == 1
						&& !method.isBridge() && !Modifier.isStatic(method.getModifiers())
						&& (field == null || typeOf(method).equals(typeOf(field)))) {
					return method;
				}
			}
			return null;
		}

		boolean exists() {
			return field != null || setter != null;
		}

		Class<?> getType() {
			return field == null ? typeOf(setter) : typeOf(field);
		}

		private Class<?> typeOf(Field field) {
			return rawType(field.getGenericType());
		}

		private Class<?> typeOf(Method setter) {
			return rawType(setter.getGenericParameterTypes()[0]);
		}

		private Class<?> rawType(Type type) {
			return TypeToken.of(object.getClass()).resolveType(type).getRawType();
		}

		void set(Object value) {
			if (setter != null) {
				reflectionProvider.invoke(object, setter, value);
				return;
			}
			try {
				field.setAccessible(true);
				field.set(object, value);
			} catch (IllegalAccessException e) {
				throw new InvalidParameterException("Unable to set " + field, e);
			}
		}

		Object get() {
			if (field == null) {
				return null;
			}
			try {
				field.setAccessible(true);
				return field.get(object);
			} catch (IllegalAccessException e) {
				throw new InvalidParameterException("Unable to read " + field, e);
			}
		}

		/**
		 * Returns null if the type doesn't have a constructor without arguments.
		 */
		Object create() {
			try {
				Constructor<?> constructor = getType().getDeclaredConstructor();
				constructor.setAccessible(true);
				return constructor.newInstance();
			} catch (ReflectiveOperationException e) {
				logger.debug("Unable to create a {}", getType(), e);
				return null;
			}
		}
	}
}
