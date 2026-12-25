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

import java.util.Collection;
import java.util.Collections;

import javax.enterprise.inject.Vetoed;
import javax.servlet.http.HttpServletRequest;

/**
 * Knows which request parameters come from the path of the route, such as <code>user.id</code> in
 * <code>/users/{user.id}</code>.
 *
 * @since 4.3.0
 */
@Vetoed
public final class PathParameters {

	private static final String ATTRIBUTE = PathParameters.class.getName();

	private PathParameters() {
	}

	public static void setNames(HttpServletRequest request, Collection<String> names) {
		request.setAttribute(ATTRIBUTE, names);
	}

	@SuppressWarnings("unchecked")
	public static Collection<String> getNames(HttpServletRequest request) {
		Collection<String> names = (Collection<String>) request.getAttribute(ATTRIBUTE);
		return names == null ? Collections.<String>emptyList() : names;
	}
}
