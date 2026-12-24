---
title: Dependências e pré-requisitos
---

# Dependências e pré-requisitos

O VRaptor 4 depende diretamente do CDI versão 1.1, portanto só funcionará nos servidores que suportem essa versão do CDI ou superior como CDI 1.2. Com as dependências padrão, também é necessário possuir JDK 8, não deixe de conferir <a href="#jdk-8">este tópico</a>. O JDK 11 ou mais novo não é suportado: o VRaptor não inicia, pois esses JDKs não incluem mais o JAXB.

Os Servidores de Aplicações já testados e suportados são:

* Glassfish 4
* WildFly 8.1 a 15

No Glassfish 4.1, crie também o arquivo `WEB-INF/glassfish-web.xml` com `<class-loader delegate="false"/>` dentro de `<glassfish-web-app>`, pois o servidor possui uma versão mais antiga do Guava.

E os Servlet Containers suportados são:

* Tomcat 7, 8.5 e 9 (+ jars do Weld 2.1 e da JSTL)
* Jetty 9.3 e 9.4 (+ jars do Weld 3.0)

Ao usar um Servlet Container como o Tomcat ou Jetty, é preciso adicionar os <a href="#cdi">jars do Weld</a>, além do seguinte listener em seu `web.xml`, para que seja possível ativar o CDI:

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
	xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee http://xmlns.jcp.org/xml/ns/javaee/beans_1_1.xsd"
	version="1.1" bean-discovery-mode="all">
</beans>
~~~

No Jetty você também precisa do arquivo `WEB-INF/jetty-web.xml`, que dá ao Weld acesso às classes do servidor:

~~~
#!xml
<?xml version="1.0"?>
<!DOCTYPE Configure PUBLIC "-//Jetty//Configure//EN" "http://www.eclipse.org/jetty/configure.dtd">
<Configure class="org.eclipse.jetty.webapp.WebAppContext">
	<Call name="prependServerClass"><Arg>-org.eclipse.jetty.</Arg></Call>
</Configure>
~~~


Algumas dependências podem variar se você usa um Application Server ou um Servlet Container. Pacotes da especificação, como o CDI ou Bean Validation, não são necessários quando você usa um Application Server.

# JDK 8

No JDK 8, o VRaptor precisa pelo menos desta versão do Javassist, pois as anteriores não possuem suporte ao bytecode gerado pelo Java 8. A partir do VRaptor 4.0.1 ela já é a dependência padrão:

~~~
#!xml
<dependency>
	<groupId>org.javassist</groupId>
	<artifactId>javassist</artifactId>
	<version>3.18.1-GA</version>
</dependency>
~~~

**Nota**: Se você usa Wildfly, tente usar a versão 8.1 ou superior, pois o Javassist já é disponibilizado nos módulos do servidor. Sendo assim mesmo que você defina a dependência na aplicação, ela será ignorada. Uma alternativa, se você não pode usar a versão 8.1 ou superior, é atualizar o módulo direto no servidor.

Se suas classes usam lambdas, adicione também o Paranamer 2.8. Com a versão 2.7, que é a padrão, a aplicação não inicia quando um controller tem um lambda e um método com parâmetros:

~~~
#!xml
<dependency>
	<groupId>com.thoughtworks.paranamer</groupId>
	<artifactId>paranamer</artifactId>
	<version>2.8</version>
</dependency>
~~~

Se você ainda precisa do JDK 7, adicione a versão 1.0.0 da dependência `br.com.caelum:iogi`, pois a versão 1.0.1, que é a padrão, foi compilada para o Java 8. O upload de arquivos precisa do JDK 8, pois o <a href="#commons-fileupload">commons-fileupload</a> 1.6.0 também foi compilado para ele.

Você pode precisar também adicionar o plugin <a href="/pt/docs/plugins/#vraptor-java-8">VRaptor Java 8</a> ao seu projeto.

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

Se você não quiser usar o Maven, basta criar um projeto em branco na sua IDE preferida e adicionar o jar do VRaptor com as dependências. O jar e o arquivo `pom` com a lista das dependências estão disponíveis em nossa <a href="/pt/download">página de downloads</a>.

### CDI

Esta é a dependência mais importante do VRaptor 4. Se você usa um servidor de aplicação, que já possui essa dependência, você não precisará declará-la novamente em seu `pom.xml`. 

Caso você utilize um Servlet Container (como o Tomcat ou Jetty), você precisará adicionar a implementação de referência do CDI: o Weld.

~~~
#!xml
<dependency>
	<groupId>org.jboss.weld.servlet</groupId>
	<artifactId>weld-servlet-core</artifactId>
	<version>2.1.2.Final</version>
</dependency>

<dependency>
	<groupId>org.jboss.weld</groupId>
	<artifactId>weld-core-impl</artifactId>
	<version>2.1.2.Final</version>
</dependency>
~~~

No Jetty, use a versão 3.0.5.Final dos dois. No Tomcat, mantenha a 2.1.2.Final: com o Weld 2.2.1 a 3.0.3, o VRaptor ignora alguns de seus conversores de JSON e XML, como os de `Calendar`. Isso também acontece no WildFly 8.2 a 12 e no Glassfish 4.1, que incluem essas versões do Weld.

**Observação importante**: evite usar o artefato `org.jboss.weld.servlet:weld-servlet`. Este artefato contém todas as classes necessárias, porém contém mais classes do que é preciso para subir a sua aplicação. Em particular, o `weld-servlet` contém uma **cópia** de todo o código do guava, que já é dependência do VRaptor, o que pode gerar conflitos entre as classes dos dois artefatos.

### JSTL

O VRaptor também precisa da JSTL, que não vem com o Tomcat. Sem ela, requisições com parâmetros falham. No Tomcat, adicione também:

~~~
#!xml
<dependency>
	<groupId>javax.servlet</groupId>
	<artifactId>jstl</artifactId>
	<version>1.2</version>
</dependency>
~~~

## Logging

Utilizamos o SLF4J (Simple Logging Facade for Java) para imprimir os logs dos eventos internos. SLF4J pode direcionar o logging para vários frameworks de logging como NOP, Simple, log4j e JDK Logging. Para configurar o logging você precisa adicionar no seu classpath o jar `slf4j-api.jar` juntamente com o jar de binding que você escolher. Veja mais sobre o assunto na <a href="http://www.slf4j.org/manual.html">documentação do SLF4J</a>.

A maioria dos projetos preferem usar o *log4j* como implementação de logging. Caso você queira usá-lo, basta adicionar nas dependências do projeto o seguinte artefato:

~~~ 
#!xml
<dependency>
	<groupId>org.slf4j</groupId>
	<artifactId>slf4j-log4j12</artifactId>
	<version>1.7.5</version>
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

Porém se você preferir usar as configurações dentro de sua aplicação usando exemplo de `log4j.xml` acima, você pode indicar ao Wildfly para que ele considere a configuração na aplicação (este é o valor padrão):

~~~ 
#!xml
<subsystem xmlns="urn:jboss:domain:logging:2.0">
    <use-deployment-logging-config value="true"/>
	<!-- restante do conteúdo -->
</subsystem>
~~~ 


## XStream e Gson

São utililizadas para serialização e deserialização XML e JSON respectivamente. Atualmente elas já vêm com a dependência do VRaptor no Maven e você não precisa declarar as dependências. Se você não usar os recursos de serialização e deserialização de JSON, você pode remover o Gson do classpath. Não remova o XStream, pois o VRaptor não inicia sem ele.

Para XStream:

~~~ 
#!xml
<dependency>
	<groupId>com.thoughtworks.xstream</groupId>
	<artifactId>xstream</artifactId>
	<version>1.4.7</version>
</dependency>
~~~ 

E para o Gson

~~~ 
#!xml
<dependency>
	<groupId>com.google.code.gson</groupId>
	<artifactId>gson</artifactId>
	<version>2.2.4</version>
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

O VRaptor tira proveito do framework <a href="https://github.com/paul-hammant/paranamer">Paranamer</a>, que consegue tirar essa informação por meio da pré compilação ou dos dados de debug, evitando criar mais uma anotação. Alguns dos desenvolvedores do VRaptor também participam no desenvolvimento do **Paranamer**.

Portanto seu código deve ser compilado com os dados de debug, que é o padrão do Maven, ou ter `@Named` em todos os parâmetros. A opção `-parameters` do Java 8 só funciona com o plugin <a href="/pt/docs/plugins/#vraptor-java-8">VRaptor Java 8</a>.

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

