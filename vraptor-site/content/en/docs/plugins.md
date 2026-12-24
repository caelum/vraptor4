---
title: Plugins
---

# VRaptor's Plugins

Plugins are extensions that adds some feature to VRaptor core. It's useful for some situations like access a database under JPA or Hibernate, to send e-mails and more.

The plugins are separate projects, and most of them had their last release between 2014 and 2018. Some bring old versions of CDI and Jandex, and VRaptor doesn't start with them. To avoid that, set these versions in your `pom.xml`:

~~~
#!xml
<dependencyManagement>
	<dependencies>
		<dependency>
			<groupId>javax.enterprise</groupId>
			<artifactId>cdi-api</artifactId>
			<version>2.0</version>
		</dependency>
		<dependency>
			<groupId>org.jboss</groupId>
			<artifactId>jandex</artifactId>
			<version>2.0.5.Final</version>
		</dependency>
	</dependencies>
</dependencyManagement>
~~~


## VRaptor JPA

VRaptor plugin allow your app to inject `EntityManager` and `EntityManagerFactory`. And more: the plugin implements the Open EntityManager In View filter, that create a transaction when request starts and commits the transaction in the end. If an exception occurs, the plugin rollback the transaction for you.

If you want to use, you need only copy the jars for your app. Or if your project uses Maven, you need only to declare the plugin artifact as you can see below:

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-jpa</artifactId>
	<version>{{< version "vraptor-jpa" >}}</version>
</dependency>
~~~ 

It's very important that your `persistence unit` is named `default`, and the `persistence.xml` located at `src/main/resources/META-INF/` directory.

The plugin doesn't delivery any provider. So you need to declare your prefered provider, like Hibernate.

~~~
#!xml
<dependency>
	<groupId>org.hibernate</groupId>
	<artifactId>hibernate-entitymanager</artifactId>
	<version>4.3.0.Final</version> <!-- or another 4.3 version -->
</dependency>
~~~

Or if you want to use Eclipselink:

~~~
#!xml
<dependency>
	<groupId>org.eclipse.persistence</groupId>
	<artifactId>org.eclipse.persistence.jpa</artifactId>
	<version>2.5.1</version>
</dependency>
~~~


[Plugin page at Github](https://github.com/caelum/vraptor-jpa).


## VRaptor Hibernate

If you like to use Hibernate 4 instead of JPA you need to use `vraptor-hibernate` plugin. This plugin have a similar behaviour that `vraptor-jpa`, allowing you to inject `Session` e `SessionFactory`. The plugin also implements the Open Session In View pattern.

If you want to use, you need only copy the jars for your app. Or if your project uses Maven, you need only to declare the plugin artifact as you can see below:

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-hibernate</artifactId>
	<version>{{< version "vraptor-hibernate" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-hibernate).


## VRaptor Java 8

Plugin with support for Java 8, providing out of the box converters for Java Time classes (JSR-310), reflection parameter names, and more.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-java8</artifactId>
	<version>{{< version "vraptor-java8" >}}</version>
</dependency>
~~~ 

Your code must be compiled with the `-parameters` option, otherwise the application doesn't start:

~~~
#!xml
<plugin>
	<groupId>org.apache.maven.plugins</groupId>
	<artifactId>maven-compiler-plugin</artifactId>
	<version>3.1</version>
	<configuration>
		<source>1.8</source>
		<target>1.8</target>
		<compilerArgument>-parameters</compilerArgument>
	</configuration>
</plugin>
~~~

[Plugin page at Github](https://github.com/caelum/vraptor-java8).


## Simple mail

Allow you to send e-mail in an easy way.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-simplemail</artifactId>
	<version>{{< version "vraptor-simplemail" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-simplemail).


## Joda-time

Joda-time is a pretty API to work with date and time. To use joda-time you need to use the plugin `vraptor-jodatime`.

~~~
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-jodatime</artifactId>
	<version>{{< version "vraptor-jodatime" >}}</version>
</dependency>
~~~

[Plugin page at Github](https://github.com/caelum/vraptor-time-converters).


## VRaptor Error-Control

Allows you to real time control error messages sending them by email.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-error-control</artifactId>
	<version>{{< version "vraptor-error-control" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-error-control).

## VRaptor Brutauth

Easy way to verify permission to access(authorization) a specific controller action.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-brutauth</artifactId>
	<version>{{< version "vraptor-brutauth" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-brutauth).

## VRaptor QuartzJob

A simple Quartz scheduler

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-quartzjob</artifactId>
	<version>{{< version "vraptor-quartzjob" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](http://github.com/caelum/vraptor-quartzjob).

## VRaptor Freemarker

Help you to render freemarker templates.

~~~ 
#!xml
<dependency>
    <groupId>br.com.caelum.vraptor</groupId>
    <artifactId>vraptor-freemarker</artifactId>
    <version>{{< version "vraptor-freemarker" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](http://github.com/caelum/vraptor-freemarker).

## VRaptor Dash

A dashboard with several tools for your vraptor project.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-dash</artifactId>
	<version>{{< version "vraptor-dash" >}}</version>
</dependency>
~~~ 

This plugin also needs the [VRaptor Hibernate](#vraptor-hibernate) plugin, declared before it in your `pom.xml`.

[Plugin page at Github](http://github.com/caelum/vraptor-dash).


## VRaptor Authz

An alternative for access control (authorization) of your controller methods.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-authz</artifactId>
	<version>{{< version "vraptor-authz" >}}</version>
</dependency>
~~~ 

You need to implement the interfaces `AuthzInfo` and `Authorizator`, otherwise the application doesn't start.

[Plugin page at Github](https://github.com/Turini/vraptor-authz).


## VRaptor I18n

Solutions for using i18n on view

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-i18n</artifactId>
	<version>{{< version "vraptor-i18n" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-i18n).

## VRaptor Test

Allows you to quickly create integration or system tests.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-test</artifactId>
	<version>{{< version "vraptor-test" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-test).

## VRaptor Paginator

Efficient pagination of your JPA/Hibernate data. 

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-paginator</artifactId>
	<version>{{< version "vraptor-paginator" >}}</version>
	<exclusions>
		<exclusion>
			<groupId>org.jboss.weld.servlet</groupId>
			<artifactId>weld-servlet</artifactId>
		</exclusion>
		<exclusion>
			<groupId>org.jboss.weld.se</groupId>
			<artifactId>weld-se-core</artifactId>
		</exclusion>
	</exclusions>
</dependency>
~~~ 

This plugin also needs the [VRaptor JPA](#vraptor-jpa) plugin, and this configuration in your `beans.xml`:

~~~
#!xml
<alternatives>
	<class>br.com.caelum.vraptor.paginator.orm.jpa.JPAPager</class>
</alternatives>
~~~

In a Servlet Container, also add this to your `web.xml`, so that Weld applies that configuration to the plugin:

~~~
#!xml
<context-param>
	<param-name>org.jboss.weld.environment.servlet.archive.isolation</param-name>
	<param-value>false</param-value>
</context-param>
~~~

[Plugin page at Github](https://github.com/caelum/vraptor-paginator).

## VRaptor Panettone

A typesafe template engine written in Java.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-panettone</artifactId>
	<version>{{< version "vraptor-panettone" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-panettone).

## VRaptor Biscotti

I18n typesafe library. No more missing keys and exceptions for you and your client.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-biscotti</artifactId>
	<version>{{< version "vraptor-biscotti" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-biscotti).

## VRaptor Routes

Extract and define custom routes on a `properties` file.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-routes</artifactId>
	<version>{{< version "vraptor-routes" >}}</version>
</dependency>
~~~ 

**Note:** the last version of this plugin doesn't work with VRaptor {{< version "vraptor" >}}, the application doesn't start.

[Plugin page at Github](https://github.com/caelum/vraptor-routes).


## VRaptor Simple Validator

A simple and effective way to do programmatic validations.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-simple-validator</artifactId>
	<version>{{< version "vraptor-simple-validator" >}}</version>
</dependency>
~~~ 

[Plugin page at Github](https://github.com/caelum/vraptor-simple-validator).


## VRaptor contrib

You can found some plugins made by our users on [vraptor-contrib](https://github.com/caelum/vraptor-contrib).
