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

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

import java.lang.reflect.Method;
import java.util.List;

import org.junit.Test;

public class BridgeMethodsTest {

	@Test
	public void shouldFindMethodInheritedFromNonPublicClass() throws Exception {
		assertThat(BridgeMethods.inheritedMethod(Child.class.getMethod("plain")), is(Base.class.getMethod("plain")));
		assertThat(BridgeMethods.inheritedMethod(Child.class.getMethod("save", Object.class)), is(baseMethod("save", Object.class)));
		assertThat(BridgeMethods.inheritedMethod(GrandChild.class.getMethod("plain")), is(Base.class.getMethod("plain")));
	}

	@Test
	public void shouldKeepBridgeToMethodOfTheSameClass() throws Exception {
		Method bridge = Overrider.class.getMethod("save", Object.class);
		assertThat(bridge.isBridge(), is(true));
		assertThat(BridgeMethods.inheritedMethod(bridge), is(bridge));
	}

	@Test
	public void shouldNotTakeAnOverloadForAnOverride() throws Exception {
		Method bridge = Overloader.class.getMethod("save", Object.class);
		assertThat(BridgeMethods.inheritedMethod(bridge), is(baseMethod("save", Object.class)));
	}

	@Test
	public void shouldKeepMethodsThatAreNotBridges() throws Exception {
		Method method = Overrider.class.getMethod("save", String.class);
		assertThat(BridgeMethods.inheritedMethod(method), is(method));
	}

	@Test
	public void shouldKnowIfSubclassHasMoreSpecificTypes() throws Exception {
		assertThat(BridgeMethods.hasMoreSpecificTypes(baseMethod("save", Object.class), Child.class), is(true));
		assertThat(BridgeMethods.hasMoreSpecificTypes(baseMethod("find", Long.class), Child.class), is(true));
		assertThat(BridgeMethods.hasMoreSpecificTypes(baseMethod("saveAll", Object[].class), Child.class), is(true));

		assertThat(BridgeMethods.hasMoreSpecificTypes(baseMethod("plain"), Child.class), is(false));
		assertThat(BridgeMethods.hasMoreSpecificTypes(baseMethod("list"), Child.class), is(false));
		assertThat(BridgeMethods.hasMoreSpecificTypes(baseMethod("save", Object.class), Base.class), is(false));
	}

	private Method baseMethod(String name, Class<?>... types) throws Exception {
		return Base.class.getDeclaredMethod(name, types);
	}

	static class Base<T> {
		public void save(T t) { }
		public void saveAll(T[] t) { }
		public T find(Long id) { return null; }
		public List<T> list() { return null; }
		public void plain() { }
	}

	public static class Child extends Base<String> { }

	public static class GrandChild extends Child { }

	public static class Overrider extends Base<String> {
		@Override
		public void save(String s) { }
	}

	public static class Overloader extends Base<String> {
		public void save(Integer i) { }
	}
}
