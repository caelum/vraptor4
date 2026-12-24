---
title: Componentes
aliases: [components]
---

# O que são componentes?

Componentes são instâncias de classes que seu projeto precisa para executar tarefas ou armazenar estados em diferentes situações.

Exemplos clássicos de uso de componentes seriam os DAOs, enviadores de email etc. A sugestão de boa prática indica sempre criar uma interface para seus componentes. Dessa maneira seu código também fica mais fácil de ser testado unitariamente.

O exemplo a seguir mostra um componente a ser gerenciado pelo VRaptor:

~~~ 
#!java
@RequestScoped
public class ClienteDao {

	private Session session;

	/**
	 * @deprecated CDI eyes only
	 */
	protected ClienteDao() {
		this(null);
	}

	@Inject
	public ClienteDao(Session session) {
		this.session = session;
	}

	public void adiciona(Cliente cliente) {
		session.save(cliente);
	}
}
~~~ 

O construtor padrão é necessário para que o CDI consiga gerenciar esta classe.

Todos os componentes do VRaptor são gerenciados pelo CDI (Context Dependency Injection) do Java EE 7. Desta forma todas as funcionalidades presentes no CDI estão presentes no VRaptor. 

Nos links abaixo você pode obter mais informações sobre o CDI:

- <a href="http://blog.caelum.com.br/use-cdi-no-seu-proximo-projeto-java/">Use CDI no seu próximo projeto Java</a>
- <a href="http://blog.caelum.com.br/customizando-a-producao-de-dependencias-no-cdi/">Customizando a produção de dependências no CDI</a>
- <a href="http://blog.caelum.com.br/4-recursos-novos-do-cdi-1-1/">4 recursos novos do CDI 1.1</a>

Para disponibilizar seus componentes na view, você precisa anotá-los com `@Named`. 
No exemplo abaixo disponibilizamos a classe `Usuario` para a view:

~~~ 
#!java
@SessionScoped
@Named("usuario")
public class Usuario implements Serializable {
	private String nome;

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
}
~~~ 

E na view o objeto estará disponível com o nome `usuario`:

~~~ 
#!jsp
<p>Seja bem vindo, ${usuario.nome}.</p>
~~~ 


## Escopos

Assim como os controllers, os componentes vivem em um escopo específico mas
seguem regras diferentes por padrão. Um controller pertence ao escopo de
requisicão, isto é, a cada nova requisição seu componente será novamente
instanciado. Já um componente do VRaptor, por padrão, é construído sempre
que necessário, para cada ponto de injeção (o escopo dependent que veremos
mais adiante).

O exemplo a seguir mostra o fornecedor de conexões com o banco baseado no Hibernate. Esse fornecedor está no escopo de aplicacação, portanto será instanciado somente uma vez por contexto:

~~~ 
#!java
@ApplicationScoped
public class HibernateControl {

	private final SessionFactory factory;

	public HibernateControl() {
		this.factory = new AnnotationConfiguration().configure().buildSessionFactory();
	}

	public Session getSession() {
		return factory.openSession();
	}
}
~~~ 

Os escopos implementados são:

| | |
|---|---|
| @ApplicationScoped | component é um singleton, apenas um por aplicação.
| @SessionScoped | o componente é o mesmo durante uma http session.
| @ConversationScoped | a instância do componente é mantida durante uma conversation.
| @RequestScoped | o componente é o mesmo durante uma requisição.
| @Dependent | component é instanciado sempre que requisitado.
{.content-table}

Você pode pesquisar mais sobre os escopos [na documentação do Java EE 7](https://docs.oracle.com/javaee/7/tutorial/cdi-basic008.htm).

## Fabricando componentes

Muitas vezes você quer receber como dependência da sua classe alguma classe que não é do seu projeto, como por exemplo uma Session do Hibernate ou um EntityManager da JPA.

Para poder fazer isto, basta criar um `Produces`:

~~~ 
#!java
@RequestScoped
public class SessionCreator {

	@Inject
	private SessionFactory sessionFactory;

	@Produces @RequestScoped
	public Session getSession() {
		return sessionFactory.openSession();
	}

	public void close(@Disposes Session session) {
		if (session.isOpen()) {
		    session.close();
		}
	}
}
~~~ 

Repare que estamos injetando uma `SessionFactory`, então também precisamos de um producer para ela:

~~~
#!java
@ApplicationScoped
public class SessionFactoryCreator {

	private SessionFactory factory;

	@PostConstruct
	public void init() {
		this.factory = new AnnotationConfiguration().configure().buildSessionFactory();
	}

	@Produces
	public SessionFactory getSession() {
		return factory;
	}

	@PreDestroy
	public void close() {
		if (!factory.isClosed()) {
			factory.close();
		}
	}
}
~~~

Você pode também adicionar os listeners `@PostConstruct`, `@PreDestroy` e `@Disposes` para controlar a criação e destruição dos recursos que você usa. Isso funciona para qualquer componente que você registrar no VRaptor.

## Injeção de dependências

O VRaptor utiliza o CDI para controlar o que é necessário para instanciar cada um de seus componentes e recursos. Sendo assim, os dois exemplos anteriores permitem que quaisquer um dos seus recursos ou componentes recebam um `ClienteDao` em seu construtor, para isso o CDI nos obriga a termos o construtor padrão, por exemplo:

~~~ 
#!java
@Controller
public class ClienteController {

	private final ClienteDao dao;

	/**
	 * @deprecated CDI eyes only
	 */
	protected ClienteController() {
		this(null);
	}

	@Inject
	public ClienteController(ClienteDao dao) {
		this.dao = dao;
	}

	@Post
	public void adiciona(Cliente cliente) {
		this.dao.adiciona(cliente);
	}
}
~~~ 

## Injetando recursos Java EE

A injeção de dependências também funciona para todos os recursos Java EE 
se você estiver rodando sua aplicação em um Servidor de Aplicações. As 
anotações `@Resource`, `@EJB`, `@PersistenceContext`, `@PersistenceUnit` 
e `@WebServiceRef` funcionam corretamente se você usa injeção via field.

No código abaixo você pode ver que estamos injetando um EJB e um 
`SessionContext` em nosso controller:

~~~ 
#!java
@Controller
public class ClienteController {

	@EJB
	private ClienteBean clienteBean;

	@Resource
	private SessionContext context;

}
~~~ 

Porém se você usa a injeção de dependências via construtor, somente EJBs 
estão disponível para injeção usando a anotação `@Inject`. Recursos anotados 
com `@Resource`, e os outros já citados acima, precisam de um producer. No 
exemplo abaixo criaremos um producer para deixar o recurso `SessionContext` 
disponível para injeção de dependências via construtor:

~~~ 
#!java
@Dependent
public class Resources {
 
	@Produces
	@Resource(mappedName = "java:comp/EJBContext")
	protected SessionContext sessionContext;
} 
~~~ 

E agora é possível injetar o `SessionContext` no seu controller pelo construtor. 
Veja o código abaixo:

~~~ 
#!java
@Controller
public class ClienteController {

	private ClienteBean clienteBean;
	private SessionContext context;

	/**
	 * @deprecated CDI eyes only
	 */
	protected ClienteController() {
		this(null, null);
	}

	@Inject
	public ClienteController(ClienteBean clienteBean, SessionContext context) {
		this.clienteBean = clienteBean;
		this.context = context;
	}

}
~~~ 

Se você não está usando nosso plugin [vraptor-jpa](/pt/docs/plugins/#vraptor-jpa), e você quer usar o `EntityManager` 
disponibilizado pelo Servidor de Aplicações, você precisa também criar um producer 
para injetá-lo via construtor. No exemplo abaixo adicionamos em nossa classe 
`Resources` um producer para o `EntityManager`:

~~~ 
#!java
@Dependent
public class Resources {

	// outros producers

	@Produces
	@PersistenceContext
	protected EntityManager em;
}
~~~ 

## Disparando eventos

Você pode disparar eventos e tratá-los com a anotação `@Observes`.

Se você quiser, por exemplo, imprimir uma mensagem na inicialização da aplicação, você pode observar o evento `VRaptorInitialized`, com o seguinte código:

~~~ 
#!java
@ApplicationScoped
public class PrintLog {

	public void observesBootstrap(@Observes VRaptorInitialized event) {
		System.out.println("My application is UP");
	}
}
~~~ 


## Sobrescrevendo componentes

A maioria dos comportamentos e convenções do VRaptor são personalizáveis. E a forma de personalizar é bem fácil: criar um componente que estende uma das classes internas do VRaptor e anotá-las com `@Specializes`. Ao fazer isso, o VRaptor vai usar a implementação personalizada ao invés da padrão.

Caso você quiser implementar alguma interface basta você usar as anotações:

~~~
#!java
@Alternative
@Priority(Interceptor.Priority.APPLICATION)
~~~

## Mudando a view renderizada por padrão

Se você precisa mudar a view renderizada por padrão, ou mudar o local em que ela é procurada, basta criar a seguinte classe:

~~~ 
#!java
@Specializes
public class CustomPathResolver extends DefaultPathResolver {

	/**
	 * @deprecated CDI eyes only
	 */
	protected CustomPathResolver() {
		this(null);
	}

	@Inject
	public CustomPathResolver(FormatResolver resolver) {
		super(resolver);
	}

	@Override
	protected String getPrefix() {
		return "/pasta/raiz/";
	}

	@Override
	protected String getExtension() {
		return "ftl"; // ou qualquer outra extensão
	}

	@Override
	protected String extractControllerFromName(String baseName) {
		return //Insira sua convenção aqui.
	}
}
~~~ 

Podemos ter os seguintes exeplos de convenção, como descrito abaixo:

Exemplo 01: Em vez de redirecionar `UserController` para `user` você quer redirecionar para `userResource`;
Exemplo 02: Se você sobrescreveu a conveção para nome dos Controllers para `XXXResource` e quer continuar redirecionando para `user` e não para `userResource`;

Caso precise mudar mais ainda a convenção basta implementar a interface `PathResolver`.

## Mudando a URI padrão

Por padrão, a URI para o método `ClientesController.lista()` é `/clientes/lista`, ou seja, `nome_do_controller/nome_do_metodo`. Para sobrescrever essa convenção, basta criar a classe:

~~~ 
#!java
@Specializes @ApplicationScoped
public class MeuRoutesParser extends PathAnnotationRoutesParser {
	//delegate constructor

	protected String extractControllerNameFrom(Class<?> type) {
		return //sua convenção aqui
	}

	protected String defaultUriFor(String controllerName, String methodName) {
		return //sua convenção aqui
	}
}
~~~ 

Se você deseja mudar a convenção para ambos os casos da URI ser padrão ou anotada, você pode criar uma classe sobrescrevendo essa convenção. O exemplo abaixo fará com que todas as URIs precisem ser acessadas usando o prefixo `/prefixo`.

Portanto, se a rota é `/index`, a URI será `/prefixo/index`.

~~~
#!java
@Specializes @ApplicationScoped
public class PrefixedRoutesParser extends PathAnnotationRoutesParser {

	//delegated constructors 

	@Override
	protected String[] getURIsFor(Method javaMethod, Class<?> type) {
		String[] uris = super.getURIsFor(javaMethod, type);
		for (int i = 0; i < uris.length; i++) {
			uris[i] = "/prefixo" + uris[i];
		}
		return uris;
	}
}
~~~

Se você precisa mudar mais ainda a convenção, basta implementar a interface `RoutesParser`.

## Mudando o encoding da sua aplicação

Se você quiser que todas as requisições da sua aplicação sejam de um encoding determinado, para evitar problemas de acentuação por exemplo, você pode colocar o seguinte parâmetro no seu web.xml:

~~~ 
#!xml
<context-param>
	<param-name>br.com.caelum.vraptor.encoding</param-name>
	<param-value>UTF-8</param-value>
</context-param>
~~~ 

Assim, todas as suas páginas e dados passados para formulário usarão o encoding UTF-8, evitando problemas de acentuação. Isso não se aplica ao JSON enviado no corpo da requisição, que é lido como UTF-8, a não ser que a requisição tenha o header `Accept-Charset`.


## Instanciando apenas parâmetros presentes no request

Por padrão todos os objetos que você pedir nos métodos de seu controller serão instanciados, mesmo que esses parâmetros não estejam presentes no request. Você pode modificar esse comportamento de uma forma bem simples, sobrescrevendo a classe `VRaptorInstantiator`:

~~~ 
#!java
@Specializes
public class NullVRaptorInstantiator extends VRaptorInstantiator {

	//delegated constructors 

	@Override
	public boolean useNullForMissingParameters() {
		return true;
	}
}	
~~~ 

Dessa forma, quando os dados de um objeto não estiverem presentes no request, você receberá um parâmetro `null` no lugar de uma instância vazia.

## Usando a classe Try

Para facilitar o tratamento de exceções, você pode usar a classe `Try`, da API pública do VRaptor.

Com essa classe, você pode especificar a código que pode lançar exceptions dentro do método `run`:

~~~
#!java
Try tentativa = Try.run(() -> umMetodoPerigoso());
if (tentativa.failed()) {
	Exception e = tentativa.getException();
	lidaComErro(e);
} else {
	lidaComResultado(tentativa.result());
}
~~~

Esse exemplo usa um lambda do Java 8. Para usar lambdas nos seus controllers, adicione `com.thoughtworks.paranamer:paranamer:2.8` ao seu projeto: com a versão 2.7, que o VRaptor usa por padrão, a aplicação pode não iniciar.

Essa classe é especialmente útil para compor diferentes trechos de código que lançam exceptions.
