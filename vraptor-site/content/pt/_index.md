---
title: Home
---

<section class="home-call">

  <p>O VRaptor 4 traz alta produtividade para um desenvolvimento Java
    Web rápido e fácil com <a href="http://cdi-spec.org/">CDI</a>. É um framework MVC
    opensource com grande comunidade de desenvolvedores e usuários!</p>

  <div class="home-call-links">
    <a href="/pt/download" class="download-btn">Download</a>
    <a href="http://vraptor3.vraptor.org/pt/" class="old-vraptor-msg">Procurando pelo VRaptor 3?</a>
  </div>
</section>

<section class="home-example">

## Simples assim!

  <div class="home-example-column">

Sua lógica no `PrimeiroController.java`:

~~~
#!java
@Controller
public class PrimeiroController {

	@Inject private Result result;

	@Get("/home")
	public void home() {
		result.include("mensagem", "Olá, VRaptor 4!");
	}
}
~~~
  </div>

  <div class="home-example-column">

E o HTML em `WEB-INF/jsp/primeiro/home.jsp`:

~~~
#!jsp
<!DOCTYPE html>

<html>
	<head>
		<title>Página inicial</title>
	</head>
	<body>
		${mensagem}
	</body>
</html>
~~~
  </div>

Pronto! Agora é só acessar [localhost:8080/home](http://localhost:8080/home). Veja mais exemplos [em nossa
documentação](/pt/docs/guia-de-1-minuto).
</section>

<section class="home-advantages">
<h2>Por que usar o VRaptor</h2>
<ul>
  <li class="productivity">
    <strong>Alta Produtividade</strong>
    <p>Usar o VRaptor 4 é simples e intuitivo. Você atingirá níveis altíssimos de produtividade com Java para Web.</p>
  </li>

  <li class="learning">
    <strong>Curva de Aprendizado</strong>
    <p>Em pouco tempo você conseguirá aprender tudo o que é necessário para desenvolver suas aplicações com o VRaptor.</p>
  </li>

  <li class="testability">
    <strong>Testabilidade</strong>
    <p>Escreva código modularizado e desacoplado do VRaptor. Sua aplicação fica altamente testável e de fácil manutenção.</p>
  </li>

  <li class="economy">
    <strong>Economia</strong>
    <p>Economize muitas horas de trabalho com a alta produtividade do VRaptor, a facilidade em treinar a sua equipe e a qualidade final do seu projeto.</p>
  </li>

  <li class="soa">
    <strong>SOA e Rest - Ready</strong>
    <p>Faça aplicações RESTful ou orientadas a serviço sem complicações, como se estivesse fazendo aplicações Web normais.</p>
  </li>

  <li class="best-practices">
    <strong>Melhores práticas de desenvolvimento</strong>
    <p>Utilizando os conceitos de Injeção de Dependência, Inversão de Controle e POJOs, seu código fica simples e testável.</p>
  </li>

  <li class="injection">
    <strong>CDI</strong>
    <p>Tire proveito da poderosa especificação CDI (Context Dependency Injection) do Java EE 8.</p>
  </li>

  <li class="docs">
    <strong>Documentação em Português</strong>
    <p>Aprenda tudo sobre VRaptor 4 contando com uma ampla documentação, fóruns, listas de discussão e <a href="http://www.casadocodigo.com.br/products/livro-vraptor">um livro</a> em português.</p>
  </li>
</ul>
</section>
