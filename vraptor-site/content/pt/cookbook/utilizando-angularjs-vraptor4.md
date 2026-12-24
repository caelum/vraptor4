---
title: Utilizando AngularJS no VRaptor4
---
# Utilizando AngularJS no VRaptor4
Uns dos frameworks em alta é o [AngularJS](https://angularjs.org/).
Quando esta receita foi escrita, ele estava na versão 1.5.9, mas já com a versão 2 disponível, onde há uma reformulação total, pois a nova versão se vale do ECMA2015, esse cookbook vai se valer da versão 1 que era a mais utilizada.
Hoje vamos criar um aplicativo simples de tarefas para exemplificar como o AngularJS pode se integrar com o VRaptor4.

Você pode acessar o [vraptor-blank-project-angular](https://github.com/angeliski/vraptor-blank-project-angular) para visualizar o fonte final. Esse projeto vai partir do vraptor-blank-project(disponível no [repositório oficial](https://github.com/caelum/vraptor4/tree/vraptor-parent-{{< version "vraptor" >}}/vraptor-blank-project)).

O primeiro passo é baixar o vraptor-blank-project, você pode executar `mvn package` na raiz do projeto e copiar o `war` gerado para a pasta `webapps` de um Tomcat 9. Aqui valem algumas observações:

 - Você pode ter um problema com relação a versão do projeto blank, pois ela diz respeito a um snapshot, então talvez seja necessário alterar o version do projeto blank para a ultima versão disponível do VRaptor.
 - O comando `mvn tomcat7:run` não funciona com o JDK 8. Vale a pena dar uma olhada [nessa thread](https://groups.google.com/forum/#!topic/caelum-vraptor/sYwCOX0ICWw) do grupo, relacionada ao plugin do tomcat.

Beleza! Tudo certo, nosso projeto está rodando, então vamos começar a programar!
Primeiro disponibilizamos o lado do servidor da nossa aplicação. Vamos começar criando uma classe para representar nossa tarefa:

~~~
#!java
package br.com.caelum.vraptor.model;

import java.io.Serializable;

public class Todo implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String title;
	private boolean completed;

//Getters e Setters ( Não precisa por aqui né?)
}
~~~
Com o nosso Model pronto, vamos criar a nossa API? 
De uma olhada no controller:

~~~
#!java
package br.com.caelum.vraptor.controller;

import javax.inject.Inject;

import br.com.caelum.vraptor.Consumes;
import br.com.caelum.vraptor.Controller;
import br.com.caelum.vraptor.Delete;
import br.com.caelum.vraptor.Get;
import br.com.caelum.vraptor.Path;
import br.com.caelum.vraptor.Post;
import br.com.caelum.vraptor.Put;
import br.com.caelum.vraptor.Result;
import br.com.caelum.vraptor.model.Todo;
import br.com.caelum.vraptor.repository.TodoRepository;
import br.com.caelum.vraptor.serialization.gson.WithoutRoot;
import br.com.caelum.vraptor.view.Results;

@Controller
@Path("/todo")
public class TodoController {

	private final Result result;
	private final TodoRepository todoRepository;

	/**
	 * @deprecated CDI eyes only
	 */
	protected TodoController() {
		this(null, null);
	}

	@Inject
	public TodoController(Result result, TodoRepository todoRepository) {
		this.result = result;
		this.todoRepository = todoRepository;
	}

	@Get("")
	public void get() {
		result.use(Results.json()).withoutRoot().from(todoRepository.findAll())
				.serialize();
	}

	@Get("/{todo.id}")
	public void getOne(Todo todo) {
		result.use(Results.json()).withoutRoot()
				.from(todoRepository.find(todo.getId())).serialize();

	}

	@Consumes(value = "application/json", options = WithoutRoot.class)
	@Post("")
	public void create(Todo todo) {
		result.use(Results.json()).withoutRoot()
				.from(todoRepository.create(todo)).serialize();

	}

	@Consumes(value = "application/json", options = WithoutRoot.class)
	@Put("")
	public void update(Todo todo) {
		result.use(Results.json()).withoutRoot()
				.from(todoRepository.update(todo)).serialize();

	}

	@Delete("/{todo.id}")
	public void delete(Todo todo) {
		result.use(Results.json()).withoutRoot()
				.from(todoRepository.delete(todo.getId())).serialize();

	}

}
~~~

Aqui valem algumas observações para você ficar atento.

Primeiro, nenhum metodo está retornando, TODOS são `void`. Isso mesmo, o VRaptor tem por padrão direcionar para uma página quando você faz o retorno e como o que nós queremos é consumir esse serviço pelo angular, não é interessante voltar uma página.

A segunda observação é com relação a url disponibilizada pelos métodos que contém ("/"), pois ele sempre irá adicionar a barra ao final da url. Se a anotação que você inserir no método for `@Get("")` a url disponibilizada pelo VRaptor4 será `/todo`, se você anotar o método como `@Get("/")` a url seria `/todo/`.Mantenha `@Get("")`, isso vai nos poupar problemas mais tarde ao usar o Resource do AngularJS. [Aqui](/pt/cookbook/aceitando-urls-com-ou-sem-barra-no-final) tem uma opção caso você queira entender e/ou mudar isso.

O nosso controller basicamente delega as chamadas para um repository, que vai se preocupar com a regra de negocio em si. Como a ideia é fazer algo simples, vamos apenas usar um Map para guardar esse registros.  Vamos dar uma olhada no nosso repository:

~~~
#!java

package br.com.caelum.vraptor.repository;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

import br.com.caelum.vraptor.model.Todo;

@ApplicationScoped
public class TodoRepository implements Serializable {

	private static final long serialVersionUID = 1L;
	private Map<Long, Todo> todoList;

	@PostConstruct
	public void init() {
		todoList = new HashMap<>();
	}

	public List<Todo> findAll() {
		return new ArrayList<>(todoList.values());
	}

	public Todo find(Long id) {
		return todoList.get(id);
	}

	public Todo create(Todo todo) {
		todo.setId((long) new Random().nextInt(Integer.MAX_VALUE));
		todoList.put(todo.getId(), todo);
		return todo;
	}

	public Todo update(Todo todo) {
		todoList.put(todo.getId(), todo);
		return todo;
	}

	public Todo delete(Long id) {
		return todoList.remove(id);
	}

}
~~~
Como você pode ver, nada de especial. Temos um bean anotado com `@ApplicationScoped`, o que quer dizer que ele vai ser praticamente um singleton. E nele temos uma lista que gerencia nossos registros. Você deve estar se perguntando se é thread-safe, se o id não vai duplicar,ou até o que vai acontecer quando a aplicação for  encerrada. Essa não é nossa preocupação agora, mas você pode ficar a vontade para evoluir nosso projeto para resolver todas essas questões! :)

Tudo pronto, tudo maravilhoso no servidor, vamos tomar conta da nossa integração com o Angular.

O primeiro passo pra isso é adicionar as dependecias do angular na nossa página inicial. Você pode fazer o download no [repositório oficial](https://angularjs.org/), mas nesse projeto nós vamos nos valer do poder do CDN: 

 - angular.js, o core do angular
 -  angular-ui-router, responsável pelas nossas rotas
 - angular-resource, responsável por facilitar nossas chamadas ao servidor

Além desses arquivos, vamos adicionar a configuração da nossa aplicação, ele vai se chamar app.js e vai ficar em `/src/main/webapp/resources/js/app.js`.

Nesse momento nossa página deve estar como abaixo:

~~~
#!jsp

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>VRaptor Blank Project Angular</title>
</head>
<body>



	<script type="text/javascript"
		src="https://cdnjs.cloudflare.com/ajax/libs/angular.js/1.5.3/angular.js"></script>
	<script
		src="https://cdnjs.cloudflare.com/ajax/libs/angular-ui-router/0.2.18/angular-ui-router.min.js"></script>
	<script
		src="https://cdnjs.cloudflare.com/ajax/libs/angular.js/1.5.3/angular-resource.min.js"></script>

	<script type="text/javascript" src="resources/js/app.js"></script>
</body>
</html>

~~~

Antes de continuarmos, você pode fazer um teste para verificar se o angular já está funcionando. Na tag body adicione o atributo ng-app e no corpo escreva `{{2+2}}`
Quando você acessar, deve aparecer só o número 4. Se isso aconteceu, tudo ok! Caso tenha aparecido o `{{2+2}}` (convém esperar um pouco para que o script do angular seja carregado), você pode abrir o console (F12 normalmente) e dar uma olhada nos erros.

Vamos criar o nosso app.js agora:

~~~
#!javascript
var app = angular.module("vraptor", [ 'ngResource', 'ui.router' ]);

app.config([ '$stateProvider', '$urlRouterProvider', function($stateProvider, $urlRouterProvider) {

	$urlRouterProvider.otherwise('/');

	$stateProvider.state('todo', {
		url : '/',
		templateUrl : 'views/index.jsp',
	}).state('list', {
		url : '/list',
		templateUrl : 'views/list.jsp',
	});

} ]);

~~~
Nada fora do comum de uma configuração do Angular. Iniciamos o module com as nossas dependências e configuramos nossas rotas. Se você conhece o VRaptor deve ter se perguntado porque as nossas jsp estão fora do pasta `WEB-INF/jsp`. 
Acontece que todos os arquivos que estão dentro da pasta `WEB-INF` são "privados", ou seja, não podem ser requisitados pelo navegador, só pelo servidor. Isso é um problema para os templates do angular, pois quem faz essa solicitação de páginas é o navegador conforme o usuário navega, ou seja, o angular vai tentar requisitar uma página "privada" e não vai recebe-la. Afim de evitar isso, nós colocamos nossa views fora de `WEB-INF`. Outra solução para isso, seria criar um controller do VRaptor, onde o angular requisita a página para ele, isso pode ser feito caso você queira uma estratégia onde existe algum processamento da página no servidor, mas isso iria adicionar uma verbosidade que não queremos nos preocupar agora.

Se você rodar a nossa aplicação agora, nada vai aparecer porque faltou adicionar no index uma referencia onde o angular vai renderizar os templates, o `ui-view`.Além disso, precisamos atualizar o ng-app com o nome do nosso modulo (vraptor). Veja como ficou nossa página inicial:

~~~
#!jsp

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>VRaptor Blank Project Angular</title>
</head>
<body ng-app="vraptor">

	<div ui-view></div>

	<script type="text/javascript"
		src="https://cdnjs.cloudflare.com/ajax/libs/angular.js/1.5.3/angular.js"></script>
	<script
		src="https://cdnjs.cloudflare.com/ajax/libs/angular-ui-router/0.2.18/angular-ui-router.min.js"></script>
	<script
		src="https://cdnjs.cloudflare.com/ajax/libs/angular.js/1.5.3/angular-resource.min.js"></script>

	<script type="text/javascript" src="resources/js/app.js"></script>
</body>
</html>

~~~

Agora basta você criar dentro de `webapp` uma pasta chamada `views` e adicionar duas páginas: `index.jsp e list.jsp`. Note que o conteudo dessas páginas não deve conter as tags `html e body`, só o conteudo efetivo da div, já que o angular vai renderizar o conteúdo ali dentro.

Vamos criar primeiro a nossa página de adicionar tarefas, que é representada pela index.jsp dentro de views. Nossa página inicialmente fica assim:

~~~
#!jsp

<header id="header">
	<h1>Todos</h1>
	<form id="todo-form">
		<input id="new-todo" placeholder="O que precisa ser feito?" autofocus>
	</form>
</header>

~~~

Apenas um campo input com um placeholder. Isso precisa ser gerenciado por alguém, não é mesmo? Vamos criar um controller (do angular) para cuidar disso. Dentro da pasta `js` adicione uma pasta `controllers` e um arquivo chamado `TodoCtrl.js`.
Esse controller vai ser responsável por adicionar novos registros a nossa lista. Mas onde ele vai salvar esses registros? No servidor!
Então vamos providenciar um service que cuide disso. Crie uma pasta `services` dentro de js  e coloque um arquivo chamado `TodoService.js`, nele nós vamos injetar o `$resource`  e criar o responsável por gerenciar nossa api. Vamos dar uma olhada nesse service:

~~~
#!javascript

angular.module("vraptor").service("TodoService", [ '$resource', function($resource) {
	return $resource("todo/:id", {
		id : '@id'
	}, {
		update : {
			method : 'PUT',
			url : 'todo'
		}
	});
} ]);

~~~

Esse service simplesmente disponibiliza um `$resource ` que atende a url da nossa api. `$resource` é mágico. Agora nós podemos definir o nosso controller para que ele consiga adicionar nossas tarefas:

~~~
#!javascript
angular.module("vraptor").controller('TodoCtrl', [ '$scope', 'TodoService', function($scope, TodoService) {
	$scope.todo = new TodoService();
	
	$scope.add = function(todo) {
		TodoService.save(todo,function(){
			$scope.todo = new TodoService();		
		});
	};

} ]);

~~~
Depois de criar esse controller, voltamos ao `app.js` e definimos que as rotas vão usar esse controller (Todas as rotas vão se valer desse controller simplesmente para facilitar nosso exemplo, mas você pode mudar isso depois) :

~~~
#!javascript
var app = angular.module("vraptor", [ 'ngResource', 'ui.router' ]);

app.config([ '$stateProvider', '$urlRouterProvider', function($stateProvider, $urlRouterProvider) {

	$urlRouterProvider.otherwise('/');

	$stateProvider.state('todo', {
		url : '/',
		templateUrl : 'views/index.jsp',
		controller: 'TodoCtrl'
	}).state('list', {
		url : '/list',
		templateUrl : 'views/list.jsp',
		controller: 'TodoCtrl'
	});

} ]);

~~~

Vamos ajustar o a nossa views/index.jsp para usar o método que definimos:

~~~
#!jsp
<header id="header">
	<h1>Todos</h1>
	<form id="todo-form" ng-submit="add(todo)">
		<input ng-model="todo.title" id="new-todo" placeholder="O que precisa ser feito?" autofocus>
	</form>
</header>

~~~

Pronto! Se você rodar o projeto, ele já vai ser capaz de adicionar nossas tarefas ao servidor. Se você tiver algum erro vale observar se você adicionou todos os scripts na pagina principal (infelizmente o angular não descobre onde os arquivos estão).
Que tal listarmos nossas tarefas na rota list agora?

Primeiro nós adicionamos no controller a chamada do nosso service que vai listar as tarefas:

~~~
#!javascript
angular.module("vraptor").controller('TodoCtrl', [ '$scope', 'TodoService', function($scope, TodoService) {
	$scope.todo = new TodoService();
	
	$scope.add = function(todo) {
		TodoService.save(todo,function(){
			$scope.todo = new TodoService();		
		});
	};
	
	$scope.todos = TodoService.query(); 
	
} ]);

~~~

E na nossa página `list.jsp`, nós adicionamos um `ng-repeat`:

~~~
#!jsp
<ul>
	<li ng-repeat="todo in todos">{{todo.title}}</li>
</ul>
~~~
E vamos colocar um link para a lista na nossa página de adição de tarefas:

~~~
#!jsp
<header id="header">
	<h1>Todos</h1>
	<form id="todo-form" ng-submit="add(todo)">
		<input ng-model="todo.title" id="new-todo"
			placeholder="O que precisa ser feito?" autofocus>
	</form>
	<a ui-sref="list">Lista de tarefas</a>
</header>
~~~
Só isso. Quando você acessar adicionar novas tarefas e acessar a rota `/list` pelo link que adicionamos, elas vão aparecer listadas lá.

O visual não está finalizado, você não pode editar nem remover tarefas, entre outras coisas. Mas essa é uma oportunidade para você aprimorar esse simples projeto. Agora você já tem uma ideia de como é simples a integração do VRaptor com o Angular e pode começar a ter mil ideias para os seus próximos projetos!