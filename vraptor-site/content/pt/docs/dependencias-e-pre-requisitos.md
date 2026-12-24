---
title: Dependências e pré-requisitos
---

# Dependências e pré-requisitos

O VRaptor 4 depende diretamente do CDI, portanto só funcionará nos servidores que suportem a versão utilizada. O VRaptor 4.3 precisa do CDI 2.0, que faz parte do Java EE 8, e do JDK 8 ou superior.

O Servidor de Aplicações já testado é o WildFly 18.

E os Servlet Containers suportados são:

* Tomcat 8.5 e 9 (+ jars do Weld 3)
* Jetty 9.4 (+ jars do Weld 3)

Ao usar um Servlet Container como o Tomcat ou Jetty, é preciso adicionar os jars do Weld, além do seguinte listener em seu `web.xml`, para que seja possível ativar o CDI:

~~~
#!xml
<listener>
	<listener-class>org.jboss.weld.environment.servlet.Listener</listener-class>
</listener>
~~~

E o arquivo `beans.xml`, que é opcional se você estiver usando um Application Server, que deve estar dentro do `WEB-INF` de sua aplicação:

~~~
#!xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://xmlns.jcp.org/xml/ns/javaee"
	   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	   xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee
	   http://xmlns.jcp.org/xml/ns/javaee/beans_2_0.xsd"
	   bean-discovery-mode="all" version="2.0">

</beans>
~~~


Algumas dependências podem variar se você usa um Application Server ou um Servlet Container. Pacotes da especificação, como o CDI ou Bean Validation, não são necessários quando você usa um Application Server.

## Maven

O VRaptor 4 usa como padrão o Maven para gerenciar as dependências. Com isso basta você adicionar o artefato do vraptor como dependência, e o Maven irá se encarregar de fazer o download de todas as dependências obrigatórias.

~~~ 
#!xml
<dependency>
	<groupId>br.com.caelum</groupId>
	<artifactId>vraptor</artifactId>
	<version>{{< version "vraptor" >}}</version>
</dependency>
~~~ 

A estrutura do projeto baseado no Maven é um pouco diferente da estrutura convencional usada pelas IDEs. No entanto quando o projeto é empacotado, o Maven irá gerar a estrutura padrão de um WAR.

| | | |
|---|---|---|
| Local Maven           |  Descrição                           |  Local no pacote WAR
| src/main/java         |  fontes Java                         |  /WEB-INF/classes
| src/main/resources    |  arquivos de configuração            |  /WEB-INF/classes
| src/main/webapp       |  arquivos web                        |  /
| src/test/java         |  fontes Java para testes             |  - ignorado -
| src/test/resources    |  arquivos de config. para testes     |  - ignorado -
{.content-table}

Se você não quiser usar o Maven, basta criar um projeto em branco na sua IDE preferida e adicionar o jar do VRaptor com as dependências. Todos os jars necessários para usar o VRaptor estão disponibilizados no `zip` em nossa <a href="/pt/download">página de downloads</a>.

### CDI

Esta é a dependência mais importante do VRaptor 4. Se você usa um servidor de aplicação, que já possui essa dependência, você não precisará declará-la novamente em seu `pom.xml`. 

Caso você utilize um Servlet Container (como o Tomcat ou Jetty), precisará adicionar a implementação de referência do CDI: o Weld.

~~~
#!xml
<dependency>
	<groupId>org.jboss.weld.servlet</groupId>
	<artifactId>weld-servlet-core</artifactId>
	<version>3.0.4.Final</version>
	<exclusions>
		<exclusion>
			<artifactId>weld-jsf</artifactId>
			<groupId>org.jboss.weld.module</groupId>
		</exclusion>
		<exclusion>
			<artifactId>weld-probe-core</artifactId>
			<groupId>org.jboss.weld.probe</groupId>
		</exclusion>
	</exclusions>
</dependency>

<dependency>
	<groupId>org.jboss.weld</groupId>
	<artifactId>weld-core-impl</artifactId>
	<version>3.0.4.Final</version>
</dependency>
~~~

**Observação importante**: evite usar o artefato `org.jboss.weld.servlet:weld-servlet`. Este artefato contém todas as classes necessárias, porém contém mais classes do que é preciso para subir a sua aplicação. Em particular, o `weld-servlet` contém uma **cópia** de todo o código do guava, que já é dependência do VRaptor, o que pode gerar conflitos entre as classes dos dois artefatos.


## Logging

Utilizamos o SLF4J (Simple Logging Facade for Java) para imprimir os logs dos eventos internos. SLF4J pode direcionar o logging para vários frameworks de logging como NOP, Simple, log4j e JDK Logging. Para configurar o logging você precisa adicionar no seu classpath o jar `slf4j-api.jar` juntamente com o jar de binding que você escolher. Veja mais sobre o assunto na <a href="http://www.slf4j.org/manual.html">documentação do SLF4J</a>.

A maioria dos projetos preferem usar o *log4j* como implementação de logging. Caso você queira usá-lo, basta adicionar nas dependências do projeto o seguinte artefato:

~~~ 
#!xml
<dependency>
	<groupId>org.slf4j</groupId>
	<artifactId>slf4j-log4j12</artifactId>
	<version>1.7.5</version> <!-- ou a última versão disponível -->
</dependency>
~~~ 

E inclua um arquivo de configuração chamado `log4j.xml` na pasta de `src/main/resources` do projeto, por exemplo:

~~~ 
#!xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE log4j:configuration SYSTEM "log4j.dtd">
<log4j:configuration xmlns:log4j="http://jakarta.apache.org/log4j/">
	<appender name="stdout" class="org.apache.log4j.ConsoleAppender">
		<layout class="org.apache.log4j.PatternLayout">
			<param name="ConversionPattern" value="%d{HH:mm:ss,SSS} %5p [%-20c{1}] %m%n" />
		</layout>
	</appender>
	<category name="br.com.caelum.vraptor">
		<priority value="DEBUG" />
		<appender-ref ref="stdout" />
	</category>
	<!-- incluir outras definições aqui -->
</log4j:configuration>
~~~ 

**Nota:** Se você está fazendo deploy de sua aplicação no Wildfly, você precisará configurar o logging no arquivo `standalone.xml` (ou no `domain.xml` se você estiver executando em modo domain):

~~~ 
#!xml
<subsystem xmlns="urn:jboss:domain:logging:2.0">
    <logger category="br.com.caelum.vraptor">
        <level name="DEBUG"/>
    </logger>
	<!-- restante do conteúdo -->
</subsystem>
~~~ 

Porém se você preferir usar as configurações dentro de sua aplicação usando exemplo de `log4j.xml` acima, você pode indicar ao Wildfly para que ele considere a configuração na aplicação:

~~~ 
#!xml
<subsystem xmlns="urn:jboss:domain:logging:2.0">
    <use-deployment-logging-config value="false"/>
	<!-- restante do conteúdo -->
</subsystem>
~~~ 


## XStream e Gson

São utililizadas para serialização e deserialização XML e JSON respectivamente. Ambas são opcionais, ou seja, se você não usar os recursos de serialização e deserialização, você pode removê-los do classpath. Atualmente elas já vêm com a dependência do VRaptor no Maven e você não precisa declarar as dependências.

Para XStream:

~~~ 
#!xml
<dependency>
	<groupId>com.thoughtworks.xstream</groupId>
	<artifactId>xstream</artifactId>
	<version>1.4.10</version>
</dependency>
~~~ 

E para o Gson

~~~ 
#!xml
<dependency>
	<groupId>com.google.code.gson</groupId>
	<artifactId>gson</artifactId>
	<version>2.8.9</version>
</dependency>
~~~ 

## Bean Validation

Se você usa um servidor de aplicações não é necessário adicionar a dependência do *Bean Validation*, pois já está incluído no Java EE 7. Porém se você usar apenas um _servlet container_, é necessário adicionar alguma implementação, como o *Hibernate validator*, em seu projeto incluindo o artefato:

~~~
#!xml
<dependency>
	<groupId>org.hibernate</groupId>
	<artifactId>hibernate-validator-cdi</artifactId>
	<version>5.1.1.Final</version>
</dependency>
~~~

Esta dependência é obrigatória pois o VRaptor utiliza os recursos de validação do bean validation em sua classe `Validator`. 


É necessário também indicar ao CDI para não validar os métodos automaticamente. Para isso adicione o arquivo <code>META-INF/validation.xml</code> com o segunte conteúdo:

~~~
#!xml
<?xml version="1.0" encoding="UTF-8"?>
<validation-config xmlns="http://jboss.org/xml/ns/javax/validation/configuration"
		xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://jboss.org/xml/ns/javax/validation/configuration
		validation-configuration-1.1.xsd"
		version="1.1">
	<executable-validation enabled="false"/>
</validation-config>
~~~


## Paranamer

Infelizmente, nas versões anteriores ao Java 8, não é possível fazer reflection de parâmetros em métodos e construtores, pois esses dados não ficam disponíveis em bytecode (a não ser se compilado em **debug mode**, porém é algo opcional). Isso faz com que a maioria dos frameworks que precisem desse tipo de informação criem uma anotação própria para isso, o que polui muito o código (exemplo no JAX-WS, onde é comum encontrar um método como o acima com a assinatura `void add(@WebParam(name="cliente") Cliente cliente)`. 

O VRaptor tira proveito do framework <a href="http://paranamer.codehaus.org/">Paranamer</a>, que consegue tirar essa informação por meio da pré compilação ou dos dados de debug, evitando criar mais uma anotação. Alguns dos desenvolvedores do VRaptor também participam no desenvolvimento do **Paranamer**.

Vale a pena mencionar que se você empacotar seu
arquivo war com versão inferior a 2.8 você pode ter problema com os convertes como por
exemplo:

java.lang.IllegalStateException: Converter class br.com.caelum.vraptor.converter.ByteConverter,



~~~
#!xml
<dependency>
	<groupId>com.thoughtworks.paranamer</groupId>
	<artifactId>paranamer</artifactId>
	<version>2.8</version>
	<exclusions>
		<exclusion>
			<groupId>org.mockito</groupId>
			<artifactId>mockito-all</artifactId>
		</exclusion>
	</exclusions>
</dependency>
~~~
## Commons-fileupload

Dependência opcional utilizada apenas se sua aplicação possui funcionalidade de upload de arquivos. Se você não usa o Maven, será necessário adicionar também a biblioteca `commons-io` no classpath.

~~~ 
#!xml
<dependency>
	<groupId>commons-fileupload</groupId>
	<artifactId>commons-fileupload</artifactId>
	<version>1.6.0</version>
</dependency>
~~~ 

## Iogi

O **Iogi** é uma biblioteca usada internamente pelo VRaptor para injeção de parâmetros da requisição. A grande vantagem do Iogi é permitir que seus beans possam ser imutáveis, ou seja, instanciados apenas pelo construtor. Ou da forma usual, por meio de *setters* and *getters*.

Iogi é uma dependência obrigatória e já vem incluída por padrão se você usa Maven.

## Mirror

A biblioteca Mirror permite instanciar beans via *Reflection* usando uma interface fluente. É usada internamente para instanciar os objetos.

Mirror é uma dependência obrigatória e já vem incluída por padrão se você usa Maven.

