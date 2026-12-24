---
title: Home
---

<section class="home-call">
  <p>VRaptor 4 delivers high productivity to your Java Web 
    applications on top of <a href="http://cdi-spec.org/">CDI</a>. VRaptor is an
  	opensource MVC framework with a large developers and users community.</p>

  <div class="home-call-links">
    <a href="/en/download" class="download-btn">Download</a>
    <a href="http://vraptor3.vraptor.org/en/" class="old-vraptor-msg">Looking for VRaptor 3?</a>
  </div>
</section>

<div>
</div>

<section class="home-example">

## Really simple!

  <div class="home-example-column">

This is your first logic on `FirstController.java`:

~~~
#!java
@Controller
public class FirstController {

	@Inject private Result result;

	@Get("/home")
	public void home() {
		result.include("message", "Hello, VRaptor 4!");
	}
}
~~~
  </div>

  <div class="home-example-column">

And HTML file placed at `WEB-INF/jsp/first/home.jsp`:

~~~
#!jsp
<!DOCTYPE html>

<html>
	<head>
		<title>Home page</title>
	</head>
	<body>
		${message}
	</body>
</html>
~~~
  </div>

It is done! Now you may just access [localhost:8080/home](http://localhost:8080/home). See more examples [on our documentation](/en/docs/one-minute-guide).
</section>

<section class="home-advantages">
<h2>Reasons for using VRaptor</h2>
<ul>
  <li class="productivity">
    <strong>High Productivity</strong>
    <p>VRaptor4 is simple and intuitive. You will reach extreme productivity levels in Java for the web.</p>
  </li>

  <li class="learning">
    <strong>Learning Curve</strong>
    <p>In very short time, you will learn everything you need to know to develop web applications with VRaptor.</p>
  </li>

  <li class="testability">
    <strong>Testability</strong>
    <p>Write modular and loosely coupled code with VRaptor. Maintenability and testability of your application will have sensible improvement.</p>
  </li>

  <li class="economy">
    <strong>Savings</strong>
    <p>Save many work hours with VRaptor. Training your team and enhancing your final software quality has just become easier.</p>
  </li>

  <li class="soa">
    <strong>SOA and Rest - Ready</strong>
    <p>Make RESTful and service oriented applications with no complications. It's just like writing common web applications.</p>
  </li>

  <li class="best-practices">
    <strong>Best development practices</strong>
    <p>Through Dependency Injection, Inversion of Control and POJO's, your code gets simpler and testable.</p>
  </li>

  <li class="injection">
    <strong>CDI</strong>
    <p>Take advantage of the powerful Java EE 7 CDI (Context Dependency Injection) specification.</p>
  </li>

  <li class="docs">
    <strong>Documentation</strong>
    <p>You can count on a vast documentation in Portuguese and English. Plus, the discussion lists are in English.</p>
  </li>
</ul>
</section>
