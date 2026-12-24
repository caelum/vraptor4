---
title: Plugins
---

# Plugins do VRaptor

Plugins são complementos ao VRaptor. Eles são úteis para situações como acessar um banco de dados usando JPA ou Hibernate, enviar emails, segurança etc.

Os plugins são projetos separados, e a maioria teve sua última versão lançada entre 2014 e 2018. Alguns trazem versões antigas do CDI e do Jandex, e o VRaptor não inicia com elas. Para evitar isso, defina estas versões no seu `pom.xml`:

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

O plugin VRaptor JPA cuida da criação e injeção de depedência da `EntityManager` e `EntityManagerFactory`. Além disso, o plugin aplica o padrão
Open EntityManager In View, isto é, ele abre uma transação com o banco de dados no ínicio da requisição e executa o commit da transação no fim da requisição.

Para usá-lo basta você copiar o jar para a sua aplicação, ou declarar o plugin como dependência do Maven conforme o trecho abaixo.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-jpa</artifactId>
	<version>{{< version "vraptor-jpa" >}}</version>
</dependency>
~~~ 

É importante que a `persistence unit` chame-se `default`, e que o `persistence.xml` esteja no diretório `src/main/resources/META-INF/`.

O plugin não possui nenhum provider. Com isso é necessário que você declare algum provider, como por exemplo, o Hibernate.

~~~
#!xml
<dependency>
	<groupId>org.hibernate</groupId>
	<artifactId>hibernate-entitymanager</artifactId>
	<version>4.3.0.Final</version> <!-- Ou outra versão 4.3 -->
</dependency>
~~~

Ou se você prefere usar o Eclipselink:

~~~
#!xml
<dependency>
	<groupId>org.eclipse.persistence</groupId>
	<artifactId>org.eclipse.persistence.jpa</artifactId>
	<version>2.5.1</version>
</dependency>
~~~

[Plugin no Github](https://github.com/caelum/vraptor-jpa).


## VRaptor Hibernate

Se você usa o Hibernate 4, você pode usar o plugin vraptor-hibernate. Semelhante ao plugin VRaptor JPA, este plugin cuida da
criação e injetação de dependência da `Session` e `SessionFactory` do Hibernate. Além de aplicar o padrão Open Session In View.

Você pode adicioná-lo em seu projeto Maven conforme o trecho abaixo, ou copiar manualmente o jar para seu projeto.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-hibernate</artifactId>
	<version>{{< version "vraptor-hibernate" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-hibernate).


## VRaptor Java 8

Plugin de suporte para Java 8. Oferece converters para as classes do Java Time (JSR-310), reflection para o nome dos parâmetros e mais.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-java8</artifactId>
	<version>{{< version "vraptor-java8" >}}</version>
</dependency>
~~~ 

Seu código deve ser compilado com a opção `-parameters`, senão a aplicação não inicia:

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

[Plugin no Github](https://github.com/caelum/vraptor-java8).


## Simple mail

Permite envio de e-mails.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-simplemail</artifactId>
	<version>{{< version "vraptor-simplemail" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-simplemail).


## Joda-time

Joda-time é uma API para facilitar o trabalho de dados temporais em Java. Para usar o joda-time basta acionar o plugin `vraptor-jodatime`. Adicionando o plugin, os converters são registrados automaticamente.

~~~
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-jodatime</artifactId>
	<version>{{< version "vraptor-jodatime" >}}</version>
</dependency>
~~~

[Plugin no Github](https://github.com/caelum/vraptor-time-converters).


## VRaptor Error-Control

Controle dos erros de sua aplicação em tempo real com o envio de e-mail.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-error-control</artifactId>
	<version>{{< version "vraptor-error-control" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-error-control).


## VRaptor Brutauth

Forma fácil de verificar as permissões de acesso das ações de seu controller.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-brutauth</artifactId>
	<version>{{< version "vraptor-brutauth" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-brutauth).


## VRaptor QuartzJob

Agendamento de tarefas com Quartz.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-quartzjob</artifactId>
	<version>{{< version "vraptor-quartzjob" >}}</version>
</dependency>
~~~ 

[Plugin no Github](http://github.com/caelum/vraptor-quartzjob).


## VRaptor Freemarker

Renderiza templates do Freemarker.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-freemarker</artifactId>
	<version>{{< version "vraptor-freemarker" >}}</version>
</dependency>
~~~ 

[Plugin no Github](http://github.com/caelum/vraptor-freemarker).


## VRaptor Dash

Dashboard com varias ferramentas para seus projetos VRaptor.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-dash</artifactId>
	<version>{{< version "vraptor-dash" >}}</version>
</dependency>
~~~ 

Este plugin também precisa do plugin [VRaptor Hibernate](#vraptor-hibernate), declarado antes dele em seu `pom.xml`.

[Plugin no Github](http://github.com/caelum/vraptor-dash).


## VRaptor Authz

Alternativa para controle de acesso (autorização) de seus métodos do controller.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-authz</artifactId>
	<version>{{< version "vraptor-authz" >}}</version>
</dependency>
~~~ 

Você precisa implementar as interfaces `AuthzInfo` e `Authorizator`, senão a aplicação não inicia.

[Plugin no Github](https://github.com/Turini/vraptor-authz).


## VRaptor I18n

Soluções de i18n na view

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-i18n</artifactId>
	<version>{{< version "vraptor-i18n" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-i18n).

## VRaptor Test

Facilmente possibilita a criação de testes de integração ou sistema.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-test</artifactId>
	<version>{{< version "vraptor-test" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-test).

## VRaptor Paginator

Paginação eficiente de seus dados do JPA/Hibernate.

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

Este plugin também precisa do plugin [VRaptor JPA](#vraptor-jpa), e desta configuração em seu `beans.xml`:

~~~
#!xml
<alternatives>
	<class>br.com.caelum.vraptor.paginator.orm.jpa.JPAPager</class>
</alternatives>
~~~

Em um Servlet Container, adicione também ao seu `web.xml`, para que o Weld aplique essa configuração ao plugin:

~~~
#!xml
<context-param>
	<param-name>org.jboss.weld.environment.servlet.archive.isolation</param-name>
	<param-value>false</param-value>
</context-param>
~~~

[Plugin no Github](https://github.com/caelum/vraptor-paginator).

## VRaptor Panettone

Um template engine typesafe escrito em Java.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-panettone</artifactId>
	<version>{{< version "vraptor-panettone" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-panettone).

## VRaptor Biscotti

I18n typesafe. Sem mais chaves esquecidas e exceptions pra você e seu cliente.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-biscotti</artifactId>
	<version>{{< version "vraptor-biscotti" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-biscotti).


## VRaptor Routes

Extraia e defina rotas customizadas em um arquivo de `properties`.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-routes</artifactId>
	<version>{{< version "vraptor-routes" >}}</version>
</dependency>
~~~ 

**Nota:** a última versão deste plugin não funciona com o VRaptor {{< version "vraptor" >}}, a aplicação não inicia.

[Plugin no Github](https://github.com/caelum/vraptor-routes).


## VRaptor Simple Validator

Uma forma simples e efetiva de fazer validações programáticas.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum.vraptor</groupId>
	<artifactId>vraptor-simple-validator</artifactId>
	<version>{{< version "vraptor-simple-validator" >}}</version>
</dependency>
~~~ 

[Plugin no Github](https://github.com/caelum/vraptor-simple-validator).

## VRaptor contrib

Você pode encontrar alguns plugins feitos por usuários do VRaptor no [vraptor-contrib](https://github.com/caelum/vraptor-contrib).
