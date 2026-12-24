# VRaptor blank project

This is a blank project to help you to use VRaptor. You can easily import in you IDE as Maven project.

After creating your project, you can run it with the command below and open http://localhost:8080:

```
mvn jetty:run
```

Avoid `mvn tomcat7:run`: the Tomcat plugin renders every `${linkTo[...]}` empty. To use Tomcat, run `mvn package` and deploy the generated `.war` to a standalone server.

Este é um projeto em branco para ajudar você a usar o VRaptor. Você pode facilmente importá-lo na sua IDE favorita como um projeto Maven.

Após criar seu projeto você pode rodá-lo com o comando abaixo e abrir http://localhost:8080:

```
mvn jetty:run
```

Evite o `mvn tomcat7:run`: o plugin do Tomcat deixa todos os `${linkTo[...]}` vazios. Para usar o Tomcat, rode `mvn package` e faça o deploy do `.war` gerado em um servidor instalado à parte.
