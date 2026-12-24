# VRaptor music jungle

This is an example application to help you to learn about VRaptor. 

You can easily import into your IDE as Maven project. Or you can run it with `mvn jetty:run` and open http://localhost:8080/vraptor-musicjungle.

This project also works with a production environment as a showcase for vraptor environment, just set your environment to production and configure the persistence.xml

**Warning**: avoid `mvn tomcat7:run`. The Tomcat plugin renders every `${linkTo[...]}` empty. To use Tomcat, run `mvn package` and deploy the generated `.war` to a standalone server.


Este é um projeto de exemplo para ajudar você a aprender sobre o VRaptor. Você pode facilmente importá-lo na sua IDE favorita como um projeto Maven. Ou você pode rodar este projeto com `mvn jetty:run` e abrir http://localhost:8080/vraptor-musicjungle.

Este projeto também funciona como um showcase do vraptor environment, onde ao configurá-lo para production ele lerá os dados do persistence.xml da unidade mysql e conectará com o mysql configurado lá.

**Nota**: evite o `mvn tomcat7:run`. O plugin do Tomcat deixa todos os `${linkTo[...]}` vazios. Para usar o Tomcat, rode `mvn package` e faça o deploy do `.war` gerado em um servidor instalado à parte.
