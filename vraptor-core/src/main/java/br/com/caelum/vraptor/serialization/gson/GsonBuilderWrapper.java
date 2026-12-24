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
package br.com.caelum.vraptor.serialization.gson;

import static br.com.caelum.vraptor.proxy.CDIProxies.extractRawTypeIfPossible;
import static java.util.Collections.singletonList;

import java.lang.reflect.Type;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.enterprise.context.Dependent;
import javax.enterprise.inject.Instance;
import javax.inject.Inject;

import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;
import com.google.common.reflect.TypeToken;
import com.google.gson.ExclusionStrategy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;

import br.com.caelum.vraptor.core.ReflectionProvider;
import br.com.caelum.vraptor.ioc.cdi.PrioritizedBeans;
import br.com.caelum.vraptor.serialization.Serializee;

/**
 * Builder Wrapper for JSON using GSON.
 * 
 * @author Rafael Dipold
 */
@Dependent
public class GsonBuilderWrapper implements GsonSerializerBuilder, GsonDeserializerBuilder {
	
	private static final Type SERIALIZERS = new TypeToken<JsonSerializer<?>>() {}.getType();
	private static final Type DESERIALIZERS = new TypeToken<JsonDeserializer<?>>() {}.getType();

	private final GsonBuilder builder = new GsonBuilder();
	private boolean withoutRoot;
	private String alias;
	private final List<ExclusionStrategy> exclusions;
	
	private final Serializee serializee;
	private final Iterable<?> adapters;

	@Inject
	public GsonBuilderWrapper(PrioritizedBeans beans, Serializee serializee, ReflectionProvider reflectionProvider) {
		// lazy, because a converter may also inject this class
		this(() -> beans.instancesOf(SERIALIZERS, DESERIALIZERS).iterator(), serializee, reflectionProvider);
	}

	public GsonBuilderWrapper(Instance<JsonSerializer<?>> jsonSerializers, Instance<JsonDeserializer<?>> jsonDeserializers,
			Serializee serializee, ReflectionProvider reflectionProvider) {
		this(Iterables.concat(jsonSerializers, jsonDeserializers), serializee, reflectionProvider);
	}

	private GsonBuilderWrapper(Iterable<?> adapters, Serializee serializee, ReflectionProvider reflectionProvider) {
		this.adapters = adapters;
		this.serializee = serializee;
		ExclusionStrategy exclusion = new Exclusions(serializee, reflectionProvider);
		exclusions = singletonList(exclusion);
	}

	@Override
	public Gson create() {
		Set<Object> registered = Sets.newIdentityHashSet();
		for (Object adapter : adapters) {
			// the same object can be both serializer and deserializer
			if (registered.add(adapter)) {
				for (Class<?> type : getAdapterTypes(adapter)) {
					registerAdapter(type, adapter);
				}
			}
		}
		
		for (ExclusionStrategy exclusion : exclusions) {
			getGsonBuilder().addSerializationExclusionStrategy(exclusion);
		}
		
		return getGsonBuilder().create();
	}
	
	protected void registerAdapter(Class<?> adapterType, Object adapter) {
		RegisterStrategy registerStrategy = adapter.getClass().getAnnotation(RegisterStrategy.class);
		if ((registerStrategy != null) && (registerStrategy.value().equals(RegisterType.SINGLE))) {
			getGsonBuilder().registerTypeAdapter(adapterType, adapter);
		} else {
			getGsonBuilder().registerTypeHierarchyAdapter(adapterType, adapter);
		}	
	}
	
	private static Set<Class<?>> getAdapterTypes(Object adapter) {
		Set<Class<?>> types = new LinkedHashSet<>();
		if (adapter instanceof JsonSerializer) {
			types.add(getAdapterType(adapter, JsonSerializer.class));
		}
		if (adapter instanceof JsonDeserializer) {
			types.add(getAdapterType(adapter, JsonDeserializer.class));
		}
		return types;
	}

	/**
	 * Finds the type handled by the adapter, even when a superclass implements the interface.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static Class<?> getAdapterType(Object adapter, Class<?> adapterInterface) {
		TypeToken<?> adapterToken = TypeToken.of(extractRawTypeIfPossible(adapter.getClass()));
		return adapterToken.getSupertype((Class) adapterInterface)
				.resolveType(adapterInterface.getTypeParameters()[0]).getRawType();
	}

	@Override
	public Serializee getSerializee() {
		return serializee;
	}

	@Override
	public boolean isWithoutRoot() {
		return withoutRoot;
	}

	@Override
	public void setWithoutRoot(boolean withoutRoot) {
		this.withoutRoot = withoutRoot;		
	}

	@Override
	public String getAlias() {
		return alias;
	}

	@Override
	public void setAlias(String alias) {
		this.alias = alias;
	}

	@Override
	public void indented() {
		getGsonBuilder().setPrettyPrinting();
	}

	@Override
	public void setExclusionStrategies(ExclusionStrategy... strategies) {
		getGsonBuilder().setExclusionStrategies(strategies);
	}

	protected GsonBuilder getGsonBuilder() {
		return builder;
	}

	@Override
	public void version(double versionNumber) {
		getGsonBuilder().setVersion(versionNumber);
	}

	@Override
	public void serializeNulls() {
		getGsonBuilder().serializeNulls();
	}

}
