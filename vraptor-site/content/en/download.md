---
title: Download
---

For a quick start, you can use this snippet in your maven POM:

~~~
#!xml
<dependency>
	<groupId>br.com.caelum</groupId>
	<artifactId>vraptor</artifactId>
	<version>{{< version "vraptor" >}}</version>
</dependency>
~~~

Or you can download it directly [from Maven Central](https://repo1.maven.org/maven2/br/com/caelum/vraptor/{{< version "vraptor" >}}/).
At our GitHub repository you can find our sample project, the [`vraptor-musicjungle`](https://github.com/caelum/vraptor4/tree/vraptor-parent-{{< version "vraptor" >}}/vraptor-musicjungle).
There is also the [`vraptor-blank-project`](https://github.com/caelum/vraptor4/tree/vraptor-parent-{{< version "vraptor" >}}/vraptor-blank-project), a base project configured with all required dependencies.

Before using one of them, change its version in the `pom.xml` from `4.2.1-SNAPSHOT` to `{{< version "vraptor" >}}`. Then run `mvn package` and
copy the generated `war` to the `webapps` folder of a Tomcat 9 running on JDK 8. The commands `mvn tomcat7:run` and `mvn jetty:run`
mentioned in these projects don't work correctly.
