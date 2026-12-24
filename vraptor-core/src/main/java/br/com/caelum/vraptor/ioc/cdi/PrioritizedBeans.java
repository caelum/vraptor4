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

package br.com.caelum.vraptor.ioc.cdi;

import static java.util.Comparator.comparing;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PreDestroy;
import javax.annotation.Priority;
import javax.enterprise.context.Dependent;
import javax.enterprise.context.spi.CreationalContext;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.spi.Bean;
import javax.enterprise.inject.spi.BeanManager;
import javax.enterprise.util.AnnotationLiteral;
import javax.inject.Inject;
import javax.interceptor.Interceptor;

/**
 * Finds all enabled beans of some types, leaving the ones that should win for last: first the components
 * bundled with VRaptor, then the ones from the application and then its alternatives, by ascending
 * {@link Priority}.
 *
 * <p>An {@code @Any Instance} isn't enough for that. When one of the beans is an alternative with a priority,
 * CDI gives us only the beans with the highest priority and hides all the others.</p>
 */
@Dependent
public class PrioritizedBeans {

	private static final String BUNDLED_PACKAGE = "br.com.caelum.vraptor.serialization.";

	private final BeanManager beanManager;
	private final CreationalContext<?> creationalContext;

	@Inject
	public PrioritizedBeans(BeanManager beanManager) {
		this.beanManager = beanManager;
		this.creationalContext = beanManager.createCreationalContext(null);
	}

	/**
	 * Destroys the dependent instances together with the object that asked for them.
	 */
	@PreDestroy
	void release() {
		creationalContext.release();
	}

	/**
	 * Returns one instance for each bean that has at least one of the types.
	 */
	public List<Object> instancesOf(Type... types) {
		Map<Bean<?>, Type> beans = new LinkedHashMap<>();
		for (Type type : types) {
			for (Bean<?> bean : beanManager.getBeans(type, new AnyLiteral())) {
				beans.putIfAbsent(bean, type);
			}
		}

		List<Entry<Bean<?>, Type>> sorted = new ArrayList<>(beans.entrySet());
		sorted.sort(comparing((Entry<Bean<?>, Type> entry) -> !isBundled(entry.getKey()))
				.thenComparing(entry -> entry.getKey().isAlternative())
				.thenComparing(entry -> priorityOf(entry.getKey()))
				.thenComparing(entry -> entry.getKey().getBeanClass().getName()));

		List<Object> instances = new ArrayList<>();
		for (Entry<Bean<?>, Type> entry : sorted) {
			instances.add(beanManager.getReference(entry.getKey(), entry.getValue(), creationalContext));
		}
		return instances;
	}

	private static boolean isBundled(Bean<?> bean) {
		return bean.getBeanClass().getName().startsWith(BUNDLED_PACKAGE);
	}

	private static int priorityOf(Bean<?> bean) {
		Priority priority = bean.getBeanClass().getAnnotation(Priority.class);
		return priority == null ? Interceptor.Priority.APPLICATION : priority.value();
	}

	private static class AnyLiteral extends AnnotationLiteral<Any> implements Any {
		private static final long serialVersionUID = 1L;
	}
}
