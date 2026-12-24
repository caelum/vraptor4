---
title: Download
---

Para começar a usar basta adicionar a dependência do VRaptor em seu `pom.xml`:

~~~
#!xml
<dependency>
    <groupId>br.com.caelum</groupId>
    <artifactId>vraptor</artifactId>
    <version>{{< version "vraptor" >}}</version>
</dependency>
~~~

Caso prefira, você pode fazer o download diretamente pelo [Maven Central](https://repo1.maven.org/maven2/br/com/caelum/vraptor/{{< version "vraptor" >}}/).
Em nosso repositório no GitHub você também encontrará o nosso projeto de exemplo, o [`vraptor-musicjungle`](https://github.com/caelum/vraptor4/tree/vraptor-parent-{{< version "vraptor" >}}/vraptor-musicjungle).
E também o [`vraptor-blank-project`](https://github.com/caelum/vraptor4/tree/vraptor-parent-{{< version "vraptor" >}}/vraptor-blank-project), um projeto base já configurado com todas as dependências necessárias.

Antes de usar um deles, altere a versão dele no `pom.xml` de `4.2.1-SNAPSHOT` para `{{< version "vraptor" >}}`. Depois execute `mvn package` e
copie o `war` gerado para a pasta `webapps` de um Tomcat 9 rodando com o JDK 8. Os comandos `mvn tomcat7:run` e `mvn jetty:run`
mencionados nesses projetos não funcionam corretamente.
