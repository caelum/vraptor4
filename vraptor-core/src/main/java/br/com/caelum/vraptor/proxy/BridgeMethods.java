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
package br.com.caelum.vraptor.proxy;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Arrays;

import javax.enterprise.inject.Vetoed;

import com.google.common.reflect.TypeToken;

/**
 * Finds the real method behind the bridges that javac adds to a public class for the methods that it inherits from a
 * non-public class. Java 11 and newer also add them for generic methods, such as <code>save(T)</code>.
 *
 * @since 4.3.0
 */
@Vetoed
public final class BridgeMethods {

	private BridgeMethods() {
	}

	/**
	 * Returns the inherited method if the given one is only a bridge to it. Otherwise returns the given method, even if
	 * it is a bridge to another method of its own class.
	 */
	public static Method inheritedMethod(Method method) {
		if (!method.isBridge()) {
			return method;
		}

		Class<?> type = method.getDeclaringClass();
		Method inherited = findInherited(method, type.getSuperclass());
		return inherited == null || isOverridden(inherited, type) ? method : inherited;
	}

	/**
	 * Says if the subclass makes the types of an inherited method more specific. For example, <code>save(T)</code>
	 * becomes <code>save(Client)</code> in a subclass of <code>Base&lt;Client&gt;</code>.
	 */
	public static boolean hasMoreSpecificTypes(Method inherited, Class<?> subclass) {
		return !Arrays.equals(parameterTypes(inherited, subclass), inherited.getParameterTypes())
			|| !rawType(inherited.getGenericReturnType(), subclass).equals(inherited.getReturnType());
	}

	private static Method findInherited(Method bridge, Class<?> type) {
		if (type == null) {
			return null;
		}

		for (Method method : type.getDeclaredMethods()) {
			if (!method.isBridge() && method.getName().equals(bridge.getName())
					&& method.getReturnType().equals(bridge.getReturnType())
					&& Arrays.equals(method.getParameterTypes(), bridge.getParameterTypes())) {
				return method;
			}
		}
		return findInherited(bridge, type.getSuperclass());
	}

	private static boolean isOverridden(Method inherited, Class<?> type) {
		Class<?>[] parameterTypes = parameterTypes(inherited, type);
		for (Method method : type.getDeclaredMethods()) {
			if (!method.isBridge() && method.getName().equals(inherited.getName())
					&& Arrays.equals(method.getParameterTypes(), parameterTypes)) {
				return true;
			}
		}
		return false;
	}

	private static Class<?>[] parameterTypes(Method method, Class<?> subclass) {
		Type[] types = method.getGenericParameterTypes();
		Class<?>[] rawTypes = new Class<?>[types.length];
		for (int i = 0; i < types.length; i++) {
			rawTypes[i] = rawType(types[i], subclass);
		}
		return rawTypes;
	}

	private static Class<?> rawType(Type type, Class<?> subclass) {
		return TypeToken.of(subclass).resolveType(type).getRawType();
	}
}
